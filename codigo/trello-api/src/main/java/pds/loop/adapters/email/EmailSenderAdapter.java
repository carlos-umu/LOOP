package pds.loop.adapters.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import pds.loop.domain.ports.output.EmailSenderPort;

/**
 * ADAPTADOR DE SALIDA (Output Adapter) - Capa de Infraestructura Implementa un
 * Puerto de Salida (EmailSenderPort) para enviar correos electrónicos desde el
 * Dominio.
 */
@Component
public class EmailSenderAdapter implements EmailSenderPort {

	private final JavaMailSender mailSender;
	private static final Logger log = LoggerFactory.getLogger(EmailSenderAdapter.class);

	/*
	 * Constructor
	 */
	public EmailSenderAdapter(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	/*
	 * Construye y envía el correo electrónico con el código de acceso.
	 */

	@Override
	public void enviarCodigoLogin(String destinatario, String codigo) {
		SimpleMailMessage mensaje = new SimpleMailMessage();

		mensaje.setFrom("loopappui@gmail.com");
		mensaje.setTo(destinatario);
		mensaje.setSubject("Tu código de acceso para Loop");
		mensaje.setText("Hola,\n\nTu código seguro de acceso es: " + codigo
				+ "\n\nIntroduce este código en la aplicación para entrar.");

		mailSender.send(mensaje);
		String mensajeEnvio = "Correo enviado con éxito " + "a: " + destinatario;
		log.info(mensajeEnvio);
	}
}
