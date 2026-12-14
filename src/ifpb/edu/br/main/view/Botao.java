package ifpb.edu.br.main.view;

import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class Botao extends JButton {
    public enum Estilo { PRIMARIO, SECUNDARIO, PERIGO, TEXTO, CABECALHO }

    private final Estilo estilo;

    public Botao(String texto, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Tema.fonte(Font.BOLD, 13));
        setBorder(estilo == Estilo.TEXTO ? Tema.margem(4, 6, 4, 6) : Tema.margem(8, 16, 8, 16));
        setForeground(switch (estilo) {
            case PRIMARIO, PERIGO, CABECALHO -> Color.WHITE;
            case SECUNDARIO -> Tema.TEXTO;
            case TEXTO -> Tema.PRIMARIA;
        });
    }

    public static Botao primario(String texto) {
        return new Botao(texto, Estilo.PRIMARIO);
    }

    public static Botao secundario(String texto) {
        return new Botao(texto, Estilo.SECUNDARIO);
    }

    public static Botao perigo(String texto) {
        return new Botao(texto, Estilo.PERIGO);
    }

    public static Botao link(String texto) {
        return new Botao(texto, Estilo.TEXTO);
    }

    @Override
    public void updateUI() {
        setUI(new BasicButtonUI());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!isEnabled()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        }
        ButtonModel m = getModel();
        boolean pressionado = m.isArmed() && m.isPressed();
        boolean sobre = m.isRollover();
        Color fundo = switch (estilo) {
            case PRIMARIO -> pressionado ? Tema.PRIMARIA_ESCURA.darker() : sobre ? Tema.PRIMARIA_ESCURA : Tema.PRIMARIA;
            case PERIGO -> pressionado ? Tema.PERIGO.darker().darker() : sobre ? Tema.PERIGO.darker() : Tema.PERIGO;
            case SECUNDARIO -> pressionado ? Tema.OCUPADO_HOVER : sobre ? Tema.OCUPADO : Tema.SUPERFICIE;
            case TEXTO -> pressionado || sobre ? Tema.PRIMARIA_SUAVE : null;
            case CABECALHO -> pressionado ? new Color(255, 255, 255, 70) : sobre ? new Color(255, 255, 255, 40) : null;
        };
        int w = getWidth();
        int h = getHeight();
        if (fundo != null) {
            g2.setColor(fundo);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
        }
        if (estilo == Estilo.SECUNDARIO) {
            g2.setColor(Tema.BORDA);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
        }
        if (isFocusOwner()) {
            g2.setColor(estilo == Estilo.CABECALHO ? Color.WHITE : Tema.PRIMARIA);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 9, 9);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
