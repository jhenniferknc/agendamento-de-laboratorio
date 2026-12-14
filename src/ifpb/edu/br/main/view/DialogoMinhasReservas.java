package ifpb.edu.br.main.view;

import ifpb.edu.br.main.controller.Controlador;
import ifpb.edu.br.main.dao.ErroPersistencia;
import ifpb.edu.br.main.service.RegraNegocioException;
import ifpb.edu.br.main.service.ReservaDetalhada;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class DialogoMinhasReservas extends DialogoBase {
    private final Controlador controlador;
    private final Consumer<ReservaDetalhada> aoVerNaAgenda;
    private final JCheckBox mostrarPassadas = new JCheckBox("Mostrar também as que já aconteceram");
    private final JLabel resumo = Tema.textoSuave("");
    private final ModeloTabela<ReservaDetalhada> modelo = new ModeloTabela<>(
            new String[]{"Data", "Dia", "Horário", "Laboratório", "Disciplina", "Turma"},
            r -> new Object[]{
                    Formatos.DATA.format(r.reserva().getData()) + (r.passada() ? "  (passou)" : ""),
                    Formatos.diaCurto(r.reserva().getData()),
                    r.descricaoHorario(),
                    r.nomeLaboratorio(),
                    r.nomeDisciplina(),
                    r.nomeTurma()});
    private final JTable tabela = modelo.criarTabela(true);

    private DialogoMinhasReservas(Component pai, Controlador controlador, Consumer<ReservaDetalhada> aoVerNaAgenda) {
        super(pai, "Minhas reservas");
        this.controlador = controlador;
        this.aoVerNaAgenda = aoVerNaAgenda;

        int[] larguras = {130, 50, 110, 140, 200, 200};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() >= 0) {
                    verNaAgenda();
                }
            }
        });

        JPanel conteudo = new JPanel(new BorderLayout(0, 10));
        conteudo.setOpaque(false);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(resumo, BorderLayout.WEST);
        mostrarPassadas.setOpaque(false);
        mostrarPassadas.addActionListener(e -> carregar());
        topo.add(mostrarPassadas, BorderLayout.EAST);
        conteudo.add(topo, BorderLayout.NORTH);
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setPreferredSize(new Dimension(860, 380));
        conteudo.add(rolagem, BorderLayout.CENTER);
        conteudo.add(Tema.textoSuave("Dica: selecione várias linhas com Ctrl ou Shift para cancelar de uma vez. "
                + "Clique duas vezes para abrir na agenda."), BorderLayout.SOUTH);

        Botao cancelar = Botao.perigo("Cancelar selecionadas");
        Botao ver = Botao.secundario("Ver na agenda");
        Botao fechar = Botao.secundario("Fechar");
        cancelar.addActionListener(e -> cancelarSelecionadas());
        ver.addActionListener(e -> verNaAgenda());
        fechar.addActionListener(e -> dispose());
        botoesEsquerda.add(cancelar);
        botoesDireita.add(ver);
        botoesDireita.add(fechar);

        carregar();
        montar(conteudo);
    }

    public static void abrir(Component pai, Controlador controlador, Consumer<ReservaDetalhada> aoVerNaAgenda) {
        new DialogoMinhasReservas(pai, controlador, aoVerNaAgenda).setVisible(true);
    }

    private void carregar() {
        List<ReservaDetalhada> lista = controlador.agenda()
                .reservasDoProfessor(controlador.getUsuario(), mostrarPassadas.isSelected());
        modelo.setItens(lista);
        long futuras = lista.stream().filter(r -> !r.passada()).count();
        resumo.setText(futuras == 0 ? "Você não tem reservas futuras."
                : futuras == 1 ? "1 reserva futura." : futuras + " reservas futuras.");
    }

    private void verNaAgenda() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Mensagens.aviso(this, "Ver na agenda", "Selecione uma reserva na lista.");
            return;
        }
        aoVerNaAgenda.accept(modelo.item(linha));
        dispose();
    }

    private void cancelarSelecionadas() {
        int[] linhas = tabela.getSelectedRows();
        if (linhas.length == 0) {
            Mensagens.aviso(this, "Cancelar reservas", "Selecione uma ou mais reservas na lista.");
            return;
        }
        List<ReservaDetalhada> escolhidas = new ArrayList<>();
        for (int linha : linhas) {
            ReservaDetalhada r = modelo.item(linha);
            if (!r.passada()) {
                escolhidas.add(r);
            }
        }
        if (escolhidas.isEmpty()) {
            Mensagens.aviso(this, "Cancelar reservas", "As reservas selecionadas já aconteceram.");
            return;
        }
        if (!Mensagens.confirmar(this, "Cancelar reservas",
                "Cancelar " + (escolhidas.size() == 1 ? "1 reserva" : escolhidas.size() + " reservas") + "?",
                "Sim, cancelar")) {
            return;
        }
        List<String> erros = new ArrayList<>();
        for (ReservaDetalhada r : escolhidas) {
            try {
                controlador.agenda().cancelar(controlador.getUsuario(), r.reserva().getId(), false);
            } catch (RegraNegocioException | ErroPersistencia e) {
                erros.add(Formatos.DATA.format(r.reserva().getData()) + " " + r.descricaoHorario() + ": " + e.getMessage());
            }
        }
        carregar();
        if (!erros.isEmpty()) {
            Mensagens.aviso(this, "Algumas reservas não foram canceladas", String.join("\n", erros));
        }
    }
}
