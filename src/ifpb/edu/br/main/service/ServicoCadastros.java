package ifpb.edu.br.main.service;

import ifpb.edu.br.main.dao.Dados;
import ifpb.edu.br.main.dao.RepositorioDados;
import ifpb.edu.br.main.model.Disciplina;
import ifpb.edu.br.main.model.Laboratorio;
import ifpb.edu.br.main.model.NivelEnsino;
import ifpb.edu.br.main.model.Papel;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.model.Turma;

import java.text.Collator;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static ifpb.edu.br.main.service.Validacao.obrigatorio;

public class ServicoCadastros {
    private static final Collator ORDEM_ALFABETICA = Collator.getInstance(Locale.forLanguageTag("pt-BR"));

    static {
        ORDEM_ALFABETICA.setStrength(Collator.PRIMARY);
    }

    private final RepositorioDados repositorio;
    private final Clock relogio;

    public ServicoCadastros(RepositorioDados repositorio, Clock relogio) {
        this.repositorio = repositorio;
        this.relogio = relogio;
    }

    public List<Laboratorio> laboratorios(boolean incluirInativos) {
        return repositorio.ler().getLaboratorios().stream()
                .filter(l -> incluirInativos || l.isAtivo())
                .toList();
    }

    public Laboratorio salvarLaboratorio(Professor admin, String id, String nome, String descricao, int capacidade) {
        String nomeLimpo = obrigatorio(nome, "o nome do laboratório", 60);
        String descricaoLimpa = Validacao.limpar(descricao);
        if (capacidade < 0 || capacidade > 500) {
            throw new RegraNegocioException("Capacidade inválida.");
        }
        return repositorio.alterar(d -> {
            Validacao.administrador(d, admin);
            boolean nomeRepetido = d.getLaboratorios().stream()
                    .anyMatch(l -> !l.getId().equals(id) && mesmoTexto(l.getNome(), nomeLimpo));
            if (nomeRepetido) {
                throw new RegraNegocioException("Já existe um laboratório com esse nome.");
            }
            Laboratorio lab;
            if (id == null) {
                lab = new Laboratorio(Validacao.novoId(), nomeLimpo, descricaoLimpa, capacidade);
                d.getLaboratorios().add(lab);
            } else {
                lab = d.laboratorio(id).orElseThrow(() -> new RegraNegocioException("Laboratório não encontrado."));
                lab.setNome(nomeLimpo);
                lab.setDescricao(descricaoLimpa);
                lab.setCapacidade(capacidade);
            }
            return lab;
        });
    }

    public void alterarAtivoLaboratorio(Professor admin, String id, boolean ativo) {
        repositorio.alterar(d -> {
            Validacao.administrador(d, admin);
            Laboratorio lab = d.laboratorio(id).orElseThrow(() -> new RegraNegocioException("Laboratório não encontrado."));
            if (!ativo) {
                LocalDate hoje = LocalDate.now(relogio);
                long futuras = d.getReservas().stream()
                        .filter(r -> r.getLaboratorioId().equals(id) && !r.getData().isBefore(hoje))
                        .count();
                if (futuras > 0) {
                    throw new RegraNegocioException(lab.getNome() + " tem " + futuras
                            + " reserva(s) a partir de hoje. Cancele-as antes de desativar o laboratório.");
                }
                if (d.getLaboratorios().stream().filter(Laboratorio::isAtivo).count() <= 1) {
                    throw new RegraNegocioException("É preciso manter ao menos um laboratório ativo.");
                }
            }
            lab.setAtivo(ativo);
            return null;
        });
    }

    public List<Turma> turmas(boolean incluirInativas) {
        return repositorio.ler().getTurmas().stream()
                .filter(t -> incluirInativas || t.isAtiva())
                .sorted(Comparator.comparing(Turma::getNivel)
                        .thenComparing(Turma::getNome, ORDEM_ALFABETICA))
                .toList();
    }

    public Turma criarTurma(Professor usuario, String nome, NivelEnsino nivel) {
        return salvarTurma(usuario, null, nome, nivel);
    }

    public Turma salvarTurma(Professor usuario, String id, String nome, NivelEnsino nivel) {
        String nomeLimpo = obrigatorio(nome, "o nome da turma", 80);
        if (nivel == null) {
            throw new RegraNegocioException("Informe o nível de ensino da turma.");
        }
        return repositorio.alterar(d -> {
            if (id == null) {
                Validacao.usuarioAtivo(d, usuario);
            } else {
                Validacao.administrador(d, usuario);
            }
            boolean repetida = d.getTurmas().stream()
                    .anyMatch(t -> t.isAtiva() && !t.getId().equals(id) && mesmoTexto(t.getNome(), nomeLimpo));
            if (repetida) {
                throw new RegraNegocioException("Já existe uma turma chamada \"" + nomeLimpo + "\".");
            }
            Turma turma;
            if (id == null) {
                turma = new Turma(Validacao.novoId(), nomeLimpo, nivel);
                d.getTurmas().add(turma);
            } else {
                turma = d.turma(id).orElseThrow(() -> new RegraNegocioException("Turma não encontrada."));
                turma.setNome(nomeLimpo);
                turma.setNivel(nivel);
            }
            return turma;
        });
    }

