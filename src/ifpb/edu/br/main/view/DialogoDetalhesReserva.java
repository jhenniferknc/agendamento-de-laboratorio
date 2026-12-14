package ifpb.edu.br.main.view;

import ifpb.edu.br.main.controller.Controlador;
import ifpb.edu.br.main.dao.ErroPersistencia;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.service.RegraNegocioException;
import ifpb.edu.br.main.service.ReservaDetalhada;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class DialogoDetalhesReserva extends DialogoBase {
    private final Controlador controlador;
    private final ReservaDetalhada reserva;
    private boolean cancelou;

    private DialogoDetalhesReserva(Component pai, Controlador controlador, ReservaDetalhada reserva) {
        super(pai, "Detalhes da reserva");
        this.controlador = controlador;
        this.reserva = reserva;
        Professor usuario = controlador.getUsuario();
        boolean dono = reserva.pertenceA(usuario);

        JPanel conteudo = new JPanel(new BorderLayout(0, 14));
        conteudo.setOpaque(false);

        JPanel topo = new JPanel(new BorderLayout(0, 4));
        topo.setOpaque(false);
        topo.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 5, 0, 0, Tema.corDoNivel(reserva.nivel())),
                Tema.margem(2, 12, 2, 0)));
        topo.add(Tema.titulo(reserva.nomeDisciplina(), 18), BorderLayout.NORTH);
        JLabel turma = Tema.textoSuave(reserva.nomeTurma() + " · " + reserva.nivel().getDescricao());
        turma.setFont(Tema.fonte(Font.PLAIN, 13.5f));
        topo.add(turma, BorderLayout.SOUTH);
        conteudo.add(topo, BorderLayout.NORTH);

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setOpaque(false);
        int linha = 0;
        linha = campo(campos, linha, "Laboratório", reserva.nomeLaboratorio());
        linha = campo(campos, linha, "Data", Formatos.dataCompleta(reserva.reserva().getData()));
        linha = campo(campos, linha, "Horário", reserva.descricaoHorario()
                + (reserva.horario() != null ? " (" + reserva.horario().turno().getDescricao().toLowerCase() + ")" : ""));
        linha = campo(campos, linha, "Professor(a)", reserva.nomeProfessor() + (dono ? " (você)" : ""));
        if (!reserva.reserva().getObservacao().isEmpty()) {
            linha = campo(campos, linha, "Observação", reserva.reserva().getObservacao());
        }
        long futurasDaSerie = controlador.agenda().reservasFuturasDaSerie(reserva.reserva().getSerieId());
        if (reserva.reserva().isDeSerie()) {
            linha = campo(campos, linha, "Agendamento", "Faz parte de um agendamento com " + futurasDaSerie
                    + " reserva(s) ainda por acontecer (repetição semanal e/ou vários horários)");
        }
        campo(campos, linha, "Reservado em", Formatos.DATA_HORA.format(reserva.reserva().getCriadaEm()));
        conteudo.add(campos, BorderLayout.CENTER);

        boolean podeCancelar = (dono && !reserva.passada()) || usuario.isAdmin();
        if (podeCancelar) {
            Botao cancelarUma = Botao.perigo(reserva.reserva().isDeSerie() ? "Cancelar só este horário" : "Cancelar reserva");
            cancelarUma.addActionListener(e -> cancelar(false));
            botoesEsquerda.add(cancelarUma);
            if (reserva.reserva().isDeSerie() && futurasDaSerie > 1) {
                Botao cancelarSerie = Botao.secundario("Cancelar todo o agendamento (" + futurasDaSerie + ")");
                cancelarSerie.setForeground(Tema.PERIGO);
                cancelarSerie.addActionListener(e -> cancelar(true));
                botoesEsquerda.add(cancelarSerie);
            }
        }
        if (!dono && usuario.isAdmin()) {
            conteudo.add(Tema.textoSuave("Como coordenação, você pode cancelar reservas de outros professores."),
                    BorderLayout.SOUTH);
        }
        Botao fechar = Botao.secundario("Fechar");
        fechar.addActionListener(e -> dispose());
        botoesDireita.add(fechar);
        getRootPane().setDefaultButton(fechar);

        montar(conteudo);
        setMinimumSize(new Dimension(500, getHeight()));
        setResizable(false);
    }

    public static boolean abrir(Component pai, Controlador controlador, ReservaDetalhada reserva) {
        DialogoDetalhesReserva d = new DialogoDetalhesReserva(pai, controlador, reserva);
        d.setVisible(true);
        return d.cancelou;
    }

    private static int campo(JPanel painel, int linha, String rotulo, String valor) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(5, 0, 5, 16);
        JLabel r = Tema.textoSuave(rotulo);
        painel.add(r, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 0);
        JLabel v = new JLabel("<html><div style='width:300px'>" + Formatos.html(valor) + "</div></html>");
        v.setFont(Tema.fonte(Font.PLAIN, 13));
        v.setForeground(Tema.TEXTO);
        painel.add(v, c);
        return linha + 1;
    }

    private void cancelar(boolean agendamentoInteiro) {
        String pergunta = agendamentoInteiro
                ? "Cancelar todas as reservas futuras deste agendamento?"
                : "Cancelar a reserva de " + reserva.nomeLaboratorio() + " em "
                  + Formatos.dataCompleta(reserva.reserva().getData()) + ", " + reserva.descricaoHorario() + "?";
        if (!reserva.pertenceA(controlador.getUsuario())) {
            pergunta += "\n\nEsta reserva é de " + reserva.nomeProfessor() + ". Avise o(a) professor(a).";
        }
        if (!Mensagens.confirmar(this, "Cancelar reserva", pergunta, "Sim, cancelar")) {
            return;
        }
        try {
            controlador.agenda().cancelar(controlador.getUsuario(), reserva.reserva().getId(), agendamentoInteiro);
            cancelou = true;
            dispose();
        } catch (RegraNegocioException | ErroPersistencia e) {
            Mensagens.erro(this, "Não foi possível cancelar", e.getMessage());
        }
    }
}
