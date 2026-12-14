package ifpb.edu.br.main.view;

import javax.swing.JToggleButton;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class Chip extends JToggleButton {

    public Chip(String texto) {
        super(texto);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Tema.fonte(Font.BOLD, 12.5f));
        setBorder(Tema.margem(6, 14, 6, 14));
        addItemListener(e -> setForeground(isSelected() ? java.awt.Color.WHITE : Tema.TEXTO));
        setForeground(Tema.TEXTO);
    }

    @Override
    public void updateUI() {
        setUI(new BasicToggleButtonUI());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        if (isSelected()) {
            g2.setColor(getModel().isRollover() ? Tema.PRIMARIA_ESCURA : Tema.PRIMARIA);
            g2.fillRoundRect(0, 0, w, h, h, h);
        } else {
            g2.setColor(getModel().isRollover() ? Tema.PRIMARIA_SUAVE : Tema.SUPERFICIE);
            g2.fillRoundRect(0, 0, w, h, h, h);
            g2.setColor(getModel().isRollover() ? Tema.PRIMARIA : Tema.BORDA);
            g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
        }
        if (isFocusOwner()) {
            g2.setColor(isSelected() ? java.awt.Color.WHITE : Tema.PRIMARIA);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(2, 2, w - 5, h - 5, h - 4, h - 4);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
