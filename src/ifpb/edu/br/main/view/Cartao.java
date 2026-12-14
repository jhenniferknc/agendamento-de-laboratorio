package ifpb.edu.br.main.view;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

public class Cartao extends JPanel {
    private final Color fundo;

    public Cartao(LayoutManager layout) {
        this(layout, Tema.SUPERFICIE);
    }

    public Cartao(LayoutManager layout, Color fundo) {
        super(layout);
        this.fundo = fundo;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0, 0, 0, 12));
        g2.fillRoundRect(1, 3, getWidth() - 2, getHeight() - 3, 18, 18);
        g2.setColor(fundo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 3, 16, 16);
        g2.setColor(Tema.BORDA);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 3, 16, 16);
        g2.dispose();
    }
}
