package ifpb.edu.br.main.dao;

import ifpb.edu.br.main.model.Disciplina;
import ifpb.edu.br.main.model.HorarioAula;
import ifpb.edu.br.main.model.Laboratorio;
import ifpb.edu.br.main.model.NivelEnsino;
import ifpb.edu.br.main.model.Papel;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.model.Reserva;
import ifpb.edu.br.main.model.Turma;
import ifpb.edu.br.main.model.Turno;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

final class ConversorJson {
    private ConversorJson() {
    }

    static String paraTexto(Dados d) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("versao", d.getVersao());
        m.put("laboratorios", d.getLaboratorios().stream().map(ConversorJson::laboratorio).toList());
        m.put("horarios", d.getHorarios().stream().map(ConversorJson::horario).toList());
        m.put("professores", d.getProfessores().stream().map(ConversorJson::professor).toList());
        m.put("turmas", d.getTurmas().stream().map(ConversorJson::turma).toList());
        m.put("disciplinas", d.getDisciplinas().stream().map(ConversorJson::disciplina).toList());
        m.put("reservas", d.getReservas().stream().map(ConversorJson::reserva).toList());
        return Json.escrever(m);
    }

    static Dados deTexto(String texto) {
        if (!(Json.ler(texto) instanceof Map<?, ?> raiz)) {
            throw new IllegalArgumentException("o arquivo não contém um objeto JSON");
        }
        Dados d = new Dados();
        int versao = (int) numero(raiz, "versao", Dados.VERSAO_ATUAL);
        if (versao > Dados.VERSAO_ATUAL) {
            throw new IllegalArgumentException("o arquivo foi gravado por uma versão mais nova do sistema (v"
                    + versao + "). Atualize o programa.");
        }
        d.setVersao(Dados.VERSAO_ATUAL);
        ler(raiz, "laboratorios", ConversorJson::laboratorio, d.getLaboratorios());
        ler(raiz, "horarios", ConversorJson::horario, d.getHorarios());
        ler(raiz, "professores", ConversorJson::professor, d.getProfessores());
        ler(raiz, "turmas", ConversorJson::turma, d.getTurmas());
        ler(raiz, "disciplinas", ConversorJson::disciplina, d.getDisciplinas());
        ler(raiz, "reservas", ConversorJson::reserva, d.getReservas());
        if (d.getHorarios().isEmpty()) {
            d.getHorarios().addAll(Dados.horariosPadrao());
        }
        return d;
    }

    private static Map<String, Object> laboratorio(Laboratorio l) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", l.getId());
        m.put("nome", l.getNome());
        m.put("descricao", l.getDescricao());
        m.put("capacidade", l.getCapacidade());
        m.put("ativo", l.isAtivo());
        return m;
    }

    private static Map<String, Object> horario(HorarioAula h) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", h.id());
        m.put("turno", h.turno().name());
        m.put("inicio", h.inicio().toString());
        m.put("fim", h.fim().toString());
        return m;
    }

    private static Map<String, Object> professor(Professor p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("matricula", p.getMatricula());
        m.put("nome", p.getNome());
        m.put("senhaHash", p.getSenhaHash());
        m.put("papel", p.getPapel().name());
        m.put("ativo", p.isAtivo());
        return m;
    }

    private static Map<String, Object> turma(Turma t) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("nome", t.getNome());
        m.put("nivel", t.getNivel().name());
        m.put("ativa", t.isAtiva());
        return m;
    }

    private static Map<String, Object> disciplina(Disciplina x) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", x.getId());
        m.put("nome", x.getNome());
        m.put("professor", x.getProfessorMatricula());
        m.put("ativa", x.isAtiva());
        return m;
    }

    private static Map<String, Object> reserva(Reserva r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("laboratorio", r.getLaboratorioId());
        m.put("data", r.getData().toString());
        m.put("horario", r.getHorarioId());
        m.put("professor", r.getProfessorMatricula());
        m.put("disciplina", r.getDisciplinaId());
        m.put("turma", r.getTurmaId());
        m.put("observacao", r.getObservacao());
        m.put("serie", r.getSerieId());
        m.put("criadaEm", r.getCriadaEm().toString());
        return m;
    }

    private static Laboratorio laboratorio(Map<?, ?> m) {
        Laboratorio l = new Laboratorio(texto(m, "id"), texto(m, "nome"), textoOuVazio(m, "descricao"),
                (int) numero(m, "capacidade", 0));
        l.setAtivo(logico(m, "ativo", true));
        return l;
    }

    private static HorarioAula horario(Map<?, ?> m) {
        return new HorarioAula(texto(m, "id"), Turno.valueOf(texto(m, "turno")),
                LocalTime.parse(texto(m, "inicio")), LocalTime.parse(texto(m, "fim")));
    }

    private static Professor professor(Map<?, ?> m) {
        Professor p = new Professor(texto(m, "matricula"), texto(m, "nome"), texto(m, "senhaHash"),
                Papel.valueOf(texto(m, "papel")));
        p.setAtivo(logico(m, "ativo", true));
        return p;
    }

    private static Turma turma(Map<?, ?> m) {
        Turma t = new Turma(texto(m, "id"), texto(m, "nome"), NivelEnsino.valueOf(texto(m, "nivel")));
        t.setAtiva(logico(m, "ativa", true));
        return t;
    }

    private static Disciplina disciplina(Map<?, ?> m) {
        Disciplina x = new Disciplina(texto(m, "id"), texto(m, "nome"), texto(m, "professor"));
        x.setAtiva(logico(m, "ativa", true));
        return x;
    }

    private static Reserva reserva(Map<?, ?> m) {
        return new Reserva(texto(m, "id"), texto(m, "laboratorio"), LocalDate.parse(texto(m, "data")),
                texto(m, "horario"), texto(m, "professor"), texto(m, "disciplina"), texto(m, "turma"),
                textoOuVazio(m, "observacao"), (String) m.get("serie"), LocalDateTime.parse(texto(m, "criadaEm")));
    }

    private static <T> void ler(Map<?, ?> raiz, String chave, Function<Map<?, ?>, T> conversor, List<T> destino) {
        Object valor = raiz.get(chave);
        if (valor == null) {
            return;
        }
        if (!(valor instanceof List<?> lista)) {
            throw new IllegalArgumentException("o campo '" + chave + "' deveria ser uma lista");
        }
        for (Object item : lista) {
            if (!(item instanceof Map<?, ?> mapa)) {
                throw new IllegalArgumentException("item inválido em '" + chave + "'");
            }
            try {
                destino.add(conversor.apply(mapa));
            } catch (RuntimeException e) {
                throw new IllegalArgumentException("item inválido em '" + chave + "': " + mapa + " (" + e.getMessage() + ")", e);
            }
        }
    }

    private static String texto(Map<?, ?> m, String chave) {
        Object v = m.get(chave);
        if (!(v instanceof String s)) {
            throw new IllegalArgumentException("campo obrigatório ausente: " + chave);
        }
        return s;
    }

    private static String textoOuVazio(Map<?, ?> m, String chave) {
        return m.get(chave) instanceof String s ? s : "";
    }

    private static long numero(Map<?, ?> m, String chave, long padrao) {
        return m.get(chave) instanceof Number n ? n.longValue() : padrao;
    }

    private static boolean logico(Map<?, ?> m, String chave, boolean padrao) {
        return m.get(chave) instanceof Boolean b ? b : padrao;
    }
}
