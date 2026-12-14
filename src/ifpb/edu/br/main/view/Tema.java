package ifpb.edu.br.main.view;

import ifpb.edu.br.main.model.NivelEnsino;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.List;

public final class Tema {
    public static final Color PRIMARIA = new Color(0x9D1888);
    public static final Color PRIMARIA_ESCURA = new Color(0x7B1169);
    public static final Color PRIMARIA_SUAVE = new Color(0xFBEDF7);
    public static final Color FUNDO = new Color(0xF5F3F7);
    public static final Color SUPERFICIE = Color.WHITE;
    public static final Color BORDA = new Color(0xE3DDE7);
    public static final Color TEXTO = new Color(0x2A2230);
    public static final Color TEXTO_SUAVE = new Color(0x6F6677);
    public static final Color TEXTO_FRACO = new Color(0xB4ACBA);
    public static final Color OCUPADO = new Color(0xEEEAF1);
    public static final Color OCUPADO_HOVER = new Color(0xE3DDE8);
    public static final Color PASSADO = new Color(0xF1EFF3);
    public static final Color PERIGO = new Color(0xB3261E);
    public static final Color SUCESSO = new Color(0x1E7D4F);

    private static final String FAMILIA = escolherFamilia();

    private Tema() {
    }

    public static Color corDoNivel(NivelEnsino nivel) {
        return switch (nivel) {
            case ENSINO_MEDIO -> new Color(0x168A6E);
            case GRADUACAO -> new Color(0xD27A06);
            case OUTRO -> new Color(0x5468C4);
        };
    }

    public static Font fonte(int estilo, float tamanho) {
        return new Font(FAMILIA, estilo, Math.round(tamanho)).deriveFont(tamanho);
    }

    public static void instalar() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        UIManager.put("control", FUNDO);
        UIManager.put("nimbusBase", new Color(0x6A5A72));
        UIManager.put("nimbusFocus", new Color(0xC873B9));
        UIManager.put("nimbusSelectionBackground", PRIMARIA);
        UIManager.put("nimbusLightBackground", SUPERFICIE);
        UIManager.put("text", TEXTO);
        UIManager.put("info", SUPERFICIE);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
        }
        UIManager.getLookAndFeelDefaults().put("defaultFont", fonte(Font.PLAIN, 13));
        ToolTipManager.sharedInstance().setInitialDelay(350);
        ToolTipManager.sharedInstance().setDismissDelay(20_000);
    }

    public static JLabel titulo(String texto, float tamanho) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte(Font.BOLD, tamanho));
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte(Font.BOLD, 12.5f));
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel textoSuave(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fonte(Font.PLAIN, 12.5f));
        l.setForeground(TEXTO_SUAVE);
        return l;
    }

    public static JPanel linha(JComponent principal, JComponent direita) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.add(principal, BorderLayout.CENTER);
        p.add(direita, BorderLayout.EAST);
        return p;
    }

    public static Border margem(int topo, int esquerda, int baixo, int direita) {
        return BorderFactory.createEmptyBorder(topo, esquerda, baixo, direita);
    }

    public static BufferedImage icone(int tamanho) {
        BufferedImage img = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        float s = tamanho / 64f;
        g.setColor(PRIMARIA);
        g.fillRoundRect(0, 0, tamanho, tamanho, Math.round(16 * s), Math.round(16 * s));
        g.setColor(Color.WHITE);
        g.fillRoundRect(Math.round(12 * s), Math.round(16 * s), Math.round(40 * s), Math.round(36 * s),
                Math.round(6 * s), Math.round(6 * s));
        g.setColor(PRIMARIA);
        g.fillRect(Math.round(12 * s), Math.round(24 * s), Math.round(40 * s), Math.round(3 * s));
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(4 * s, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(Math.round(22 * s), Math.round(10 * s), Math.round(22 * s), Math.round(19 * s));
        g.drawLine(Math.round(42 * s), Math.round(10 * s), Math.round(42 * s), Math.round(19 * s));
        g.setColor(PRIMARIA);
        int celula = Math.round(6 * s);
        for (int linha = 0; linha < 2; linha++) {
            for (int col = 0; col < 3; col++) {
                if (linha == 1 && col == 2) {
                    continue;
                }
                g.fillRoundRect(Math.round((18 + col * 10) * s), Math.round((32 + linha * 9) * s), celula, celula,
                        Math.round(2 * s), Math.round(2 * s));
            }
        }
        g.dispose();
        return img;
    }

    public static List<BufferedImage> icones() {
        return Arrays.asList(icone(16), icone(32), icone(48), icone(64), icone(128));
    }

    private static String escolherFamilia() {
        List<String> disponiveis;
        try {
            disponiveis = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        } catch (Throwable e) {
            return Font.SANS_SERIF;
        }
        for (String f : new String[]{"Segoe UI", "Inter", "Noto Sans", "Ubuntu", "Cantarell", "DejaVu Sans"}) {
            if (disponiveis.contains(f)) {
                return f;
            }
        }
        return Font.SANS_SERIF;
    }
}
