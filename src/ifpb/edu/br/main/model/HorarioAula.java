package ifpb.edu.br.main.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public record HorarioAula(String id, Turno turno, LocalTime inicio, LocalTime fim) {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    public String getDescricao() {
        return HORA.format(inicio) + " – " + HORA.format(fim);
    }

    @Override
    public String toString() {
        return getDescricao();
    }
}
