package ifpb.edu.br.main.view;

import javax.swing.JLabel;
import java.awt.Font;

public class RotuloErro extends JLabel {
    private final int largura;

    public RotuloErro(int largura) {
        this.largura = largura;
        setFont(Tema.fonte(Font.PLAIN, 12.5f));
        setForeground(Tema.PERIGO);
        setVisible(false);
    }

    public void mostrar(String mensagem) {
        setText("<html><div style='width:" + largura + "px'>" + Formatos.html(mensagem) + "</div></html>");
        setVisible(true);
    }

    public void esconder() {
        setVisible(false);
    }
}
