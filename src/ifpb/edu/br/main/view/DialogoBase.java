package ifpb.edu.br.main.view;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;

public abstract class DialogoBase extends JDialog {
    protected final JPanel botoesEsquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    protected final JPanel botoesDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    protected DialogoBase(Component pai, String titulo) {
        super(pai == null ? null : pai instanceof Window w ? w : SwingUtilities.getWindowAncestor(pai), titulo,
                ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "fechar");
        getRootPane().getActionMap().put("fechar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    protected void montar(JComponent conteudo) {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.SUPERFICIE);
        conteudo.setBorder(BorderFactory.createCompoundBorder(conteudo.getBorder(), Tema.margem(20, 24, 16, 24)));
        raiz.add(conteudo, BorderLayout.CENTER);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.FUNDO);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA), Tema.margem(12, 16, 12, 16)));
        botoesEsquerda.setOpaque(false);
        botoesDireita.setOpaque(false);
        barra.add(botoesEsquerda, BorderLayout.WEST);
        barra.add(botoesDireita, BorderLayout.EAST);
        raiz.add(barra, BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setLocationRelativeTo(getOwner());
    }
}
