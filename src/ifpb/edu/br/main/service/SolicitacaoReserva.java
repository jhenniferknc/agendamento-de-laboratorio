package ifpb.edu.br.main.service;

import java.time.LocalDate;

public record SolicitacaoReserva(String laboratorioId, LocalDate data, String horarioId, int horariosSeguidos,
                                 String disciplinaId, String turmaId, String observacao, LocalDate repetirAte) {
}
