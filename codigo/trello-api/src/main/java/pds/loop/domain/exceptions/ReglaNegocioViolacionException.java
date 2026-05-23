package pds.loop.domain.exceptions;

@SuppressWarnings("serial")
public class ReglaNegocioViolacionException extends DomainException {
    public ReglaNegocioViolacionException(String mensaje){
        super(mensaje);
    }
}
