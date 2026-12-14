package ifpb.edu.br.main.view;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

public final class Icones {
    public enum Direcao { ESQUERDA, DIREITA, BAIXO }

    private Icones() {
    }

    public static Icon seta(Direcao direcao, int tamanho) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getForeground());
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                float s = tamanho;
                float m = s / 2f;
                float a = s * 0.28f;
                Path2D p = new Path2D.Float();
                switch (direcao) {
                    case ESQUERDA -> {
                        p.moveTo(x + m + a / 2, y + m - a);
                        p.lineTo(x + m - a / 2, y + m);
                        p.lineTo(x + m + a / 2, y + m + a);
                    }
                    case DIREITA -> {
                        p.moveTo(x + m - a / 2, y + m - a);
                        p.lineTo(x + m + a / 2, y + m);
                        p.lineTo(x + m - a / 2, y + m + a);
                    }
                    case BAIXO -> {
                        p.moveTo(x + m - a, y + m - a / 2);
                        p.lineTo(x + m, y + m + a / 2);
                        p.lineTo(x + m + a, y + m - a / 2);
                    }
                }
                g2.draw(p);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return tamanho;
            }

            @Override
            public int getIconHeight() {
                return tamanho;
            }
        };
    }
}
