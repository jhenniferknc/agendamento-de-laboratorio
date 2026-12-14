package ifpb.edu.br.main.view;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class Formulario extends JPanel {
    private final GridBagConstraints c = new GridBagConstraints();

    public Formulario() {
        super(new GridBagLayout());
        setOpaque(false);
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
    }

    public Formulario adicionar(JComponent componente, int espacoAntes) {
        c.insets = new Insets(espacoAntes, 0, 0, 0);
        add(componente, c);
        c.gridy++;
        return this;
    }

    public Formulario campo(String rotulo, JComponent componente) {
        adicionar(Tema.rotulo(rotulo), 12);
        return adicionar(componente, 5);
    }
}