    public void alterarAtivaTurma(Professor admin, String id, boolean ativa) {
        repositorio.alterar(d -> {
            Validacao.administrador(d, admin);
            Turma turma = d.turma(id).orElseThrow(() -> new RegraNegocioException("Turma não encontrada."));
            if (ativa && d.getTurmas().stream()
                    .anyMatch(t -> t.isAtiva() && !t.getId().equals(id) && mesmoTexto(t.getNome(), turma.getNome()))) {
                throw new RegraNegocioException("Já existe outra turma ativa com esse nome.");
            }
            turma.setAtiva(ativa);
            return null;
        });
    }

    public List<Disciplina> disciplinasDe(Professor professor) {
        return repositorio.ler().getDisciplinas().stream()
                .filter(x -> x.isAtiva() && x.getProfessorMatricula().equalsIgnoreCase(professor.getMatricula()))
                .sorted(Comparator.comparing(Disciplina::getNome, ORDEM_ALFABETICA))
                .toList();
    }

    public Disciplina adicionarDisciplina(Professor usuario, String nome) {
        String nomeLimpo = obrigatorio(nome, "o nome da disciplina", 80);
        return repositorio.alterar(d -> {
            Professor professor = Validacao.usuarioAtivo(d, usuario);
            List<Disciplina> minhas = d.getDisciplinas().stream()
                    .filter(x -> x.getProfessorMatricula().equalsIgnoreCase(professor.getMatricula())
                            && mesmoTexto(x.getNome(), nomeLimpo))
                    .toList();
            for (Disciplina existente : minhas) {
                if (existente.isAtiva()) {
                    throw new RegraNegocioException("Você já cadastrou essa disciplina.");
                }
            }
            if (!minhas.isEmpty()) {
                Disciplina reativada = minhas.get(0);
                reativada.setAtiva(true);
                reativada.setNome(nomeLimpo);
                return reativada;
            }
            Disciplina nova = new Disciplina(Validacao.novoId(), nomeLimpo, professor.getMatricula());
            d.getDisciplinas().add(nova);
            return nova;
        });
    }

    public void renomearDisciplina(Professor usuario, String id, String novoNome) {
        String nomeLimpo = obrigatorio(novoNome, "o nome da disciplina", 80);
        repositorio.alterar(d -> {
            Disciplina disciplina = minhaDisciplina(d, usuario, id);
            boolean repetida = d.getDisciplinas().stream()
                    .anyMatch(x -> x.isAtiva() && !x.getId().equals(id)
                            && x.getProfessorMatricula().equalsIgnoreCase(disciplina.getProfessorMatricula())
                            && mesmoTexto(x.getNome(), nomeLimpo));
            if (repetida) {
                throw new RegraNegocioException("Você já tem uma disciplina com esse nome.");
            }
            disciplina.setNome(nomeLimpo);
            return null;
        });
    }

    public void removerDisciplina(Professor usuario, String id) {
        repositorio.alterar(d -> {
            minhaDisciplina(d, usuario, id).setAtiva(false);
            return null;
        });
    }

    private static Disciplina minhaDisciplina(Dados d, Professor usuario, String id) {
        Professor professor = Validacao.usuarioAtivo(d, usuario);
        return d.disciplina(id)
                .filter(x -> x.isAtiva() && x.getProfessorMatricula().equalsIgnoreCase(professor.getMatricula()))
                .orElseThrow(() -> new RegraNegocioException("Disciplina não encontrada."));
    }

    public List<Professor> usuarios() {
        return repositorio.ler().getProfessores().stream()
                .sorted(Comparator.comparing(Professor::getNome, ORDEM_ALFABETICA))
                .toList();
    }

    public void definirPapel(Professor admin, String matricula, Papel papel) {
        repositorio.alterar(d -> {
            Validacao.administrador(d, admin);
            Professor alvo = d.professor(matricula).orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
            if (alvo.isAdmin() && papel != Papel.ADMIN && contarAdminsAtivos(d) <= 1) {
                throw new RegraNegocioException("É preciso manter ao menos um administrador ativo.");
            }
            alvo.setPapel(papel);
            return null;
        });
    }

    public void alterarAtivoUsuario(Professor admin, String matricula, boolean ativo) {
        repositorio.alterar(d -> {
            Professor atual = Validacao.administrador(d, admin);
            Professor alvo = d.professor(matricula).orElseThrow(() -> new RegraNegocioException("Usuário não encontrado."));
            if (!ativo && alvo.equals(atual)) {
                throw new RegraNegocioException("Você não pode desativar o próprio cadastro.");
            }
            if (!ativo && alvo.isAdmin() && contarAdminsAtivos(d) <= 1) {
                throw new RegraNegocioException("É preciso manter ao menos um administrador ativo.");
            }
            alvo.setAtivo(ativo);
            return null;
        });
    }

    private static long contarAdminsAtivos(Dados d) {
        return d.getProfessores().stream().filter(p -> p.isAdmin() && p.isAtivo()).count();
    }

    private static boolean mesmoTexto(String a, String b) {
        return ORDEM_ALFABETICA.compare(a.trim(), b.trim()) == 0;
    }
}
