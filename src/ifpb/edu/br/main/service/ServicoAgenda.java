package ifpb.edu.br.main.service;

import ifpb.edu.br.main.dao.Dados;
import ifpb.edu.br.main.dao.RepositorioDados;
import ifpb.edu.br.main.model.Disciplina;
import ifpb.edu.br.main.model.HorarioAula;
import ifpb.edu.br.main.model.Laboratorio;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.model.Reserva;
import ifpb.edu.br.main.model.Turma;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import static ifpb.edu.br.main.service.Validacao.limpar;

public class ServicoAgenda {
    public static final int MAXIMO_SEMANAS_REPETICAO = 53;
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RepositorioDados repositorio;
    private final Clock relogio;

    public ServicoAgenda(RepositorioDados repositorio, Clock relogio) {
        this.repositorio = repositorio;
        this.relogio = relogio;
    }

    public LocalDate hoje() {
        return LocalDate.now(relogio);
    }

    public LocalDateTime agora() {
        return LocalDateTime.now(relogio);
    }

    public List<ReservaDetalhada> reservasDoLaboratorio(String laboratorioId, LocalDate de, LocalDate ate) {
        return consultar(r -> r.getLaboratorioId().equals(laboratorioId)
                && !r.getData().isBefore(de) && !r.getData().isAfter(ate));
    }

    public List<ReservaDetalhada> reservasDoDia(LocalDate data) {
        return consultar(r -> r.getData().equals(data));
    }

    public List<ReservaDetalhada> reservasDoProfessor(Professor professor, boolean incluirPassadas) {
        return consultar(r -> r.getProfessorMatricula().equalsIgnoreCase(professor.getMatricula()))
                .stream().filter(r -> incluirPassadas || !r.passada()).toList();
    }

    public Optional<ReservaDetalhada> buscar(String reservaId) {
        Dados d = repositorio.ler();
        return d.reserva(reservaId).map(r -> detalhar(d, r));
    }

    public List<HorarioAula> horarios() {
        return List.copyOf(repositorio.ler().getHorarios());
    }

    public long reservasFuturasDaSerie(String serieId) {
        if (serieId == null) {
            return 0;
        }
        Dados d = repositorio.ler();
        return d.getReservas().stream()
                .filter(r -> serieId.equals(r.getSerieId()) && !jaPassou(d, r))
                .count();
    }

    public List<HorarioAula> horariosSeguidos(String horarioId, int quantidade) {
        return horariosSeguidos(repositorio.ler(), horarioId, quantidade);
    }

    public int maximoHorariosSeguidos(String horarioId) {
        List<HorarioAula> todos = repositorio.ler().getHorarios();
        int i = indiceDoHorario(todos, horarioId);
        int n = 1;
        while (i + n < todos.size() && todos.get(i + n).turno() == todos.get(i).turno()) {
            n++;
        }
        return n;
    }

    public boolean jaPassou(LocalDate data, HorarioAula horario) {
        return LocalDateTime.of(data, horario.fim()).isBefore(agora());
    }

    public ResultadoReserva reservar(Professor usuario, SolicitacaoReserva s) {
        String observacao = limpar(s.observacao());
        if (observacao.length() > 200) {
            throw new RegraNegocioException("A observação aceita no máximo 200 caracteres.");
        }
        if (s.data() == null) {
            throw new RegraNegocioException("Informe a data.");
        }

        return repositorio.alterar(d -> {
            Professor professor = Validacao.usuarioAtivo(d, usuario);
            Laboratorio lab = d.laboratorio(s.laboratorioId()).filter(Laboratorio::isAtivo)
                    .orElseThrow(() -> new RegraNegocioException("Laboratório não encontrado ou desativado."));
            Disciplina disciplina = d.disciplina(s.disciplinaId())
                    .filter(x -> x.isAtiva() && x.getProfessorMatricula().equalsIgnoreCase(professor.getMatricula()))
                    .orElseThrow(() -> new RegraNegocioException("Selecione uma de suas disciplinas."));
            Turma turma = d.turma(s.turmaId()).filter(Turma::isAtiva)
                    .orElseThrow(() -> new RegraNegocioException("Selecione a turma."));
            List<HorarioAula> horarios = horariosSeguidos(d, s.horarioId(), s.horariosSeguidos());
            List<LocalDate> datas = datasDaSerie(s.data(), s.repetirAte());
            String serieId = datas.size() * horarios.size() > 1 ? Validacao.novoId() : null;
            LocalDateTime criadaEm = agora().withNano(0);

            List<Reserva> criadas = new ArrayList<>();
            List<String> ignoradas = new ArrayList<>();
            for (LocalDate data : datas) {
                List<String> problemas = new ArrayList<>();
                for (HorarioAula h : horarios) {
                    String problema = conflito(d, lab, data, h, professor, turma);
                    if (problema != null) {
                        problemas.add(problema);
                    }
                }
                if (!problemas.isEmpty()) {
                    if (datas.size() == 1) {
                        throw new RegraNegocioException(String.join("\n", problemas));
                    }
                    ignoradas.add(DATA.format(data) + ": " + problemas.get(0));
                    continue;
                }
                for (HorarioAula h : horarios) {
                    Reserva r = new Reserva(Validacao.novoId(), lab.getId(), data, h.id(), professor.getMatricula(),
                            disciplina.getId(), turma.getId(), observacao, serieId, criadaEm);
                    d.getReservas().add(r);
                    criadas.add(r);
                }
            }
            if (criadas.isEmpty()) {
                throw new RegraNegocioException("Nenhuma reserva pôde ser feita:\n" + String.join("\n", ignoradas));
            }
            return new ResultadoReserva(criadas, ignoradas);
        });
    }

