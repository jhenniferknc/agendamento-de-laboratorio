package ifpb.edu.br.main.view;

import ifpb.edu.br.main.controller.Controlador;
import ifpb.edu.br.main.dao.ErroPersistencia;
import ifpb.edu.br.main.model.Disciplina;
import ifpb.edu.br.main.service.RegraNegocioException;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;

public class DialogoDisciplinas extends DialogoBase {
    private final Controlador controlador;
    private final DefaultListModel<Disciplina> modelo = new DefaultListModel<>();
    private final JList<Disciplina> lista = new JList<>(modelo);
    private final JTextField campoNova = new JTextField(24);
    private final RotuloErro erro = new RotuloErro(380);

    private DialogoDisciplinas(Component pai, Controlador controlador) {
        super(pai, "Minhas disciplinas");
        this.controlador = controlador;

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFixedCellHeight(28);
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setPreferredSize(new Dimension(320, 220));

        Botao adicionar = Botao.primario("Adicionar");
        Botao renomear = Botao.secundario("Renomear");
        Botao remover = Botao.secundario("Remover");
        adicionar.addActionListener(e -> adicionar());
        campoNova.addActionListener(e -> adicionar());
        renomear.addActionListener(e -> renomear());
        remover.addActionListener(e -> remover());

        JPanel acoes = new JPanel(new GridLayout(0, 1, 0, 8));
        acoes.setOpaque(false);
        acoes.add(renomear);
        acoes.add(remover);
        JPanel coluna = new JPanel(new BorderLayout());
        coluna.setOpaque(false);
        coluna.add(acoes, BorderLayout.NORTH);

        JPanel meio = new JPanel(new BorderLayout(10, 0));
        meio.setOpaque(false);
        meio.add(rolagem, BorderLayout.CENTER);
        meio.add(coluna, BorderLayout.EAST);

        Formulario form = new Formulario()
                .adicionar(Tema.textoSuave("<html><div style='width:420px'>Suas disciplinas aparecem na hora de reservar. "
                        + "Remover uma disciplina não cancela as reservas já feitas.</div></html>"), 0)
                .campo("Nova disciplina", Tema.linha(campoNova, adicionar))
                .adicionar(erro, 8)
                .adicionar(meio, 14);

        Botao fechar = Botao.secundario("Fechar");
        fechar.addActionListener(e -> dispose());
        botoesDireita.add(fechar);

        carregar(null);
        montar(form);
    }

    public static void abrir(Component pai, Controlador controlador) {
        new DialogoDisciplinas(pai, controlador).setVisible(true);
    }

    private void carregar(String selecionarId) {
        modelo.clear();
        for (Disciplina d : controlador.cadastros().disciplinasDe(controlador.getUsuario())) {
            modelo.addElement(d);
            if (d.getId().equals(selecionarId)) {
                lista.setSelectedValue(d, true);
            }
        }
    }

    private void adicionar() {
        try {
            Disciplina nova = controlador.cadastros().adicionarDisciplina(controlador.getUsuario(), campoNova.getText());
            campoNova.setText("");
            erro.esconder();
            carregar(nova.getId());
        } catch (RegraNegocioException | ErroPersistencia e) {
            erro.mostrar(e.getMessage());
        }
        pack();
    }

    private void renomear() {
        Disciplina sel = lista.getSelectedValue();
        if (sel == null) {
            erro.mostrar("Selecione uma disciplina na lista.");
            pack();
            return;
        }
        Object novo = JOptionPane.showInputDialog(this, "Novo nome:", "Renomear disciplina",
                JOptionPane.PLAIN_MESSAGE, null, null, sel.getNome());
        if (novo == null) {
            return;
        }
        try {
            controlador.cadastros().renomearDisciplina(controlador.getUsuario(), sel.getId(), novo.toString());
            erro.esconder();
            carregar(sel.getId());
        } catch (RegraNegocioException | ErroPersistencia e) {
            erro.mostrar(e.getMessage());
        }
        pack();
    }

    private void remover() {
        Disciplina sel = lista.getSelectedValue();
        if (sel == null) {
            erro.mostrar("Selecione uma disciplina na lista.");
            pack();
            return;
        }
        if (!Mensagens.confirmar(this, "Remover disciplina",
                "Remover \"" + sel.getNome() + "\" da sua lista?\nAs reservas já feitas continuam valendo.", "Remover")) {
            return;
        }
        try {
            controlador.cadastros().removerDisciplina(controlador.getUsuario(), sel.getId());
            erro.esconder();
            carregar(null);
        } catch (RegraNegocioException | ErroPersistencia e) {
            erro.mostrar(e.getMessage());
        }
        pack();
    }
}
