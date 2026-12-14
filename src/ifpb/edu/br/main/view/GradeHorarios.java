package ifpb.edu.br.main.view;

import ifpb.edu.br.main.model.HorarioAula;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.model.Turno;
import ifpb.edu.br.main.service.ReservaDetalhada;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradeHorarios extends JPanel implements Scrollable {

    public record Coluna(String titulo, String subtitulo, String laboratorioId, LocalDate data, boolean hoje) {
    }

    public interface AoClicar {
        void clicou(Coluna coluna, HorarioAula horario, ReservaDetalhada reserva);
    }

    private static final int LARGURA_HORARIOS = 104;

    private AoClicar aoClicar;

    public GradeHorarios() {
        super(new GridBagLayout());
        setBackground(Tema.FUNDO);
        setBorder(Tema.margem(4, 16, 16, 16));
    }

    public void setAoClicar(AoClicar aoClicar) {
        this.aoClicar = aoClicar;
    }

    public void mostrar(List<Coluna> colunas, List<HorarioAula> horarios, List<ReservaDetalhada> reservas,
                        Professor usuario, LocalDateTime agora) {
        removeAll();
        Map<String, ReservaDetalhada> porCelula = new HashMap<>();
        for (ReservaDetalhada r : reservas) {
            porCelula.put(chave(r.reserva().getLaboratorioId(), r.reserva().getData(), r.reserva().getHorarioId()), r);
        }

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;

        if (horarios.isEmpty()) {
            JLabel vazio = Tema.textoSuave("Marque ao menos um turno para ver os horários.");
            vazio.setHorizontalAlignment(SwingConstants.CENTER);
            c.weightx = 1;
            c.weighty = 1;
            add(vazio, c);
            revalidate();
            repaint();
            return;
        }

        c.gridy = 0;
        c.gridx = 0;
        c.insets = new Insets(0, 0, 4, 6);
        JComponent canto = new JPanel();
        canto.setOpaque(false);
        canto.setPreferredSize(new Dimension(LARGURA_HORARIOS, 10));
        add(canto, c);
        for (int i = 0; i < colunas.size(); i++) {
            c.gridx = i + 1;
            c.weightx = 1;
            c.insets = new Insets(0, 3, 4, 3);
            add(cabecalho(colunas.get(i)), c);
        }
        c.weightx = 0;

        boolean algumaColunaHoje = colunas.stream().anyMatch(col -> col.data().equals(agora.toLocalDate()));
        LocalTime horaAgora = agora.toLocalTime();
        int linha = 1;
        Turno turnoAtual = null;
        for (HorarioAula h : horarios) {
            if (h.turno() != turnoAtual) {
                turnoAtual = h.turno();
                c.gridy = linha++;
                c.gridx = 0;
                c.gridwidth = colunas.size() + 1;
                c.insets = new Insets(linha == 2 ? 6 : 16, 2, 4, 0);
                add(rotuloTurno(turnoAtual), c);
                c.gridwidth = 1;
            }
            c.gridy = linha++;
            c.gridx = 0;
            c.insets = new Insets(3, 0, 3, 6);
            boolean emAndamento = algumaColunaHoje && !horaAgora.isBefore(h.inicio()) && horaAgora.isBefore(h.fim());
            add(rotuloHorario(h, emAndamento), c);

            for (int i = 0; i < colunas.size(); i++) {
                Coluna col = colunas.get(i);
                c.gridx = i + 1;
                c.insets = new Insets(3, 3, 3, 3);
                ReservaDetalhada r = porCelula.get(chave(col.laboratorioId(), col.data(), h.id()));
                boolean passou = LocalDateTime.of(col.data(), h.fim()).isBefore(agora);
                add(celula(col, h, r, usuario, passou), c);
            }
        }
        c.gridy = linha;
        c.gridx = 0;
        c.weighty = 1;
        JPanel sobra = new JPanel();
        sobra.setOpaque(false);
        add(sobra, c);

        revalidate();
        repaint();
    }

    private JComponent celula(Coluna col, HorarioAula h, ReservaDetalhada r, Professor usuario, boolean passou) {
        if (r == null) {
            CelulaHorario.Estado estado = passou ? CelulaHorario.Estado.LIVRE_PASSADO : CelulaHorario.Estado.LIVRE;
            CelulaHorario cel = new CelulaHorario(estado, new String[0], null, passou,
                    passou || aoClicar == null ? null : () -> aoClicar.clicou(col, h, null));
            if (!passou) {
                cel.setToolTipText("Livre — clique para reservar");
            }
            return cel;
        }
        boolean minha = r.pertenceA(usuario);
        String[] linhas = {
                r.nomeDisciplina(),
                r.nomeTurma(),
                minha ? "Você" : r.nomeCurtoProfessor()
        };
        CelulaHorario cel = new CelulaHorario(minha ? CelulaHorario.Estado.MINHA : CelulaHorario.Estado.OCUPADA,
                linhas, Tema.corDoNivel(r.nivel()), passou,
                aoClicar == null ? null : () -> aoClicar.clicou(col, h, r));
        cel.setToolTipText("<html><b>" + Formatos.html(r.nomeDisciplina()) + "</b><br>"
                + Formatos.html(r.nomeTurma()) + " · " + r.nivel().getDescricao() + "<br>"
                + "Prof.: " + Formatos.html(r.nomeProfessor()) + "<br>"
                + Formatos.html(r.nomeLaboratorio()) + " · " + r.descricaoHorario()
                + (r.reserva().getObservacao().isEmpty() ? "" : "<br><i>" + Formatos.html(r.reserva().getObservacao()) + "</i>")
                + "</html>");
        return cel;
    }

    private static JComponent cabecalho(Coluna col) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel titulo = new JLabel(col.titulo(), SwingConstants.CENTER);
        titulo.setFont(Tema.fonte(Font.BOLD, 13));
        titulo.setForeground(col.hoje() ? Tema.PRIMARIA : Tema.TEXTO);
        JLabel sub = new JLabel(col.hoje() ? "HOJE · " + col.subtitulo() : col.subtitulo(), SwingConstants.CENTER);
        sub.setFont(Tema.fonte(col.hoje() ? Font.BOLD : Font.PLAIN, 11.5f));
        sub.setForeground(col.hoje() ? Tema.PRIMARIA : Tema.TEXTO_SUAVE);
        p.add(titulo, BorderLayout.CENTER);
        p.add(sub, BorderLayout.SOUTH);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, col.hoje() ? 3 : 1, 0, col.hoje() ? Tema.PRIMARIA : Tema.BORDA),
                Tema.margem(6, 2, 6, 2)));
        return p;
    }

    private static JComponent rotuloTurno(Turno turno) {
        JLabel l = new JLabel(turno.getDescricao().toUpperCase());
        l.setFont(Tema.fonte(Font.BOLD, 11));
        l.setForeground(Tema.TEXTO_SUAVE);
        return l;
    }

    private static JComponent rotuloHorario(HorarioAula h, boolean emAndamento) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(LARGURA_HORARIOS, 58));
        JLabel inicio = new JLabel(Formatos.HORA.format(h.inicio()));
        inicio.setFont(Tema.fonte(Font.BOLD, 13));
        inicio.setForeground(emAndamento ? Tema.PRIMARIA : Tema.TEXTO);
        JLabel fim = new JLabel((emAndamento ? "agora · até " : "até ") + Formatos.HORA.format(h.fim()));
        fim.setFont(Tema.fonte(emAndamento ? Font.BOLD : Font.PLAIN, 11.5f));
        fim.setForeground(emAndamento ? Tema.PRIMARIA : Tema.TEXTO_SUAVE);
        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        textos.add(inicio, BorderLayout.NORTH);
        textos.add(fim, BorderLayout.SOUTH);
        p.add(textos, BorderLayout.WEST);
        p.setBorder(Tema.margem(10, 4, 10, 0));
        return p;
    }

    private static String chave(String laboratorioId, LocalDate data, String horarioId) {
        return laboratorioId + "|" + data + "|" + horarioId;
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visivel, int orientacao, int direcao) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visivel, int orientacao, int direcao) {
        return visivel.height - 48;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > getPreferredSize().height;
    }
}
