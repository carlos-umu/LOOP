package pds.loop.adapters.email;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailSenderAdapterTest {

    @Mock
    private JavaMailSender mailSender; // Simulamos la librería externa de Spring

    @InjectMocks
    private EmailSenderAdapter emailSenderAdapter; // Instanciamos nuestro adaptador inyectándole el mock

    @Test
    void enviarCodigoLogin_ConstruyeYEnviaElCorreoCorrectamente() {
        // Preparación
        String destinatario = "usuario@um.es";
        String codigo = "123456";

        emailSenderAdapter.enviarCodigoLogin(destinatario, codigo);

        // para atrapar el mensaje exacto que nuestro adaptador le pasó a JavaMailSender
        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);

        // Verificamos que el metodo send() fue llamado exactamente 1 vez y capturamos su argumento
        verify(mailSender).send(messageCaptor.capture());

        SimpleMailMessage mensajeEnviado = messageCaptor.getValue();

        // Comprobamos que el adaptador montó el correo correctamente
        assertNotNull(mensajeEnviado);
        assertEquals("loopappui@gmail.com", mensajeEnviado.getFrom());

        assertNotNull(mensajeEnviado.getTo());
        assertEquals(1, mensajeEnviado.getTo().length);
        assertEquals(destinatario, mensajeEnviado.getTo()[0]);

        assertEquals("Tu código de acceso para Loop", mensajeEnviado.getSubject());

        String textoEsperado = "Hola,\n\nTu código seguro de acceso es: 123456\n\nIntroduce este código en la aplicación para entrar.";
        assertEquals(textoEsperado, mensajeEnviado.getText());
    }
}