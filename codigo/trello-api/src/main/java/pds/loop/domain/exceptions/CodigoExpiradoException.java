package pds.loop.domain.exceptions;

@SuppressWarnings("serial")
public class CodigoExpiradoException extends DomainException {
    public CodigoExpiradoException(String id) {
        super("El código de inicio de sesión ha expirado.");
    }
}