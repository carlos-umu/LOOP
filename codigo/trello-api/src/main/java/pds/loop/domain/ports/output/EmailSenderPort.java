package pds.loop.domain.ports.output;

public interface EmailSenderPort {

	void enviarCodigoLogin(String destinatario, String codigo);
}