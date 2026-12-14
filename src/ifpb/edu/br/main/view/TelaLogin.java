package ifpb.edu.br.main.view;

import ifpb.edu.br.main.controller.Controlador;
import ifpb.edu.br.main.dao.ErroPersistencia;
import ifpb.edu.br.main.service.RegraNegocioException;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;

public class TelaLogin extends JPanel {
    private final GerenciadorDeTelas janela;
    private final Controlador controlador;
    private final JTextField campoMatricula = new JTextField(22);
    private final JPasswordField campoSenha = new JPasswordField(22);
    private final RotuloErro erro = new RotuloErro(300);

    public TelaLogin(GerenciadorDeTelas janela, Controlador controlador) {
        super(new GridBagLayout());
        this.janela = janela;
        this.controlador = controlador;
        setBackground(Tema.FUNDO);

        Cartao cartao = new Cartao(new BorderLayout());
        cartao.setBorder(Tema.margem(32, 36, 32, 36));

        JLabel icone = new JLabel(new ImageIcon(Tema.icone(56)));
        icone.setHorizontalAlignment(JLabel.LEFT);
        JLabel titulo = Tema.titulo("Agendamento de Laboratórios", 22);
        JLabel subtitulo = Tema.textoSuave("IFPB · reserve os laboratórios sem conflitos");

        Botao entrar = Botao.primario("Entrar");
        Botao criarConta = Botao.link("Criar conta");

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        rodape.setOpaque(false);
        rodape.add(Tema.textoSuave("Ainda não tem cadastro?"));
        rodape.add(criarConta);

        Formulario form = new Formulario()
                .adicionar(icone, 0)
                .adicionar(titulo, 14)
                .adicionar(subtitulo, 4)
                .campo("Matrícula (SIAPE)", campoMatricula)
                .campo("Senha", campoSenha)
                .adicionar(erro, 10)
                .adicionar(entrar, 18)
                .adicionar(new JSeparator(), 22)
                .adicionar(rodape, 12);
        cartao.add(form);
        add(cartao);

        titulo.setFont(Tema.fonte(Font.BOLD, 22));
        entrar.addActionListener(e -> entrar());
        campoMatricula.addActionListener(e -> campoSenha.requestFocusInWindow());
        campoSenha.addActionListener(e -> entrar());
        criarConta.addActionListener(e -> janela.mostrarCadastro());
    }

    public void preparar() {
        campoSenha.setText("");
        erro.esconder();
        SwingUtilities.invokeLater(() -> (campoMatricula.getText().isEmpty() ? campoMatricula : campoSenha)
                .requestFocusInWindow());
    }

    private void entrar() {
        try {
            controlador.entrar(campoMatricula.getText(), new String(campoSenha.getPassword()));
            campoSenha.setText("");
            erro.esconder();
            janela.abrirAgenda();
        } catch (RegraNegocioException | ErroPersistencia e) {
            erro.mostrar(e.getMessage());
            campoSenha.selectAll();
            campoSenha.requestFocusInWindow();
        }
    }
}
