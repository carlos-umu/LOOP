package pds.loop.domain.exceptions;

@SuppressWarnings("serial")
public class EmailServiceException extends RuntimeException {
    public EmailServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}