package ifpb.edu.br.main.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class Reserva {
    private final String id;
    private final String laboratorioId;
    private final LocalDate data;
    private final String horarioId;
    private final String professorMatricula;
    private final String disciplinaId;
    private final String turmaId;
    private final String observacao;
    private final String serieId;
    private final LocalDateTime criadaEm;

    public Reserva(String id, String laboratorioId, LocalDate data, String horarioId, String professorMatricula,
                   String disciplinaId, String turmaId, String observacao, String serieId, LocalDateTime criadaEm) {
        this.id = id;
        this.laboratorioId = laboratorioId;
        this.data = data;
        this.horarioId = horarioId;
        this.professorMatricula = professorMatricula;
        this.disciplinaId = disciplinaId;
        this.turmaId = turmaId;
        this.observacao = observacao;
        this.serieId = serieId;
        this.criadaEm = criadaEm;
    }

    public String getId() {
        return id;
    }

    public String getLaboratorioId() {
        return laboratorioId;
    }

    public LocalDate getData() {
        return data;
    }

    public String getHorarioId() {
        return horarioId;
    }

    public String getProfessorMatricula() {
        return professorMatricula;
    }

    public String getDisciplinaId() {
        return disciplinaId;
    }

    public String getTurmaId() {
        return turmaId;
    }

    public String getObservacao() {
        return observacao;
    }

    public String getSerieId() {
        return serieId;
    }

    public boolean isDeSerie() {
        return serieId != null;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Reserva outra && id.equals(outra.id));
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
