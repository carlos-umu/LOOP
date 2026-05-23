package pds.loop.domain.exceptions;

@SuppressWarnings("serial")
public class TableroBloqueadoException extends DomainException {
    public TableroBloqueadoException(String nombreTablero) {
        super("El tablero " + nombreTablero + " está bloqueado y no permite modificaciones.");
    }
}