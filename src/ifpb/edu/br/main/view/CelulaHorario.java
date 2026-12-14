package ifpb.edu.br.main.view;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class CelulaHorario extends JComponent {
    public enum Estado { LIVRE, LIVRE_PASSADO, MINHA, OCUPADA }

    private static final Font FONTE_TITULO = Tema.fonte(Font.BOLD, 12.5f);
    private static final Font FONTE_TEXTO = Tema.fonte(Font.PLAIN, 11.5f);

    private final Estado estado;
    private final String[] linhas;
    private final Color faixa;
    private final boolean passada;
    private boolean sobre;

    public CelulaHorario(Estado estado, String[] linhas, Color faixa, boolean passada, Runnable aoClicar) {
        this.estado = estado;
        this.linhas = linhas;
        this.faixa = faixa;
        this.passada = passada;
        setPreferredSize(new Dimension(120, 58));
        setMinimumSize(new Dimension(70, 58));
        boolean clicavel = aoClicar != null;
        setFocusable(clicavel);
        if (!clicavel) {
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                sobre = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                sobre = false;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1 && contains(e.getPoint())) {
                    aoClicar.run();
                }
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
        getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "ativar");
        getInputMap().put(KeyStroke.getKeyStroke("SPACE"), "ativar");
        getActionMap().put("ativar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aoClicar.run();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        Shape forma = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 10, 10);

        if (passada && (estado == Estado.MINHA || estado == Estado.OCUPADA)) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        }

        Color fundo;
        Color borda;
        Color corTitulo;
        Color corTexto;
        switch (estado) {
            case LIVRE -> {
                fundo = sobre ? Tema.PRIMARIA_SUAVE : Tema.SUPERFICIE;
                borda = sobre ? Tema.PRIMARIA : Tema.BORDA;
                corTitulo = sobre ? Tema.PRIMARIA : Tema.TEXTO_FRACO;
                corTexto = corTitulo;
            }
            case LIVRE_PASSADO -> {
                fundo = Tema.PASSADO;
                borda = Tema.PASSADO;
                corTitulo = Tema.TEXTO_FRACO;
                corTexto = corTitulo;
            }
            case MINHA -> {
                fundo = sobre ? Tema.PRIMARIA_ESCURA : Tema.PRIMARIA;
                borda = fundo;
                corTitulo = Color.WHITE;
                corTexto = new Color(255, 255, 255, 215);
            }
            default -> {
                fundo = sobre ? Tema.OCUPADO_HOVER : Tema.OCUPADO;
                borda = sobre ? Tema.TEXTO_FRACO : Tema.OCUPADO_HOVER;
                corTitulo = Tema.TEXTO;
                corTexto = Tema.TEXTO_SUAVE;
            }
        }
        g2.setColor(fundo);
        g2.fill(forma);
        g2.setColor(borda);
        g2.draw(forma);

        int xTexto = 10;
        if (faixa != null && (estado == Estado.MINHA || estado == Estado.OCUPADA)) {
            Shape clipAnterior = g2.getClip();
            g2.clip(forma);
            g2.setColor(faixa);
            g2.fillRect(0, 0, 5, h);
            g2.setClip(clipAnterior);
            xTexto = 13;
        }

        if (estado == Estado.LIVRE) {
            desenharCentralizado(g2, sobre ? "+ Reservar" : "Livre", sobre ? FONTE_TITULO : FONTE_TEXTO, corTitulo, w, h);
        } else if (estado == Estado.MINHA || estado == Estado.OCUPADA) {
            desenharLinhas(g2, xTexto, w - xTexto - 8, h, corTitulo, corTexto);
        }

        if (isFocusOwner()) {
            g2.setComposite(AlphaComposite.SrcOver);
            g2.setColor(estado == Estado.MINHA ? Color.WHITE : Tema.PRIMARIA);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(2, 2, w - 5, h - 5, 8, 8);
        }
        g2.dispose();
    }

    private void desenharLinhas(Graphics2D g2, int x, int larguraMax, int h, Color corTitulo, Color corTexto) {
        int quantidade = linhas.length;
        FontMetrics fmTitulo = g2.getFontMetrics(FONTE_TITULO);
        FontMetrics fmTexto = g2.getFontMetrics(FONTE_TEXTO);
        int alturaTotal = fmTitulo.getHeight() + (quantidade - 1) * fmTexto.getHeight();
        int y = Math.max(2, (h - alturaTotal) / 2);
        for (int i = 0; i < quantidade; i++) {
            FontMetrics fm = i == 0 ? fmTitulo : fmTexto;
            g2.setFont(i == 0 ? FONTE_TITULO : FONTE_TEXTO);
            g2.setColor(i == 0 ? corTitulo : corTexto);
            g2.drawString(cortar(linhas[i], fm, larguraMax), x, y + fm.getAscent());
            y += fm.getHeight();
        }
    }

    private static void desenharCentralizado(Graphics2D g2, String texto, Font fonte, Color cor, int w, int h) {
        g2.setFont(fonte);
        g2.setColor(cor);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, (w - fm.stringWidth(texto)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
    }

    private static String cortar(String texto, FontMetrics fm, int larguraMax) {
        if (fm.stringWidth(texto) <= larguraMax) {
            return texto;
        }
        String reticencias = "…";
        int fim = texto.length();
        while (fim > 0 && fm.stringWidth(texto.substring(0, fim) + reticencias) > larguraMax) {
            fim--;
        }
        return texto.substring(0, fim).stripTrailing() + reticencias;
    }
}
