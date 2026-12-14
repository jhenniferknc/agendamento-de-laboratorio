package ifpb.edu.br.main.view;

import ifpb.edu.br.main.model.Laboratorio;
import ifpb.edu.br.main.model.NivelEnsino;
import ifpb.edu.br.main.model.Turma;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import java.awt.Component;

public final class Formularios {
    private Formularios() {
    }

    public record DadosTurma(String nome, NivelEnsino nivel) {
    }

    public record DadosLaboratorio(String nome, String descricao, int capacidade) {
    }

    public static DadosTurma pedirTurma(Component pai, String titulo, Turma atual) {
        JTextField nome = new JTextField(atual != null ? atual.getNome() : "", 26);
        JComboBox<NivelEnsino> nivel = new JComboBox<>(NivelEnsino.values());
        nivel.setSelectedItem(atual != null ? atual.getNivel() : NivelEnsino.ENSINO_MEDIO);
        Formulario f = new Formulario()
                .campo("Nome da turma (ex.: 2º Ano Informática A, P3 Sistemas para Internet)", nome)
                .campo("Nível de ensino", nivel);
        if (!confirmar(pai, titulo, f, nome)) {
            return null;
        }
        return new DadosTurma(nome.getText(), (NivelEnsino) nivel.getSelectedItem());
    }

    public static DadosLaboratorio pedirLaboratorio(Component pai, String titulo, Laboratorio atual) {
        JTextField nome = new JTextField(atual != null ? atual.getNome() : "", 26);
        JTextField descricao = new JTextField(atual != null ? atual.getDescricao() : "", 26);
        JSpinner capacidade = new JSpinner(new SpinnerNumberModel(atual != null ? atual.getCapacidade() : 0, 0, 500, 1));
        Formulario f = new Formulario()
                .campo("Nome", nome)
                .campo("Descrição (bloco, equipamentos, softwares...)", descricao)
                .campo("Capacidade (lugares; 0 = não informar)", capacidade);
        if (!confirmar(pai, titulo, f, nome)) {
            return null;
        }
        return new DadosLaboratorio(nome.getText(), descricao.getText(), (Integer) capacidade.getValue());
    }

    public static String pedirSenha(Component pai, String titulo, String rotulo) {
        JPasswordField senha = new JPasswordField(22);
        Formulario f = new Formulario().campo(rotulo, senha);
        if (!confirmar(pai, titulo, f, senha)) {
            return null;
        }
        return new String(senha.getPassword());
    }

    private static boolean confirmar(Component pai, String titulo, Formulario conteudo, JComponent focoInicial) {
        focoInicial.addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent e) {
                SwingUtilities.invokeLater(focoInicial::requestFocusInWindow);
                focoInicial.removeAncestorListener(this);
            }

            @Override
            public void ancestorRemoved(AncestorEvent e) {
            }

            @Override
            public void ancestorMoved(AncestorEvent e) {
            }
        });
        int r = JOptionPane.showConfirmDialog(pai, conteudo, titulo, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return r == JOptionPane.OK_OPTION;
    }
}
