package ifpb.edu.br.main.view;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.Component;
import java.awt.Dimension;

public final class Mensagens {
    private Mensagens() {
    }

    public static void erro(Component pai, String titulo, String mensagem) {
        JOptionPane.showMessageDialog(pai, corpo(mensagem), titulo, JOptionPane.ERROR_MESSAGE);
    }

    public static void aviso(Component pai, String titulo, String mensagem) {
        JOptionPane.showMessageDialog(pai, corpo(mensagem), titulo, JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component pai, String titulo, String mensagem) {
        JOptionPane.showMessageDialog(pai, corpo(mensagem), titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String titulo, String mensagem, String textoConfirmar) {
        Object[] opcoes = {textoConfirmar, "Voltar"};
        int escolha = JOptionPane.showOptionDialog(pai, corpo(mensagem), titulo, JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[1]);
        return escolha == 0;
    }

    private static Object corpo(String mensagem) {
        if (mensagem.length() > 500 || mensagem.chars().filter(c -> c == '\n').count() > 8) {
            JTextArea area = new JTextArea(mensagem);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setFont(Tema.fonte(java.awt.Font.PLAIN, 13));
            JScrollPane rolagem = new JScrollPane(area);
            rolagem.setPreferredSize(new Dimension(480, 260));
            return rolagem;
        }
        return new JLabel("<html><div style='width:360px'>" + Formatos.html(mensagem) + "</div></html>");
    }
}
