package pds.loop.domain.ports.input.requests.tablero;

public record EditarTableroCommand(String idTablero, String nombreTablero, boolean bloqueadoTablero) {

}

