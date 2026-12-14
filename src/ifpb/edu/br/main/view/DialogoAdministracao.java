package ifpb.edu.br.main.view;

import ifpb.edu.br.main.controller.Controlador;
import ifpb.edu.br.main.dao.ErroPersistencia;
import ifpb.edu.br.main.model.Laboratorio;
import ifpb.edu.br.main.model.Papel;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.model.Turma;
import ifpb.edu.br.main.service.RegraNegocioException;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class DialogoAdministracao extends DialogoBase {
    private final Controlador controlador;

    private final ModeloTabela<Laboratorio> modeloLabs = new ModeloTabela<>(
            new String[]{"Nome", "Capacidade", "Descrição", "Situação"},
            l -> new Object[]{l.getNome(), l.getCapacidade() > 0 ? l.getCapacidade() : "—", l.getDescricao(),
                    l.isAtivo() ? "Ativo" : "Desativado"});
    private final ModeloTabela<Turma> modeloTurmas = new ModeloTabela<>(
            new String[]{"Turma", "Nível", "Situação"},
            t -> new Object[]{t.getNome(), t.getNivel().getDescricao(), t.isAtiva() ? "Ativa" : "Desativada"});
    private final ModeloTabela<Professor> modeloUsuarios = new ModeloTabela<>(
            new String[]{"Nome", "Matrícula", "Perfil", "Situação"},
            p -> new Object[]{p.getNome(), p.getMatricula(), p.getPapel().getDescricao(),
                    p.isAtivo() ? "Ativo" : "Desativado"});

    private final JTable tabelaLabs = modeloLabs.criarTabela(false);
    private final JTable tabelaTurmas = modeloTurmas.criarTabela(false);
    private final JTable tabelaUsuarios = modeloUsuarios.criarTabela(false);

    private DialogoAdministracao(Component pai, Controlador controlador) {
        super(pai, "Administração");
        this.controlador = controlador;

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Laboratórios", aba(tabelaLabs,
                botao("Novo laboratório", true, e -> novoLaboratorio()),
                botao("Editar", false, e -> editarLaboratorio()),
                botao("Ativar / desativar", false, e -> alternarLaboratorio())));
        abas.addTab("Turmas", aba(tabelaTurmas,
                botao("Nova turma", true, e -> novaTurma()),
                botao("Editar", false, e -> editarTurma()),
                botao("Ativar / desativar", false, e -> alternarTurma())));
        abas.addTab("Professores", aba(tabelaUsuarios,
                botao("Tornar admin / professor", false, e -> alternarPapel()),
                botao("Ativar / desativar", false, e -> alternarUsuario()),
                botao("Redefinir senha", false, e -> redefinirSenha())));

        aoClicarDuasVezes(tabelaLabs, this::editarLaboratorio);
        aoClicarDuasVezes(tabelaTurmas, this::editarTurma);

        Botao fechar = Botao.secundario("Fechar");
        fechar.addActionListener(e -> dispose());
        botoesDireita.add(fechar);

        carregar();
        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setOpaque(false);
        conteudo.add(abas);
        montar(conteudo);
    }

    public static void abrir(Component pai, Controlador controlador) {
        new DialogoAdministracao(pai, controlador).setVisible(true);
    }

    private static JComponent aba(JTable tabela, Botao... botoes) {
        JPanel painel = new JPanel(new BorderLayout(12, 0));
        painel.setOpaque(false);
        painel.setBorder(Tema.margem(12, 4, 4, 4));
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setPreferredSize(new Dimension(640, 340));
        painel.add(rolagem, BorderLayout.CENTER);
        JPanel acoes = new JPanel(new GridLayout(0, 1, 0, 8));
        acoes.setOpaque(false);
        for (Botao b : botoes) {
            acoes.add(b);
        }
        JPanel coluna = new JPanel(new BorderLayout());
        coluna.setOpaque(false);
        coluna.add(acoes, BorderLayout.NORTH);
        painel.add(coluna, BorderLayout.EAST);
        return painel;
    }

    private static Botao botao(String texto, boolean primario, java.awt.event.ActionListener acao) {
        Botao b = primario ? Botao.primario(texto) : Botao.secundario(texto);
        b.addActionListener(acao);
        return b;
    }

    private static void aoClicarDuasVezes(JTable tabela, Runnable acao) {
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() >= 0) {
                    acao.run();
                }
            }
        });
    }

    private void carregar() {
        modeloLabs.setItens(controlador.cadastros().laboratorios(true));
        modeloTurmas.setItens(controlador.cadastros().turmas(true));
        modeloUsuarios.setItens(controlador.cadastros().usuarios());
    }

    private <T> T selecionado(JTable tabela, ModeloTabela<T> modelo) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Mensagens.aviso(this, "Administração", "Selecione um item na lista.");
            return null;
        }
        return modelo.item(linha);
    }

    private void executar(JTable tabela, Runnable acao) {
        int linha = tabela.getSelectedRow();
        try {
            acao.run();
        } catch (RegraNegocioException | ErroPersistencia e) {
            Mensagens.erro(this, "Não foi possível concluir", e.getMessage());
        }
        carregar();
        if (linha >= 0 && linha < tabela.getRowCount()) {
            tabela.setRowSelectionInterval(linha, linha);
        }
    }

    private Professor admin() {
        return controlador.getUsuario();
    }

    private void novoLaboratorio() {
        Formularios.DadosLaboratorio d = Formularios.pedirLaboratorio(this, "Novo laboratório", null);
        if (d != null) {
            executar(tabelaLabs, () -> controlador.cadastros().salvarLaboratorio(admin(), null, d.nome(), d.descricao(), d.capacidade()));
        }
    }

    private void editarLaboratorio() {
        Laboratorio lab = selecionado(tabelaLabs, modeloLabs);
        if (lab == null) {
            return;
        }
        Formularios.DadosLaboratorio d = Formularios.pedirLaboratorio(this, "Editar laboratório", lab);
        if (d != null) {
            executar(tabelaLabs, () -> controlador.cadastros().salvarLaboratorio(admin(), lab.getId(), d.nome(), d.descricao(), d.capacidade()));
        }
    }

    private void alternarLaboratorio() {
        Laboratorio lab = selecionado(tabelaLabs, modeloLabs);
        if (lab != null) {
            executar(tabelaLabs, () -> controlador.cadastros().alterarAtivoLaboratorio(admin(), lab.getId(), !lab.isAtivo()));
        }
    }

    private void novaTurma() {
        Formularios.DadosTurma d = Formularios.pedirTurma(this, "Nova turma", null);
        if (d != null) {
            executar(tabelaTurmas, () -> controlador.cadastros().criarTurma(admin(), d.nome(), d.nivel()));
        }
    }

    private void editarTurma() {
        Turma turma = selecionado(tabelaTurmas, modeloTurmas);
        if (turma == null) {
            return;
        }
        Formularios.DadosTurma d = Formularios.pedirTurma(this, "Editar turma", turma);
        if (d != null) {
            executar(tabelaTurmas, () -> controlador.cadastros().salvarTurma(admin(), turma.getId(), d.nome(), d.nivel()));
        }
    }

    private void alternarTurma() {
        Turma turma = selecionado(tabelaTurmas, modeloTurmas);
        if (turma != null) {
            executar(tabelaTurmas, () -> controlador.cadastros().alterarAtivaTurma(admin(), turma.getId(), !turma.isAtiva()));
        }
    }

    private void alternarPapel() {
        comUsuario(p -> {
            Papel novo = p.isAdmin() ? Papel.PROFESSOR : Papel.ADMIN;
            if (Mensagens.confirmar(this, "Alterar perfil", "Alterar o perfil de " + p.getNome() + " para "
                    + novo.getDescricao() + "?", "Alterar")) {
                executar(tabelaUsuarios, () -> controlador.cadastros().definirPapel(admin(), p.getMatricula(), novo));
            }
        });
    }

    private void alternarUsuario() {
        comUsuario(p -> {
            String acao = p.isAtivo() ? "Desativar" : "Reativar";
            String detalhe = p.isAtivo() ? "\n\nO(a) professor(a) não conseguirá mais entrar. As reservas existentes continuam." : "";
            if (Mensagens.confirmar(this, acao + " cadastro", acao + " o cadastro de " + p.getNome() + "?" + detalhe, acao)) {
                executar(tabelaUsuarios, () -> controlador.cadastros().alterarAtivoUsuario(admin(), p.getMatricula(), !p.isAtivo()));
            }
        });
    }

    private void redefinirSenha() {
        comUsuario(p -> {
            String senha = Formularios.pedirSenha(this, "Redefinir senha",
                    "Nova senha para " + p.getNome() + " (informe a ele(a) pessoalmente)");
            if (senha != null) {
                executar(tabelaUsuarios, () -> {
                    controlador.autenticacao().redefinirSenha(admin(), p.getMatricula(), senha);
                    Mensagens.info(this, "Senha redefinida", "A senha de " + p.getNome() + " foi redefinida.");
                });
            }
        });
    }

    private void comUsuario(Consumer<Professor> acao) {
        Professor p = selecionado(tabelaUsuarios, modeloUsuarios);
        if (p != null) {
            acao.accept(p);
        }
    }
}
