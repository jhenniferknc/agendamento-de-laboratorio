package ifpb.edu.br.main.view;

import ifpb.edu.br.main.controller.Controlador;
import ifpb.edu.br.main.dao.ErroPersistencia;
import ifpb.edu.br.main.model.Disciplina;
import ifpb.edu.br.main.model.HorarioAula;
import ifpb.edu.br.main.model.Laboratorio;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.model.Turma;
import ifpb.edu.br.main.service.RegraNegocioException;
import ifpb.edu.br.main.service.ResultadoReserva;
import ifpb.edu.br.main.service.ServicoAgenda;
import ifpb.edu.br.main.service.SolicitacaoReserva;

import javax.swing.Box;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public class DialogoReserva extends DialogoBase {
    private static String ultimaDisciplinaId;
    private static String ultimaTurmaId;

    private final Controlador controlador;
    private final Laboratorio laboratorio;
    private final LocalDate data;
    private final HorarioAula horario;

    private final JComboBox<Disciplina> comboDisciplina = new JComboBox<>();
    private final JComboBox<Turma> comboTurma = new JComboBox<>();
    private final JSpinner seguidos;
    private final JLabel intervalo = Tema.textoSuave("");
    private final JCheckBox repetir = new JCheckBox("Repetir toda semana até");
    private final JSpinner repetirAte = new JSpinner();
    private final JLabel totalSemanas = Tema.textoSuave("");
    private final JTextField observacao = new JTextField(28);
    private final RotuloErro erro = new RotuloErro(400);
    private ResultadoReserva resultado;

    private DialogoReserva(Component pai, Controlador controlador, Laboratorio laboratorio, LocalDate data,
                           HorarioAula horario) {
        super(pai, "Nova reserva");
        this.controlador = controlador;
        this.laboratorio = laboratorio;
        this.data = data;
        this.horario = horario;

        int maximo = controlador.agenda().maximoHorariosSeguidos(horario.id());
        seguidos = new JSpinner(new SpinnerNumberModel(1, 1, maximo, 1));
        seguidos.addChangeListener(e -> atualizarIntervalo());
        seguidos.setEnabled(maximo > 1);

        LocalDate limite = data.plusWeeks(ServicoAgenda.MAXIMO_SEMANAS_REPETICAO);
        LocalDate padrao = data.plusMonths(3);
        repetirAte.setModel(new SpinnerDateModel(Formatos.paraDate(padrao), Formatos.paraDate(data.plusDays(7)),
                Formatos.paraDate(limite), java.util.Calendar.DAY_OF_MONTH));
        repetirAte.setEditor(new JSpinner.DateEditor(repetirAte, "dd/MM/yyyy"));
        repetirAte.setEnabled(false);
        repetirAte.addChangeListener(e -> atualizarTotalSemanas());
        repetir.setOpaque(false);
        repetir.addActionListener(e -> {
            repetirAte.setEnabled(repetir.isSelected());
            atualizarTotalSemanas();
        });

        comboTurma.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> lista, Object valor, int i,
                                                          boolean selecionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, i, selecionado, foco);
                if (valor == null) {
                    setText("Cadastre uma turma →");
                }
                return this;
            }
        });
        comboDisciplina.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> lista, Object valor, int i,
                                                          boolean selecionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, i, selecionado, foco);
                if (valor == null) {
                    setText("Cadastre uma disciplina →");
                }
                return this;
            }
        });
        carregarDisciplinas(ultimaDisciplinaId);
        carregarTurmas(ultimaTurmaId);

        Botao novaDisciplina = Botao.link("+ Nova");
        Botao novaTurma = Botao.link("+ Nova");
        novaDisciplina.setToolTipText("Cadastrar uma disciplina sua");
        novaTurma.setToolTipText("Cadastrar uma turma que ainda não está na lista");
        novaDisciplina.addActionListener(e -> criarDisciplina());
        novaTurma.addActionListener(e -> criarTurma());

        JPanel linhaSeguidos = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linhaSeguidos.setOpaque(false);
        seguidos.setPreferredSize(new Dimension(64, seguidos.getPreferredSize().height));
        linhaSeguidos.add(seguidos);
        linhaSeguidos.add(Box.createHorizontalStrut(10));
        linhaSeguidos.add(intervalo);

        JPanel linhaRepetir = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        linhaRepetir.setOpaque(false);
        repetirAte.setPreferredSize(new Dimension(118, repetirAte.getPreferredSize().height));
        repetir.setBorder(Tema.margem(0, 0, 0, 0));
        linhaRepetir.add(repetir);
        linhaRepetir.add(Box.createHorizontalStrut(8));
        linhaRepetir.add(repetirAte);
        linhaRepetir.add(Box.createHorizontalStrut(8));
        linhaRepetir.add(totalSemanas);

        Formulario form = new Formulario()
                .adicionar(cabecalho(), 0)
                .campo("Disciplina", Tema.linha(comboDisciplina, novaDisciplina))
                .campo("Turma", Tema.linha(comboTurma, novaTurma))
                .campo("Quantidade de horários seguidos (aula dupla = 2)", linhaSeguidos)
                .adicionar(linhaRepetir, 14)
                .campo("Observação (opcional)", observacao)
                .adicionar(erro, 12);

        Botao cancelar = Botao.secundario("Cancelar");
        Botao confirmar = Botao.primario("Confirmar reserva");
        cancelar.addActionListener(e -> dispose());
        confirmar.addActionListener(e -> confirmar());
        botoesDireita.add(cancelar);
        botoesDireita.add(confirmar);
        getRootPane().setDefaultButton(confirmar);

        atualizarIntervalo();
        montar(form);
        setMinimumSize(new Dimension(520, getHeight()));
        setResizable(false);
    }

    public static ResultadoReserva abrir(Component pai, Controlador controlador, Laboratorio laboratorio,
                                         LocalDate data, HorarioAula horario) {
        DialogoReserva d = new DialogoReserva(pai, controlador, laboratorio, data, horario);
        d.setVisible(true);
        return d.resultado;
    }

    private JPanel cabecalho() {
        Cartao c = new Cartao(new BorderLayout(), Tema.PRIMARIA_SUAVE);
        c.setBorder(Tema.margem(12, 16, 14, 16));
        JLabel lab = Tema.titulo(laboratorio.getNome(), 17);
        lab.setForeground(Tema.PRIMARIA_ESCURA);
        JLabel quando = new JLabel(Formatos.dataCompleta(data) + " · a partir de " + Formatos.HORA.format(horario.inicio()));
        quando.setFont(Tema.fonte(Font.PLAIN, 13));
        quando.setForeground(Tema.TEXTO);
        c.add(lab, BorderLayout.NORTH);
        c.add(quando, BorderLayout.SOUTH);
        return c;
    }

    private void atualizarIntervalo() {
        int n = (Integer) seguidos.getValue();
        List<HorarioAula> hs = controlador.agenda().horariosSeguidos(horario.id(), n);
        String texto = Formatos.HORA.format(hs.get(0).inicio()) + " – " + Formatos.HORA.format(hs.get(hs.size() - 1).fim());
        intervalo.setText(texto + " · " + horario.turno().getDescricao());
    }

    private void atualizarTotalSemanas() {
        if (!repetir.isSelected()) {
            totalSemanas.setText("");
            return;
        }
        LocalDate ate = Formatos.paraLocalDate((Date) repetirAte.getValue());
        long semanas = java.time.temporal.ChronoUnit.WEEKS.between(data, ate) + 1;
        totalSemanas.setText("(" + semanas + " semanas)");
    }

    private void carregarDisciplinas(String selecionarId) {
        List<Disciplina> lista = controlador.cadastros().disciplinasDe(usuario());
        comboDisciplina.setModel(new DefaultComboBoxModel<>(lista.toArray(new Disciplina[0])));
        lista.stream().filter(x -> x.getId().equals(selecionarId)).findFirst().ifPresent(comboDisciplina::setSelectedItem);
        if (lista.isEmpty()) {
            comboDisciplina.setSelectedItem(null);
        }
    }

    private void carregarTurmas(String selecionarId) {
        List<Turma> lista = controlador.cadastros().turmas(false);
        comboTurma.setModel(new DefaultComboBoxModel<>(lista.toArray(new Turma[0])));
        lista.stream().filter(t -> t.getId().equals(selecionarId)).findFirst().ifPresent(comboTurma::setSelectedItem);
        if (lista.isEmpty()) {
            comboTurma.setSelectedItem(null);
        }
    }

    private void criarDisciplina() {
        String nome = JOptionPane.showInputDialog(this, "Nome da disciplina:", "Nova disciplina", JOptionPane.PLAIN_MESSAGE);
        if (nome == null) {
            return;
        }
        try {
            Disciplina nova = controlador.cadastros().adicionarDisciplina(usuario(), nome);
            carregarDisciplinas(nova.getId());
            erro.esconder();
        } catch (RegraNegocioException | ErroPersistencia e) {
            erro.mostrar(e.getMessage());
        }
        pack();
    }

    private void criarTurma() {
        Formularios.DadosTurma dados = Formularios.pedirTurma(this, "Nova turma", null);
        if (dados == null) {
            return;
        }
        try {
            Turma nova = controlador.cadastros().criarTurma(usuario(), dados.nome(), dados.nivel());
            carregarTurmas(nova.getId());
            erro.esconder();
        } catch (RegraNegocioException | ErroPersistencia e) {
            erro.mostrar(e.getMessage());
        }
        pack();
    }

    private void confirmar() {
        Disciplina disciplina = (Disciplina) comboDisciplina.getSelectedItem();
        Turma turma = (Turma) comboTurma.getSelectedItem();
        if (disciplina == null) {
            erro.mostrar("Escolha a disciplina. Se ela não estiver na lista, clique em \"+ Nova\".");
            pack();
            return;
        }
        if (turma == null) {
            erro.mostrar("Escolha a turma. Se ela não estiver na lista, clique em \"+ Nova\".");
            pack();
            return;
        }
        LocalDate ate = repetir.isSelected() ? Formatos.paraLocalDate((Date) repetirAte.getValue()) : null;
        SolicitacaoReserva pedido = new SolicitacaoReserva(laboratorio.getId(), data, horario.id(),
                (Integer) seguidos.getValue(), disciplina.getId(), turma.getId(), observacao.getText(), ate);
        try {
            resultado = controlador.agenda().reservar(usuario(), pedido);
            ultimaDisciplinaId = disciplina.getId();
            ultimaTurmaId = turma.getId();
            dispose();
        } catch (RegraNegocioException | ErroPersistencia e) {
            erro.mostrar(e.getMessage());
            pack();
        }
    }

    private Professor usuario() {
        return controlador.getUsuario();
    }
}