    public int cancelar(Professor usuario, String reservaId, boolean serieInteira) {
        return repositorio.alterar(d -> {
            Professor atual = Validacao.usuarioAtivo(d, usuario);
            Reserva reserva = d.reserva(reservaId)
                    .orElseThrow(() -> new RegraNegocioException("Esta reserva não existe mais (talvez já tenha sido cancelada)."));
            boolean dono = reserva.getProfessorMatricula().equalsIgnoreCase(atual.getMatricula());
            if (!dono && !atual.isAdmin()) {
                throw new RegraNegocioException("Só quem fez a reserva ou a coordenação pode cancelá-la.");
            }
            if (serieInteira && reserva.isDeSerie()) {
                int antes = d.getReservas().size();
                d.getReservas().removeIf(r -> reserva.getSerieId().equals(r.getSerieId()) && !jaPassou(d, r));
                int removidas = antes - d.getReservas().size();
                if (removidas == 0) {
                    throw new RegraNegocioException("Não há reservas futuras nesta série.");
                }
                return removidas;
            }
            if (jaPassou(d, reserva) && !atual.isAdmin()) {
                throw new RegraNegocioException("Esta reserva já aconteceu e não pode ser cancelada.");
            }
            d.getReservas().remove(reserva);
            return 1;
        });
    }

    private String conflito(Dados d, Laboratorio lab, LocalDate data, HorarioAula h, Professor professor, Turma turma) {
        String quando = DATA.format(data) + " às " + h.getDescricao();
        DayOfWeek dia = data.getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
            return "Não há reservas aos fins de semana (" + DATA.format(data) + ").";
        }
        if (jaPassou(data, h)) {
            return "O horário de " + quando + " já passou.";
        }
        for (Reserva r : d.getReservas()) {
            if (!r.getData().equals(data) || !r.getHorarioId().equals(h.id())) {
                continue;
            }
            ReservaDetalhada outra = detalhar(d, r);
            if (r.getLaboratorioId().equals(lab.getId())) {
                return lab.getNome() + " já está reservado em " + quando + " por " + outra.nomeProfessor()
                        + " (" + outra.nomeDisciplina() + ").";
            }
            if (r.getProfessorMatricula().equalsIgnoreCase(professor.getMatricula())) {
                return "Você já tem reserva no " + outra.nomeLaboratorio() + " em " + quando + ".";
            }
            if (r.getTurmaId().equals(turma.getId())) {
                return "A turma " + turma.getNome() + " já está no " + outra.nomeLaboratorio() + " em " + quando
                        + " (com " + outra.nomeProfessor() + ").";
            }
        }
        return null;
    }

    private List<LocalDate> datasDaSerie(LocalDate inicio, LocalDate repetirAte) {
        List<LocalDate> datas = new ArrayList<>();
        datas.add(inicio);
        if (repetirAte == null || !repetirAte.isAfter(inicio)) {
            return datas;
        }
        if (repetirAte.isAfter(inicio.plusWeeks(MAXIMO_SEMANAS_REPETICAO))) {
            throw new RegraNegocioException("A repetição pode ir no máximo até um ano à frente.");
        }
        for (LocalDate data = inicio.plusWeeks(1); !data.isAfter(repetirAte); data = data.plusWeeks(1)) {
            datas.add(data);
        }
        return datas;
    }

    private static List<HorarioAula> horariosSeguidos(Dados d, String horarioId, int quantidade) {
        List<HorarioAula> todos = d.getHorarios();
        int inicio = indiceDoHorario(todos, horarioId);
        if (quantidade < 1) {
            throw new RegraNegocioException("Escolha ao menos um horário.");
        }
        HorarioAula primeiro = todos.get(inicio);
        if (inicio + quantidade > todos.size()
                || todos.get(inicio + quantidade - 1).turno() != primeiro.turno()) {
            throw new RegraNegocioException("Não há " + quantidade + " horários seguidos no turno da "
                    + primeiro.turno().getDescricao().toLowerCase() + " a partir de " + primeiro.getDescricao() + ".");
        }
        return List.copyOf(todos.subList(inicio, inicio + quantidade));
    }

    private static int indiceDoHorario(List<HorarioAula> todos, String horarioId) {
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).id().equals(horarioId)) {
                return i;
            }
        }
        throw new RegraNegocioException("Horário inválido.");
    }

    private boolean jaPassou(Dados d, Reserva r) {
        return d.horario(r.getHorarioId()).map(h -> jaPassou(r.getData(), h)).orElse(r.getData().isBefore(hoje()));
    }

    private List<ReservaDetalhada> consultar(Predicate<Reserva> filtro) {
        Dados d = repositorio.ler();
        return d.getReservas().stream()
                .filter(filtro)
                .sorted(Comparator.comparing(Reserva::getData)
                        .thenComparingInt(r -> d.ordemDoHorario(r.getHorarioId())))
                .map(r -> detalhar(d, r))
                .toList();
    }

    private ReservaDetalhada detalhar(Dados d, Reserva r) {
        return new ReservaDetalhada(r,
                d.laboratorio(r.getLaboratorioId()).orElse(null),
                d.horario(r.getHorarioId()).orElse(null),
                d.professor(r.getProfessorMatricula()).orElse(null),
                d.disciplina(r.getDisciplinaId()).orElse(null),
                d.turma(r.getTurmaId()).orElse(null),
                jaPassou(d, r));
    }
}
