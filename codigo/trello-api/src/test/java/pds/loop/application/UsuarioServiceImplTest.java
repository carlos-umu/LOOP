package pds.loop.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pds.loop.domain.model.usuario.CodigoLogin;
import pds.loop.domain.model.usuario.Email;
import pds.loop.domain.model.usuario.Usuario;
import pds.loop.domain.model.usuario.UsuarioId;
import pds.loop.domain.ports.input.dto.UsuarioDTO;
import pds.loop.domain.ports.output.CodigoLoginRepository;
import pds.loop.domain.ports.output.EmailSenderPort;
import pds.loop.domain.ports.output.TableroRepository;
import pds.loop.domain.ports.output.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private CodigoLoginRepository codigoLoginRepository;
    @Mock
    private TableroRepository tableroRepository;
    @Mock
    private EmailSenderPort emailSenderPort;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    // ==============================================================================================
    // 1. TESTS DE SOLICITAR CÓDIGO (Lógica de Generación y Caducidad)
    // ==============================================================================================

    @Test
    @DisplayName("Debe generar un código nuevo si el usuario no tiene ninguno activo")
    void solicitarCodigoGeneraNuevoCodigoConCaducidadDe5Minutos() {
        String email = "test@um.es";
        when(codigoLoginRepository.obtenerCodigoPorEmail(email)).thenReturn(Optional.empty());

        usuarioService.solicitarCodigoLogin(email);

        // Capturamos los argumentos que el servicio le pasa al repositorio
        ArgumentCaptor<String> codigoCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<LocalDateTime> fechaCaptor = ArgumentCaptor.forClass(LocalDateTime.class);

        // Como usamos capture() (que es un Matcher), el primer argumento TIENE que ser eq(email)
        verify(codigoLoginRepository).guardarCodigo(eq(email), codigoCaptor.capture(), fechaCaptor.capture());

        // Como usamos getValue() (que saca el valor real), NINGÚN argumento lleva Matcher
        verify(emailSenderPort).enviarCodigoLogin(email, codigoCaptor.getValue());

        String codigoGuardado = codigoCaptor.getValue();
        LocalDateTime expiracionGuardada = fechaCaptor.getValue();

        // Verificamos que el código tiene 6 dígitos
        assertTrue(codigoGuardado.matches("\\d{6}"));

        // Verificamos que la caducidad es en el futuro (aprox 5 minutos)
        assertTrue(expiracionGuardada.isAfter(LocalDateTime.now().plusMinutes(4)));
        assertTrue(expiracionGuardada.isBefore(LocalDateTime.now().plusMinutes(6)));
    }

    @Test
    @DisplayName("Debe reenviar el MISMO código si el usuario solicita otro y el anterior no ha caducado")
    void solicitarCodigoReenviaMismoCodigoSiNoHaCaducado() {
        String email = "test@um.es";
        String codigoExistente = "123456";
        LocalDateTime expiracionFutura = LocalDateTime.now().plusMinutes(3); // Aún le quedan 3 min

        CodigoLogin codigoActivo = new CodigoLogin(codigoExistente, expiracionFutura);
        when(codigoLoginRepository.obtenerCodigoPorEmail(email)).thenReturn(Optional.of(codigoActivo));

        usuarioService.solicitarCodigoLogin(email);

        // Verificamos que NO se guarda un código nuevo en la BD
        verify(codigoLoginRepository, never()).guardarCodigo(any(), any(), any());

        // Verificamos que se envía por email el código VIEJO
        verify(emailSenderPort).enviarCodigoLogin(email, codigoExistente);
    }

    @Test
    @DisplayName("Debe generar un código NUEVO si el usuario solicita otro y el anterior ya había caducado")
    void solicitarCodigoGeneraNuevoSiElAnteriorCaduco() {
        String email = "test@um.es";
        String codigoViejo = "111111";
        LocalDateTime expiracionPasada = LocalDateTime.now().minusMinutes(1); // Caducó hace 1 minuto

        CodigoLogin codigoCaducado = new CodigoLogin(codigoViejo, expiracionPasada);
        when(codigoLoginRepository.obtenerCodigoPorEmail(email)).thenReturn(Optional.of(codigoCaducado));

        usuarioService.solicitarCodigoLogin(email);

        // Verificamos que SÍ se guarda un código nuevo
        verify(codigoLoginRepository).guardarCodigo(eq(email), any(), any());
        // Verificamos que el correo que se envía NO es el viejo
        verify(emailSenderPort, never()).enviarCodigoLogin(email, codigoViejo);
    }


    // ==============================================================================================
    // 2. TESTS DE VERIFICAR CÓDIGO (Login, Registro y Seguridad)
    // ==============================================================================================

    @Test
    @DisplayName("Un código caducado debe lanzar excepción y borrarse de la BD por seguridad")
    void verificarCodigoFallaYBorraSiEstaCaducado() {
        String email = "test@um.es";
        String codigoEnviado = "123456";
        CodigoLogin codigoCaducado = new CodigoLogin(codigoEnviado, LocalDateTime.now().minusMinutes(2));

        when(codigoLoginRepository.obtenerCodigoPorEmail(email)).thenReturn(Optional.of(codigoCaducado));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.verificarCodigoYAcceder(email, codigoEnviado));

        assertEquals("El código ha caducado. Solicita uno nuevo.", exception.getMessage());

        // Comprobamos que el servicio limpia la BD
        verify(codigoLoginRepository).eliminarCodigo(email);
    }

    @Test
    @DisplayName("Un código incorrecto (pero en tiempo) debe lanzar excepción y NO borrarse para permitir reintentos")
    void verificarCodigoFallaSiEsIncorrecto() {
        String email = "test@um.es";
        CodigoLogin codigoValido = new CodigoLogin("123456", LocalDateTime.now().plusMinutes(2));

        when(codigoLoginRepository.obtenerCodigoPorEmail(email)).thenReturn(Optional.of(codigoValido));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.verificarCodigoYAcceder(email, "999999")); // Mandamos el código mal

        assertEquals("Código incorrecto", exception.getMessage());

        // Verificamos que NO se borra el código, dándole al usuario la oportunidad de corregirlo
        verify(codigoLoginRepository, never()).eliminarCodigo(email);
    }

    @Test
    @DisplayName("Si el código es correcto y el usuario NO existe, debe registrarlo y devolverlo")
    void verificarCodigoExitoCreaUsuarioNuevo() {
        String email = "nuevo@um.es";
        String codigo = "123456";
        CodigoLogin codigoValido = new CodigoLogin(codigo, LocalDateTime.now().plusMinutes(2));

        when(codigoLoginRepository.obtenerCodigoPorEmail(email)).thenReturn(Optional.of(codigoValido));
        when(usuarioRepository.buscarPorEmail(new Email(email))).thenReturn(Optional.empty()); // Usuario no existe

        UsuarioDTO resultado = usuarioService.verificarCodigoYAcceder(email, codigo);

        // Se borra el código tras un uso exitoso
        verify(codigoLoginRepository).eliminarCodigo(email);

        // Se guarda el nuevo usuario
        ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(usuarioCaptor.capture());

        assertEquals(email, usuarioCaptor.getValue().getEmail());
        assertEquals("nuevo", usuarioCaptor.getValue().getNombre()); // Coge la parte antes del @

        assertEquals(email, resultado.email());
        assertEquals("nuevo", resultado.nombre());
    }

    @Test
    @DisplayName("Si el código es correcto y el usuario YA existe, debe hacer login sin volver a guardarlo")
    void verificarCodigoExitoHaceLoginUsuarioExistente() {
        String email = "viejo@um.es";
        String codigo = "123456";
        CodigoLogin codigoValido = new CodigoLogin(codigo, LocalDateTime.now().plusMinutes(2));
        Usuario usuarioExistente = new Usuario(new UsuarioId("u-1"), new Email(email), "Veterano");

        when(codigoLoginRepository.obtenerCodigoPorEmail(email)).thenReturn(Optional.of(codigoValido));
        when(usuarioRepository.buscarPorEmail(new Email(email))).thenReturn(Optional.of(usuarioExistente));

        UsuarioDTO resultado = usuarioService.verificarCodigoYAcceder(email, codigo);

        verify(codigoLoginRepository).eliminarCodigo(email); // Se limpia el código
        verify(usuarioRepository, never()).save(any()); // NO se guarda, porque ya existía

        assertEquals("u-1", resultado.id());
        assertEquals("Veterano", resultado.nombre());
    }
}