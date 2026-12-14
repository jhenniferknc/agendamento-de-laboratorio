package ifpb.edu.br.main.view;

import ifpb.edu.br.main.controller.Controlador;
import ifpb.edu.br.main.dao.ErroPersistencia;
import ifpb.edu.br.main.model.HorarioAula;
import ifpb.edu.br.main.model.Laboratorio;
import ifpb.edu.br.main.model.NivelEnsino;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.model.Turno;
import ifpb.edu.br.main.service.RegraNegocioException;
import ifpb.edu.br.main.service.ReservaDetalhada;
import ifpb.edu.br.main.service.ResultadoReserva;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class TelaPrincipal extends JPanel {
    private enum Modo { SEMANA, DIA }

    private static final int INTERVALO_SINCRONIZACAO_MS = 15_000;
    private static final DateTimeFormatter HORA_SEGUNDOS = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final GerenciadorDeTelas janela;
    private final Controlador controlador;

    private Modo modo = Modo.SEMANA;
    private String laboratorioId;
    private LocalDate referencia;
    private final Map<Turno, JCheckBox> turnos = new EnumMap<>(Turno.class);

    private final GradeHorarios grade = new GradeHorarios();
    private final JLabel saudacao = new JLabel();
    private final Botao botaoAdmin = new Botao("Administração", Botao.Estilo.CABECALHO);
    private final Botao botaoUsuario = new Botao("", Botao.Estilo.CABECALHO);
    private final Chip chipSemana = new Chip("Semana de um laboratório");
    private final Chip chipDia = new Chip("Dia: todos os laboratórios");
    private final JPanel painelLabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JLabel rotuloLabs = Tema.rotulo("Laboratório:");
    private final JLabel tituloPeriodo = Tema.titulo("", 18);
    private final JLabel subtituloPeriodo = Tema.textoSuave("");
    private final JSpinner irParaData = new JSpinner(new SpinnerDateModel());
    private final JLabel status = Tema.textoSuave("");
    private final Timer sincronizacao;
    private Timer limparAviso;
    private String assinaturaLabs = "";
    private boolean ajustandoData;

    public TelaPrincipal(GerenciadorDeTelas janela, Controlador controlador) {
        super(new BorderLayout());
        this.janela = janela;
        this.controlador = controlador;
        this.referencia = Formatos.proximoDiaUtil(controlador.agenda().hoje());
        setBackground(Tema.FUNDO);

        add(criarCabecalho(), BorderLayout.NORTH);

        JPanel corpo = new JPanel(new BorderLayout());
        corpo.setOpaque(false);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(criarBarraDeModos(), BorderLayout.NORTH);
        topo.add(criarBarraDeNavegacao(), BorderLayout.SOUTH);
        corpo.add(topo, BorderLayout.NORTH);

        JScrollPane rolagem = new JScrollPane(grade);
        rolagem.setBorder(BorderFactory.createEmptyBorder());
        rolagem.getViewport().setBackground(Tema.FUNDO);
        rolagem.getVerticalScrollBar().setUnitIncrement(24);
        corpo.add(rolagem, BorderLayout.CENTER);
        corpo.add(criarRodape(), BorderLayout.SOUTH);
        add(corpo, BorderLayout.CENTER);

        grade.setAoClicar(this::aoClicarNaCelula);

        sincronizacao = new Timer(INTERVALO_SINCRONIZACAO_MS, e -> sincronizar());
        sincronizacao.start();
        atualizar();
    }

    public void encerrar() {
        sincronizacao.stop();
        if (limparAviso != null) {
            limparAviso.stop();
        }
    }

    private JComponent criarCabecalho() {
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(Tema.PRIMARIA);
        cabecalho.setBorder(Tema.margem(10, 18, 10, 14));

        JPanel marca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        marca.setOpaque(false);
        marca.add(new JLabel(new ImageIcon(Tema.icone(34))));
        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        JLabel nome = new JLabel("Agendamento de Laboratórios");
        nome.setFont(Tema.fonte(Font.BOLD, 16));
        nome.setForeground(Color.WHITE);
        saudacao.setFont(Tema.fonte(Font.PLAIN, 12));
        saudacao.setForeground(new Color(255, 255, 255, 210));
        textos.add(nome, BorderLayout.NORTH);
        textos.add(saudacao, BorderLayout.SOUTH);
        marca.add(textos);
        cabecalho.add(marca, BorderLayout.WEST);

        JPanel menus = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 4));
        menus.setOpaque(false);
        Botao minhasReservas = new Botao("Minhas reservas", Botao.Estilo.CABECALHO);
        Botao minhasDisciplinas = new Botao("Minhas disciplinas", Botao.Estilo.CABECALHO);
        minhasReservas.addActionListener(e -> abrirMinhasReservas());
        minhasDisciplinas.addActionListener(e -> {
            DialogoDisciplinas.abrir(this, controlador);
            atualizar();
        });
        botaoAdmin.addActionListener(e -> {
            DialogoAdministracao.abrir(this, controlador);
            atualizar();
        });
        JPopupMenu menuUsuario = new JPopupMenu();
        JMenuItem alterarSenha = new JMenuItem("Alterar minha senha");
        JMenuItem sair = new JMenuItem("Sair");
        alterarSenha.addActionListener(e -> DialogoAlterarSenha.abrir(this, controlador));
        sair.addActionListener(e -> janela.mostrarLogin());
        menuUsuario.add(alterarSenha);
        menuUsuario.addSeparator();
        menuUsuario.add(sair);
        botaoUsuario.setIcon(Icones.seta(Icones.Direcao.BAIXO, 14));
        botaoUsuario.setHorizontalTextPosition(javax.swing.SwingConstants.LEADING);
        botaoUsuario.setIconTextGap(6);
        botaoUsuario.addActionListener(e -> menuUsuario.show(botaoUsuario, 0, botaoUsuario.getHeight()));

        menus.add(minhasReservas);
        menus.add(minhasDisciplinas);
        menus.add(botaoAdmin);
        menus.add(separadorClaro());
        menus.add(botaoUsuario);
        cabecalho.add(menus, BorderLayout.EAST);
        return cabecalho;
    }

    private JComponent criarBarraDeModos() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Tema.SUPERFICIE);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA), Tema.margem(10, 16, 10, 16)));

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        esquerda.setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(chipSemana);
        grupo.add(chipDia);
        chipSemana.setSelected(true);
        chipSemana.addActionListener(e -> mudarModo(Modo.SEMANA));
        chipDia.addActionListener(e -> mudarModo(Modo.DIA));
        esquerda.add(chipSemana);
        esquerda.add(chipDia);
        esquerda.add(Box.createHorizontalStrut(14));
        esquerda.add(rotuloLabs);
        painelLabs.setOpaque(false);
        esquerda.add(painelLabs);
        barra.add(esquerda, BorderLayout.CENTER);
        return barra;
    }

    private JComponent criarBarraDeNavegacao() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.setBorder(Tema.margem(14, 20, 8, 16));

        JPanel titulos = new JPanel(new BorderLayout());
        titulos.setOpaque(false);
        titulos.add(tituloPeriodo, BorderLayout.NORTH);
        titulos.add(subtituloPeriodo, BorderLayout.SOUTH);
        barra.add(titulos, BorderLayout.WEST);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        controles.setOpaque(false);
        controles.add(Tema.rotulo("Turnos:"));
        for (Turno t : Turno.values()) {
            JCheckBox caixa = new JCheckBox(t.getDescricao(), true);
            caixa.setOpaque(false);
            caixa.setFocusPainted(false);
            caixa.addActionListener(e -> atualizar());
            turnos.put(t, caixa);
            controles.add(caixa);
        }
        controles.add(Box.createHorizontalStrut(10));

        Botao anterior = Botao.secundario("");
        Botao hoje = Botao.secundario("Hoje");
        Botao proximo = Botao.secundario("");
        anterior.setIcon(Icones.seta(Icones.Direcao.ESQUERDA, 16));
        proximo.setIcon(Icones.seta(Icones.Direcao.DIREITA, 16));
        anterior.setBorder(Tema.margem(8, 10, 8, 10));
        proximo.setBorder(Tema.margem(8, 10, 8, 10));
        anterior.setToolTipText("Semana/dia anterior");
        proximo.setToolTipText("Próxima semana/dia");
        anterior.addActionListener(e -> navegar(-1));
        proximo.addActionListener(e -> navegar(1));
        hoje.addActionListener(e -> irPara(controlador.agenda().hoje()));
        controles.add(anterior);
        controles.add(hoje);
        controles.add(proximo);

        controles.add(Box.createHorizontalStrut(8));
        controles.add(Tema.rotulo("Ir para:"));
        irParaData.setEditor(new JSpinner.DateEditor(irParaData, "dd/MM/yyyy"));
        irParaData.setPreferredSize(new Dimension(118, irParaData.getPreferredSize().height));
        irParaData.addChangeListener(e -> {
            if (!ajustandoData) {
                irPara(Formatos.paraLocalDate((java.util.Date) irParaData.getValue()));
            }
        });
        controles.add(irParaData);
        barra.add(controles, BorderLayout.EAST);
        return barra;
    }

    private JComponent criarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(Tema.SUPERFICIE);
        rodape.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDA), Tema.margem(8, 18, 8, 18)));

        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        legenda.setOpaque(false);
        legenda.add(itemLegenda(Tema.SUPERFICIE, Tema.BORDA, "Livre"));
        legenda.add(itemLegenda(Tema.PRIMARIA, Tema.PRIMARIA, "Suas reservas"));
        legenda.add(itemLegenda(Tema.OCUPADO, Tema.OCUPADO_HOVER, "Outros professores"));
        legenda.add(new JSeparator(SwingConstants.VERTICAL) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(1, 16);
            }
        });
        for (NivelEnsino nivel : NivelEnsino.values()) {
            String texto = nivel == NivelEnsino.OUTRO ? "Outros cursos" : nivel.getDescricao();
            legenda.add(itemLegenda(Tema.corDoNivel(nivel), Tema.corDoNivel(nivel), texto));
        }
        rodape.add(legenda, BorderLayout.WEST);
        rodape.add(status, BorderLayout.EAST);
        return rodape;
    }

    private static JComponent itemLegenda(Color fundo, Color borda, String texto) {
        JLabel l = Tema.textoSuave(texto);
        l.setIcon(new javax.swing.Icon() {
            @Override
            public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fundo);
                g2.fillRoundRect(x, y, 14, 14, 5, 5);
                g2.setColor(borda);
                g2.drawRoundRect(x, y, 13, 13, 5, 5);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 14;
            }

            @Override
            public int getIconHeight() {
                return 14;
            }
        });
        l.setIconTextGap(6);
        return l;
    }

    private static JComponent separadorClaro() {
        JPanel sep = new JPanel();
        sep.setBackground(new Color(255, 255, 255, 90));
        sep.setPreferredSize(new Dimension(1, 22));
        return sep;
    }

    private void mudarModo(Modo novo) {
        modo = novo;
        atualizar();
    }

    private void navegar(int passo) {
        if (modo == Modo.SEMANA) {
            referencia = referencia.plusWeeks(passo);
        } else {
            LocalDate d = referencia.plusDays(passo);
            while (Formatos.fimDeSemana(d)) {
                d = d.plusDays(passo);
            }
            referencia = d;
        }
        atualizar();
    }

    private void irPara(LocalDate data) {
        referencia = Formatos.proximoDiaUtil(data);
        atualizar();
    }

    private void selecionarLaboratorio(String id) {
        laboratorioId = id;
        atualizar();
    }

    private void sincronizar() {
        try {
            if (controlador.atualizarSeMudou()) {
                atualizar();
            } else {
                mostrarStatusPadrao();
            }
        } catch (ErroPersistencia e) {
            status.setForeground(Tema.PERIGO);
            status.setText("Sem acesso aos dados: " + e.getMessage().lines().findFirst().orElse(""));
        }
    }

    public void atualizar() {
        Professor usuario;
        try {
            usuario = controlador.getUsuario();
            if (!usuario.isAtivo()) {
                throw new RegraNegocioException("Seu cadastro foi desativado. Procure a coordenação.");
            }
        } catch (RegraNegocioException e) {
            encerrar();
            Mensagens.aviso(janela, "Sessão encerrada", e.getMessage());
            janela.mostrarLogin();
            return;
        } catch (ErroPersistencia e) {
            Mensagens.erro(janela, "Erro ao acessar os dados", e.getMessage());
            return;
        }

        saudacao.setText("Olá, " + usuario.getNomeCurto() + (usuario.isAdmin() ? " · coordenação" : ""));
        botaoUsuario.setText(usuario.getNomeCurto());
        botaoAdmin.setVisible(usuario.isAdmin());

        List<Laboratorio> labs = controlador.cadastros().laboratorios(false);
        if (labs.stream().noneMatch(l -> l.getId().equals(laboratorioId))) {
            laboratorioId = labs.isEmpty() ? null : labs.get(0).getId();
        }
        reconstruirChipsDeLaboratorio(labs);
        rotuloLabs.setVisible(modo == Modo.SEMANA);
        painelLabs.setVisible(modo == Modo.SEMANA);

        List<HorarioAula> horarios = controlador.agenda().horarios().stream()
                .filter(h -> turnos.get(h.turno()).isSelected())
                .toList();
        LocalDate hoje = controlador.agenda().hoje();
        LocalDateTime agora = controlador.agenda().agora();
        List<GradeHorarios.Coluna> colunas = new ArrayList<>();
        List<ReservaDetalhada> reservas;

        if (modo == Modo.SEMANA) {
            LocalDate segunda = Formatos.segundaDaSemana(referencia);
            LocalDate sexta = segunda.plusDays(4);
            for (int i = 0; i < 5; i++) {
                LocalDate dia = segunda.plusDays(i);
                colunas.add(new GradeHorarios.Coluna(Formatos.diaDaSemana(dia), Formatos.DATA_CURTA.format(dia),
                        laboratorioId, dia, dia.equals(hoje)));
            }
            reservas = laboratorioId == null ? List.of()
                    : controlador.agenda().reservasDoLaboratorio(laboratorioId, segunda, sexta);
            String nomeLab = labs.stream().filter(l -> l.getId().equals(laboratorioId))
                    .map(Laboratorio::getNome).findFirst().orElse("");
            tituloPeriodo.setText(nomeLab);
            subtituloPeriodo.setText("Semana de " + Formatos.periodo(segunda, sexta) + rotuloSemana(segunda, hoje)
                    + resumoOcupacao(reservas, horarios, 5));
        } else {
            for (Laboratorio lab : labs) {
                String sub = lab.getCapacidade() > 0 ? lab.getCapacidade() + " lugares" : "";
                colunas.add(new GradeHorarios.Coluna(lab.getNome(), sub, lab.getId(), referencia, false));
            }
            reservas = controlador.agenda().reservasDoDia(referencia);
            tituloPeriodo.setText(Formatos.dataCompleta(referencia) + (referencia.equals(hoje) ? " (hoje)" : ""));
            subtituloPeriodo.setText("Todos os laboratórios" + resumoOcupacao(reservas, horarios, labs.size()));
        }

        ajustandoData = true;
        irParaData.setValue(Formatos.paraDate(referencia));
        ajustandoData = false;

        grade.mostrar(colunas, horarios, reservas, usuario, agora);
        mostrarStatusPadrao();
    }

    private static String rotuloSemana(LocalDate segunda, LocalDate hoje) {
        LocalDate segundaAtual = Formatos.segundaDaSemana(hoje);
        if (segunda.equals(segundaAtual)) {
            return " (esta semana)";
        }
        if (segunda.equals(segundaAtual.plusWeeks(1))) {
            return " (próxima semana)";
        }
        return "";
    }

    private static String resumoOcupacao(List<ReservaDetalhada> reservas, List<HorarioAula> horarios, int colunas) {
        int total = horarios.size() * colunas;
        if (total == 0) {
            return "";
        }
        java.util.Set<String> visiveis = horarios.stream().map(HorarioAula::id).collect(Collectors.toSet());
        long ocupados = reservas.stream().filter(r -> visiveis.contains(r.reserva().getHorarioId())).count();
        return " · " + (total - ocupados) + " de " + total + " horários livres";
    }

    private void reconstruirChipsDeLaboratorio(List<Laboratorio> labs) {
        String assinatura = labs.stream().map(l -> l.getId() + "=" + l.getNome()).collect(Collectors.joining(";"))
                + "#" + laboratorioId;
        if (assinatura.equals(assinaturaLabs)) {
            return;
        }
        assinaturaLabs = assinatura;
        painelLabs.removeAll();
        ButtonGroup grupo = new ButtonGroup();
        for (Laboratorio lab : labs) {
            Chip chip = new Chip(lab.getNome());
            if (!lab.getDescricao().isEmpty()) {
                chip.setToolTipText(lab.getDescricao());
            }
            chip.setSelected(lab.getId().equals(laboratorioId));
            chip.addActionListener(e -> selecionarLaboratorio(lab.getId()));
            grupo.add(chip);
            painelLabs.add(chip);
        }
        painelLabs.revalidate();
        painelLabs.repaint();
    }

    private void mostrarStatusPadrao() {
        if (limparAviso != null && limparAviso.isRunning()) {
            return;
        }
        status.setForeground(Tema.TEXTO_SUAVE);
        status.setText("Sincronizado às " + HORA_SEGUNDOS.format(java.time.LocalTime.now()));
        status.setToolTipText("Dados em: " + controlador.getArquivoDados()
                + " — atualiza sozinho a cada " + INTERVALO_SINCRONIZACAO_MS / 1000 + " s");
    }

    private void mostrarAviso(String texto) {
        status.setForeground(Tema.SUCESSO);
        status.setText(texto);
        if (limparAviso != null) {
            limparAviso.stop();
        }
        limparAviso = new Timer(7000, e -> {
            ((Timer) e.getSource()).stop();
            mostrarStatusPadrao();
        });
        limparAviso.setRepeats(false);
        limparAviso.start();
    }

    private void aoClicarNaCelula(GradeHorarios.Coluna coluna, HorarioAula horario, ReservaDetalhada reserva) {
        if (reserva != null) {
            if (DialogoDetalhesReserva.abrir(this, controlador, reserva)) {
                mostrarAviso("Reserva cancelada.");
            }
            atualizar();
            return;
        }
        Laboratorio lab = controlador.cadastros().laboratorios(false).stream()
                .filter(l -> Objects.equals(l.getId(), coluna.laboratorioId())).findFirst().orElse(null);
        if (lab == null) {
            atualizar();
            return;
        }
        ResultadoReserva resultado = DialogoReserva.abrir(this, controlador, lab, coluna.data(), horario);
        atualizar();
        if (resultado == null) {
            return;
        }
        int criadas = resultado.criadas().size();
        if (resultado.ignoradas().isEmpty()) {
            mostrarAviso(criadas == 1 ? "Reserva confirmada: " + lab.getNome() + ", "
                    + Formatos.DATA_CURTA.format(coluna.data()) + " às " + horario.getDescricao()
                    : criadas + " reservas confirmadas.");
        } else {
            Mensagens.aviso(this, "Reservas feitas parcialmente",
                    criadas + " reserva(s) confirmada(s).\n\nAs datas abaixo foram puladas porque já estavam ocupadas:\n\n"
                            + String.join("\n", resultado.ignoradas()));
        }
    }

    private void abrirMinhasReservas() {
        DialogoMinhasReservas.abrir(this, controlador, reserva -> {
            modo = Modo.SEMANA;
            laboratorioId = reserva.reserva().getLaboratorioId();
            referencia = reserva.reserva().getData();
            chipSemana.setSelected(true);
        });
        atualizar();
    }
}
