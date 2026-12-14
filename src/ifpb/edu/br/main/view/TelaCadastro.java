package ifpb.edu.br.main.view;

import ifpb.edu.br.main.controller.Controlador;
import ifpb.edu.br.main.dao.ErroPersistencia;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.service.RegraNegocioException;
import ifpb.edu.br.main.service.ServicoAutenticacao;

import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;

public class TelaCadastro extends JPanel {
    private final GerenciadorDeTelas janela;
    private final Controlador controlador;
    private final JTextField campoNome = new JTextField(24);
    private final JTextField campoMatricula = new JTextField(24);
    private final JPasswordField campoSenha = new JPasswordField(24);
    private final JPasswordField campoConfirmacao = new JPasswordField(24);
    private final RotuloErro erro = new RotuloErro(320);

    public TelaCadastro(GerenciadorDeTelas janela, Controlador controlador) {
        super(new GridBagLayout());
        this.janela = janela;
        this.controlador = controlador;
        setBackground(Tema.FUNDO);

        Cartao cartao = new Cartao(new BorderLayout());
        cartao.setBorder(Tema.margem(30, 36, 30, 36));

        Botao criar = Botao.primario("Criar conta e entrar");
        Botao voltar = Botao.link("Voltar ao login");
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        rodape.setOpaque(false);
        rodape.add(Tema.textoSuave("Já tem cadastro?"));
        rodape.add(voltar);

        Formulario form = new Formulario()
                .adicionar(Tema.titulo("Criar conta", 22), 0)
                .adicionar(Tema.textoSuave("Depois de entrar, cadastre suas disciplinas para reservar."), 4)
                .campo("Nome completo", campoNome)
                .campo("Matrícula (SIAPE)", campoMatricula)
                .campo("Senha (mínimo " + ServicoAutenticacao.TAMANHO_MINIMO_SENHA + " caracteres)", campoSenha)
                .campo("Confirme a senha", campoConfirmacao)
                .adicionar(erro, 10)
                .adicionar(criar, 18)
                .adicionar(rodape, 14);
        cartao.add(form);
        add(cartao);

        criar.addActionListener(e -> cadastrar());
        campoConfirmacao.addActionListener(e -> cadastrar());
        voltar.addActionListener(e -> janela.mostrarLogin());
    }

    public void preparar() {
        campoNome.setText("");
        campoMatricula.setText("");
        campoSenha.setText("");
        campoConfirmacao.setText("");
        erro.esconder();
        SwingUtilities.invokeLater(campoNome::requestFocusInWindow);
    }

    private void cadastrar() {
        try {
            Professor professor = controlador.cadastrarEEntrar(campoNome.getText(), campoMatricula.getText(),
                    new String(campoSenha.getPassword()), new String(campoConfirmacao.getPassword()));
            janela.abrirAgenda();
            if (professor.isAdmin()) {
                Mensagens.info(janela, "Bem-vindo(a)!",
                        "Você é o primeiro usuário do sistema e foi definido(a) como administrador(a).\n\n"
                                + "Use o menu \"Administração\" para renomear os laboratórios, cadastrar turmas "
                                + "e gerenciar os professores.");
            }
        } catch (RegraNegocioException | ErroPersistencia e) {
            erro.mostrar(e.getMessage());
        }
    }
}
