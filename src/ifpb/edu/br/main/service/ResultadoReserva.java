package ifpb.edu.br.main.service;

import ifpb.edu.br.main.model.Reserva;

import java.util.List;

public record ResultadoReserva(List<Reserva> criadas, List<String> ignoradas) {
}
