package ifpb.edu.br.main.view;

import ifpb.edu.br.main.controller.Controlador;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;

public class GerenciadorDeTelas extends JFrame {
    private final Controlador controlador;
    private final CardLayout cartoes = new CardLayout();
    private final JPanel conteudo = new JPanel(cartoes);
    private final TelaLogin telaLogin;
    private final TelaCadastro telaCadastro;
    private TelaPrincipal telaPrincipal;

    public GerenciadorDeTelas(Controlador controlador) {
        super("Agendamento de Laboratórios — IFPB");
        this.controlador = controlador;
        setIconImages(Tema.icones());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 660));
        setSize(1280, 840);
        setLocationRelativeTo(null);

        telaLogin = new TelaLogin(this, controlador);
        telaCadastro = new TelaCadastro(this, controlador);
        conteudo.add(telaLogin, "login");
        conteudo.add(telaCadastro, "cadastro");
        setContentPane(conteudo);
        mostrarLogin();
    }

    public void mostrarLogin() {
        if (telaPrincipal != null) {
            telaPrincipal.encerrar();
            conteudo.remove(telaPrincipal);
            telaPrincipal = null;
        }
        controlador.sair();
        telaLogin.preparar();
        cartoes.show(conteudo, "login");
    }

    public void mostrarCadastro() {
        telaCadastro.preparar();
        cartoes.show(conteudo, "cadastro");
    }

    public void abrirAgenda() {
        telaPrincipal = new TelaPrincipal(this, controlador);
        conteudo.add(telaPrincipal, "agenda");
        cartoes.show(conteudo, "agenda");
    }
}
