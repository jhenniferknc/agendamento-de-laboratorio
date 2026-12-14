package ifpb.edu.br.main;

import ifpb.edu.br.main.dao.RepositorioDados;
import ifpb.edu.br.main.model.Disciplina;
import ifpb.edu.br.main.model.NivelEnsino;
import ifpb.edu.br.main.model.Papel;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.model.Turma;
import ifpb.edu.br.main.service.RegraNegocioException;
import ifpb.edu.br.main.service.ResultadoReserva;
import ifpb.edu.br.main.service.ServicoAgenda;
import ifpb.edu.br.main.service.ServicoAutenticacao;
import ifpb.edu.br.main.service.ServicoCadastros;
import ifpb.edu.br.main.service.SolicitacaoReserva;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class TestesAgendamento {
    private static final ZoneId FUSO = ZoneId.of("America/Fortaleza");
    private static final LocalDateTime AGORA = LocalDateTime.of(2026, 3, 2, 8, 0);
    private static final LocalDate SEGUNDA = AGORA.toLocalDate();

    private static int falhas;
    private static final List<Path> pastas = new ArrayList<>();

    private record Ambiente(RepositorioDados repo, ServicoAutenticacao auth, ServicoAgenda agenda,
                            ServicoCadastros cadastros, Professor ana, Professor bruno,
                            Disciplina redesAna, Disciplina algoritmosBruno, Turma medio, Turma superior) {
    }

    private static Ambiente ambiente() throws IOException {
        Path pasta = Files.createTempDirectory("agendamento-teste");
        pastas.add(pasta);
        return ambiente(pasta);
    }

    private static Ambiente ambiente(Path pasta) {
        Clock relogio = Clock.fixed(AGORA.atZone(FUSO).toInstant(), FUSO);
        RepositorioDados repo = new RepositorioDados(pasta);
        ServicoAutenticacao auth = new ServicoAutenticacao(repo);
        ServicoAgenda agenda = new ServicoAgenda(repo, relogio);
        ServicoCadastros cad = new ServicoCadastros(repo, relogio);
        Professor ana = repo.ler().professor("1111111").orElse(null);
        if (ana == null) {
            ana = auth.cadastrar("Ana Souza", "1111111", "segredo1", "segredo1");
        }
        Professor bruno = repo.ler().professor("2222222").orElse(null);
        if (bruno == null) {
            bruno = auth.cadastrar("Bruno Lima", "2222222", "segredo2", "segredo2");
        }
        Disciplina redes = cad.disciplinasDe(ana).stream().findFirst()
                .orElseGet(() -> cad.adicionarDisciplina(repo.ler().professor("1111111").get(), "Redes"));
        Disciplina algo = cad.disciplinasDe(bruno).stream().findFirst()
                .orElseGet(() -> cad.adicionarDisciplina(repo.ler().professor("2222222").get(), "Algoritmos"));
        List<Turma> turmas = cad.turmas(false);
        Turma medio = turmas.stream().filter(t -> t.getNivel() == NivelEnsino.ENSINO_MEDIO).findFirst()
                .orElseGet(() -> cad.criarTurma(repo.ler().professor("1111111").get(), "2º Ano Informática A", NivelEnsino.ENSINO_MEDIO));
        Turma sup = turmas.stream().filter(t -> t.getNivel() == NivelEnsino.GRADUACAO).findFirst()
                .orElseGet(() -> cad.criarTurma(repo.ler().professor("1111111").get(), "P3 Sistemas para Internet", NivelEnsino.GRADUACAO));
        return new Ambiente(repo, auth, agenda, cad, ana, bruno, redes, algo, medio, sup);
    }

    private static SolicitacaoReserva pedido(String lab, LocalDate data, String horario, int seguidos,
                                             Disciplina d, Turma t, LocalDate repetirAte) {
        return new SolicitacaoReserva(lab, data, horario, seguidos, d.getId(), t.getId(), "", repetirAte);
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            falhas++;
            System.out.println("    FALHOU: " + descricao);
        }
    }

    private static void esperarErro(Runnable acao, String trechoMensagem) {
        try {
            acao.run();
            falhas++;
            System.out.println("    FALHOU: esperava erro contendo \"" + trechoMensagem + "\"");
        } catch (RegraNegocioException e) {
            if (!e.getMessage().contains(trechoMensagem)) {
                falhas++;
                System.out.println("    FALHOU: mensagem \"" + e.getMessage() + "\" não contém \"" + trechoMensagem + "\"");
            }
        }
    }

    private interface Teste {
        void executar() throws Exception;
    }

    private static void teste(String nome, Teste t) {
        int antes = falhas;
        try {
            t.executar();
        } catch (Throwable e) {
            falhas++;
            System.out.println("    ERRO inesperado: " + e);
            e.printStackTrace(System.out);
        }
        System.out.println((falhas == antes ? "  ok    " : "  FALHA ") + nome);
    }

    public static void main(String[] args) throws IOException {
        System.out.println("Testes do agendamento de laboratórios");

        teste("primeiro cadastro vira administrador, os demais são professores", () -> {
            Ambiente a = ambiente();
            verificar(a.ana().getPapel() == Papel.ADMIN, "Ana deveria ser admin");
            verificar(a.bruno().getPapel() == Papel.PROFESSOR, "Bruno deveria ser professor");
        });

        teste("senha é guardada com hash e login valida", () -> {
            Ambiente a = ambiente();
            String json = Files.readString(a.repo().getArquivo(), StandardCharsets.UTF_8);
            verificar(!json.contains("segredo1"), "senha em texto puro no arquivo");
            verificar(a.auth().autenticar("1111111", "segredo1").equals(a.ana()), "login correto");
            esperarErro(() -> a.auth().autenticar("1111111", "errada"), "incorretos");
            esperarErro(() -> a.auth().autenticar("9999999", "segredo1"), "incorretos");
        });

        teste("validações de cadastro", () -> {
            Ambiente a = ambiente();
            esperarErro(() -> a.auth().cadastrar("Carla Dias", "1111111", "abcdef", "abcdef"), "Já existe");
            esperarErro(() -> a.auth().cadastrar("Carla Dias", "3333333", "abc", "abc"), "pelo menos");
            esperarErro(() -> a.auth().cadastrar("Carla Dias", "3333333", "abcdef", "abcdeX"), "confirmação");
            esperarErro(() -> a.auth().cadastrar("Carla", "3333333", "abcdef", "abcdef"), "nome completo");
        });

        teste("instalação nova tem 5 laboratórios e 15 horários", () -> {
            Ambiente a = ambiente();
            verificar(a.cadastros().laboratorios(false).size() == 5, "5 laboratórios");
            verificar(a.repo().ler().getHorarios().size() == 15, "15 horários");
        });

        teste("reserva simples e conflito no mesmo laboratório", () -> {
            Ambiente a = ambiente();
            a.agenda().reservar(a.ana(), pedido("lab1", SEGUNDA, "M3", 1, a.redesAna(), a.medio(), null));
            verificar(a.agenda().reservasDoDia(SEGUNDA).size() == 1, "uma reserva no dia");
            esperarErro(() -> a.agenda().reservar(a.bruno(),
                    pedido("lab1", SEGUNDA, "M3", 1, a.algoritmosBruno(), a.superior(), null)), "já está reservado");
            a.agenda().reservar(a.bruno(), pedido("lab2", SEGUNDA, "M3", 1, a.algoritmosBruno(), a.superior(), null));
            verificar(a.agenda().reservasDoDia(SEGUNDA).size() == 2, "duas reservas no dia");
        });

        teste("professor não pode estar em dois laboratórios ao mesmo tempo", () -> {
            Ambiente a = ambiente();
            a.agenda().reservar(a.ana(), pedido("lab1", SEGUNDA, "M4", 1, a.redesAna(), a.medio(), null));
            esperarErro(() -> a.agenda().reservar(a.ana(),
                    pedido("lab2", SEGUNDA, "M4", 1, a.redesAna(), a.superior(), null)), "Você já tem reserva");
        });

        teste("turma não pode estar em dois laboratórios ao mesmo tempo", () -> {
            Ambiente a = ambiente();
            a.agenda().reservar(a.ana(), pedido("lab1", SEGUNDA, "M4", 1, a.redesAna(), a.medio(), null));
            esperarErro(() -> a.agenda().reservar(a.bruno(),
                    pedido("lab2", SEGUNDA, "M4", 1, a.algoritmosBruno(), a.medio(), null)), "A turma");
        });

        teste("não reserva horário que já passou nem fim de semana", () -> {
            Ambiente a = ambiente();
            esperarErro(() -> a.agenda().reservar(a.ana(),
                    pedido("lab1", SEGUNDA, "M1", 1, a.redesAna(), a.medio(), null)), "já passou");
            a.agenda().reservar(a.ana(), pedido("lab1", SEGUNDA, "M2", 1, a.redesAna(), a.medio(), null));
            esperarErro(() -> a.agenda().reservar(a.ana(),
                    pedido("lab1", SEGUNDA.plusDays(5), "M3", 1, a.redesAna(), a.medio(), null)), "fins de semana");
        });

        teste("só reserva com as próprias disciplinas", () -> {
            Ambiente a = ambiente();
            esperarErro(() -> a.agenda().reservar(a.ana(),
                    pedido("lab1", SEGUNDA, "M3", 1, a.algoritmosBruno(), a.medio(), null)), "suas disciplinas");
        });

        teste("aula dupla reserva horários seguidos e não atravessa o intervalo de turno", () -> {
            Ambiente a = ambiente();
            ResultadoReserva r = a.agenda().reservar(a.ana(),
                    pedido("lab3", SEGUNDA, "M5", 2, a.redesAna(), a.medio(), null));
            verificar(r.criadas().size() == 2, "duas reservas (M5 e M6)");
            verificar(a.agenda().maximoHorariosSeguidos("M5") == 2, "máximo a partir de M5 é 2");
            esperarErro(() -> a.agenda().reservar(a.ana(),
                    pedido("lab3", SEGUNDA, "M6", 2, a.redesAna(), a.medio(), null)), "horários seguidos");
        });

        teste("aula dupla é tudo-ou-nada quando um dos horários está ocupado", () -> {
            Ambiente a = ambiente();
            a.agenda().reservar(a.bruno(), pedido("lab1", SEGUNDA, "M4", 1, a.algoritmosBruno(), a.superior(), null));
            esperarErro(() -> a.agenda().reservar(a.ana(),
                    pedido("lab1", SEGUNDA, "M3", 2, a.redesAna(), a.medio(), null)), "já está reservado");
            verificar(a.agenda().reservasDoDia(SEGUNDA).size() == 1, "nada foi gravado");
        });

        teste("reserva semanal pula as semanas com conflito e informa o motivo", () -> {
            Ambiente a = ambiente();
            LocalDate terca = SEGUNDA.plusDays(1);
            a.agenda().reservar(a.bruno(), pedido("lab1", terca.plusWeeks(2), "T1", 1,
                    a.algoritmosBruno(), a.superior(), null));
            ResultadoReserva r = a.agenda().reservar(a.ana(),
                    pedido("lab1", terca, "T1", 1, a.redesAna(), a.medio(), terca.plusWeeks(4)));
            verificar(r.criadas().size() == 4, "4 de 5 semanas criadas, foram " + r.criadas().size());
            verificar(r.ignoradas().size() == 1 && r.ignoradas().get(0).startsWith("17/03/2026"),
                    "a semana de 17/03 foi pulada: " + r.ignoradas());
            String serie = r.criadas().get(0).getSerieId();
            verificar(serie != null && r.criadas().stream().allMatch(x -> serie.equals(x.getSerieId())), "mesma série");
            verificar(a.agenda().reservasFuturasDaSerie(serie) == 4, "4 futuras na série");
        });

        teste("cancelamento: dono e admin podem, outros não", () -> {
            Ambiente a = ambiente();
            String idAna = a.agenda().reservar(a.ana(),
                    pedido("lab1", SEGUNDA, "T2", 1, a.redesAna(), a.medio(), null)).criadas().get(0).getId();
            String idBruno = a.agenda().reservar(a.bruno(),
                    pedido("lab2", SEGUNDA, "T2", 1, a.algoritmosBruno(), a.superior(), null)).criadas().get(0).getId();
            esperarErro(() -> a.agenda().cancelar(a.bruno(), idAna, false), "Só quem fez");
            verificar(a.agenda().cancelar(a.bruno(), idBruno, false) == 1, "Bruno cancela a dele");
            Professor admin = a.ana();
            String idBruno2 = a.agenda().reservar(a.bruno(),
                    pedido("lab2", SEGUNDA, "T3", 1, a.algoritmosBruno(), a.superior(), null)).criadas().get(0).getId();
            verificar(a.agenda().cancelar(admin, idBruno2, false) == 1, "admin cancela de outro");
            esperarErro(() -> a.agenda().cancelar(a.ana(), idBruno2, false), "não existe mais");
        });

        teste("cancelar série remove só as reservas futuras da série", () -> {
            Ambiente a = ambiente();
            ResultadoReserva r = a.agenda().reservar(a.bruno(),
                    pedido("lab4", SEGUNDA, "N1", 1, a.algoritmosBruno(), a.superior(), SEGUNDA.plusWeeks(3)));
            a.agenda().reservar(a.bruno(), pedido("lab4", SEGUNDA, "N2", 1, a.algoritmosBruno(), a.superior(), null));
            int removidas = a.agenda().cancelar(a.bruno(), r.criadas().get(2).getId(), true);
            verificar(removidas == 4, "4 removidas, foram " + removidas);
            verificar(a.agenda().reservasDoProfessor(a.bruno(), true).size() == 1, "sobrou a avulsa");
        });

        teste("dados persistem e outro computador enxerga as reservas", () -> {
            Path pasta = Files.createTempDirectory("agendamento-teste");
            pastas.add(pasta);
            Ambiente pc1 = ambiente(pasta);
            Ambiente pc2 = ambiente(pasta);
            pc1.agenda().reservar(pc1.ana(), pedido("lab5", SEGUNDA, "T4", 1, pc1.redesAna(), pc1.medio(), null));
            esperarErro(() -> pc2.agenda().reservar(pc2.bruno(),
                    pedido("lab5", SEGUNDA, "T4", 1, pc2.algoritmosBruno(), pc2.superior(), null)), "já está reservado");
            verificar(pc2.agenda().reservasDoDia(SEGUNDA).size() == 1, "pc2 vê a reserva do pc1");
            Ambiente reaberto = ambiente(pasta);
            verificar(reaberto.agenda().reservasDoDia(SEGUNDA).size() == 1, "reserva sobrevive ao reiniciar");
            verificar(reaberto.repo().ler().getProfessores().size() == 2, "sem cadastros duplicados");
        });

        teste("arquivo danificado não é sobrescrito", () -> {
            Path pasta = Files.createTempDirectory("agendamento-teste");
            pastas.add(pasta);
            Path arquivo = pasta.resolve(RepositorioDados.NOME_ARQUIVO);
            Files.writeString(arquivo, "{ isto não é json");
            try {
                new RepositorioDados(pasta);
                verificar(false, "deveria recusar o arquivo danificado");
            } catch (RuntimeException e) {
                verificar(e.getMessage().contains("danificado"), "mensagem explica o problema");
            }
            verificar(Files.readString(arquivo).equals("{ isto não é json"), "arquivo intacto");
        });

        teste("textos com acentos, aspas e quebras de linha sobrevivem ao JSON", () -> {
            Ambiente a = ambiente();
            Turma t = a.cadastros().criarTurma(a.ana(), "Técnico em \"Informática\" \\ Integrado", NivelEnsino.ENSINO_MEDIO);
            RepositorioDados outro = new RepositorioDados(a.repo().getPasta());
            verificar(outro.ler().turma(t.getId()).map(Turma::getNome).orElse("")
                    .equals("Técnico em \"Informática\" \\ Integrado"), "nome preservado");
        });

        teste("turmas e disciplinas duplicadas são recusadas (ignorando acentos e maiúsculas)", () -> {
            Ambiente a = ambiente();
            esperarErro(() -> a.cadastros().criarTurma(a.bruno(), "2º ano informatica a", NivelEnsino.ENSINO_MEDIO), "Já existe");
            esperarErro(() -> a.cadastros().adicionarDisciplina(a.ana(), "REDES"), "já cadastrou");
        });

        teste("regras de administração", () -> {
            Ambiente a = ambiente();
            esperarErro(() -> a.cadastros().salvarLaboratorio(a.bruno(), null, "Lab Novo", "", 30), "coordenação");
            a.cadastros().salvarLaboratorio(a.ana(), null, "Laboratório de Redes", "", 30);
            verificar(a.cadastros().laboratorios(false).size() == 6, "6 laboratórios");
            esperarErro(() -> a.cadastros().definirPapel(a.ana(), "1111111", Papel.PROFESSOR), "ao menos um administrador");
            esperarErro(() -> a.cadastros().alterarAtivoUsuario(a.ana(), "1111111", false), "próprio cadastro");
            a.agenda().reservar(a.bruno(), pedido("lab1", SEGUNDA, "N3", 1, a.algoritmosBruno(), a.superior(), null));
            esperarErro(() -> a.cadastros().alterarAtivoLaboratorio(a.ana(), "lab1", false), "Cancele-as");
            a.cadastros().alterarAtivoUsuario(a.ana(), "2222222", false);
            esperarErro(() -> a.auth().autenticar("2222222", "segredo2"), "desativado");
        });

        teste("coordenação redefine a senha de um professor", () -> {
            Ambiente a = ambiente();
            a.auth().redefinirSenha(a.ana(), "2222222", "novaSenha");
            verificar(a.auth().autenticar("2222222", "novaSenha") != null, "login com a senha nova");
            esperarErro(() -> a.auth().redefinirSenha(a.bruno(), "1111111", "hackeada"), "coordenação");
        });

        limpar();
        System.out.println();
        if (falhas > 0) {
            System.out.println(falhas + " verificação(ões) falharam.");
            System.exit(1);
        }
        System.out.println("Todos os testes passaram.");
    }

    private static void limpar() throws IOException {
        for (Path pasta : pastas) {
            try (Stream<Path> arquivos = Files.walk(pasta)) {
                for (Path p : arquivos.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(p);
                }
            }
        }
    }
}
