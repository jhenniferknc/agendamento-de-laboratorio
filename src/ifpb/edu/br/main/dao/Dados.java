package ifpb.edu.br.main.dao;

import ifpb.edu.br.main.model.Disciplina;
import ifpb.edu.br.main.model.HorarioAula;
import ifpb.edu.br.main.model.Laboratorio;
import ifpb.edu.br.main.model.Professor;
import ifpb.edu.br.main.model.Reserva;
import ifpb.edu.br.main.model.Turma;
import ifpb.edu.br.main.model.Turno;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Dados {
    public static final int VERSAO_ATUAL = 1;

    private int versao = VERSAO_ATUAL;
    private final List<Professor> professores = new ArrayList<>();
    private final List<Laboratorio> laboratorios = new ArrayList<>();
    private final List<Turma> turmas = new ArrayList<>();
    private final List<Disciplina> disciplinas = new ArrayList<>();
    private final List<HorarioAula> horarios = new ArrayList<>();
    private final List<Reserva> reservas = new ArrayList<>();

    public static Dados inicial() {
        Dados d = new Dados();
        for (int i = 1; i <= 5; i++) {
            d.laboratorios.add(new Laboratorio("lab" + i, String.format("Laboratório %02d", i), "", 0));
        }
        d.horarios.addAll(horariosPadrao());
        return d;
    }

    public static List<HorarioAula> horariosPadrao() {
        return List.of(
                h("M1", Turno.MANHA, "07:00", "07:50"),
                h("M2", Turno.MANHA, "07:50", "08:40"),
                h("M3", Turno.MANHA, "08:40", "09:30"),
                h("M4", Turno.MANHA, "09:50", "10:40"),
                h("M5", Turno.MANHA, "10:40", "11:30"),
                h("M6", Turno.MANHA, "11:30", "12:20"),
                h("T1", Turno.TARDE, "13:00", "13:50"),
                h("T2", Turno.TARDE, "13:50", "14:40"),
                h("T3", Turno.TARDE, "14:40", "15:30"),
                h("T4", Turno.TARDE, "15:50", "16:40"),
                h("T5", Turno.TARDE, "16:40", "17:30"),
                h("N1", Turno.NOITE, "19:00", "19:50"),
                h("N2", Turno.NOITE, "19:50", "20:40"),
                h("N3", Turno.NOITE, "20:50", "21:40"),
                h("N4", Turno.NOITE, "21:40", "22:30"));
    }

    private static HorarioAula h(String id, Turno turno, String inicio, String fim) {
        return new HorarioAula(id, turno, LocalTime.parse(inicio), LocalTime.parse(fim));
    }

    public int getVersao() {
        return versao;
    }

    void setVersao(int versao) {
        this.versao = versao;
    }

    public List<Professor> getProfessores() {
        return professores;
    }

    public List<Laboratorio> getLaboratorios() {
        return laboratorios;
    }

    public List<Turma> getTurmas() {
        return turmas;
    }

    public List<Disciplina> getDisciplinas() {
        return disciplinas;
    }

    public List<HorarioAula> getHorarios() {
        return horarios;
    }

    public List<Reserva> getReservas() {
        return reservas;
    }

    public Optional<Professor> professor(String matricula) {
        return professores.stream().filter(p -> p.getMatricula().equalsIgnoreCase(matricula)).findFirst();
    }

    public Optional<Laboratorio> laboratorio(String id) {
        return laboratorios.stream().filter(l -> l.getId().equals(id)).findFirst();
    }

    public Optional<Turma> turma(String id) {
        return turmas.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    public Optional<Disciplina> disciplina(String id) {
        return disciplinas.stream().filter(x -> x.getId().equals(id)).findFirst();
    }

    public Optional<HorarioAula> horario(String id) {
        return horarios.stream().filter(h -> h.id().equals(id)).findFirst();
    }

    public Optional<Reserva> reserva(String id) {
        return reservas.stream().filter(r -> r.getId().equals(id)).findFirst();
    }

    public int ordemDoHorario(String horarioId) {
        for (int i = 0; i < horarios.size(); i++) {
            if (horarios.get(i).id().equals(horarioId)) {
                return i;
            }
        }
        return Integer.MAX_VALUE;
    }
}
