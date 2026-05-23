package pds.loop.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.security.SecureRandom;
import java.util.UUID;

import org.springframework.stereotype.Service;

import pds.loop.domain.exceptions.EmailServiceException;
import pds.loop.domain.exceptions.EntidadNoEncontradaException;
import pds.loop.domain.model.tablero.Tablero;
import pds.loop.domain.model.usuario.CodigoLogin;
import pds.loop.domain.model.usuario.Email;
import pds.loop.domain.model.usuario.Usuario;
import pds.loop.domain.model.usuario.UsuarioId;
import pds.loop.domain.ports.input.UsuarioService;
import pds.loop.domain.ports.input.dto.TableroDTO;
import pds.loop.domain.ports.input.dto.UsuarioDTO;
import pds.loop.domain.ports.output.CodigoLoginRepository;
import pds.loop.domain.ports.output.EmailSenderPort;
import pds.loop.domain.ports.output.TableroRepository;
import pds.loop.domain.ports.output.UsuarioRepository;

/*	
 * 	CASOS DE USO
 * 	CONTIENE LOGICA SENCILLA Y COORDINA FLUJOS
 *  ORQUESTA LAS LLAMADAS AL REPOSITORIO
 */
@Service
public class UsuarioServiceImpl implements UsuarioService {

	/*
	 * PROPIEDADES
	 */
	private final UsuarioRepository usuarioRepository;
	private final CodigoLoginRepository codigoLoginRepository; // Nuestro nuevo puerto
	private final TableroRepository tableroRepository;
	private final SecureRandom codigoRandom = new SecureRandom();
	private final EmailSenderPort emailSenderPort;

	public UsuarioServiceImpl(UsuarioRepository usuarioRepository, CodigoLoginRepository codigoLoginRepository,
			TableroRepository tableroRepository, EmailSenderPort emailSenderPort) {
		this.usuarioRepository = usuarioRepository;
		this.codigoLoginRepository = codigoLoginRepository;
		this.tableroRepository = tableroRepository;
		this.emailSenderPort = emailSenderPort;
	}

	/*
	 * METODOS DE AUTENTICACIÓN (LOGIN/REGISTRO CON CÓDIGO)
	 */

	@Override
	public void solicitarCodigoLogin(String email) {
		Email emailVO = new Email(email);
		String emailStr = emailVO.value();

		Optional<CodigoLogin> optDetalles = codigoLoginRepository.obtenerCodigoPorEmail(emailStr);
		String codigoAEnviar;

		// Si ya tiene un código y NO ha caducado, se lo reenviamos.
		if (optDetalles.isPresent() && optDetalles.get().fechaExpiracion().isAfter(LocalDateTime.now())) {
			codigoAEnviar = optDetalles.get().codigo();
		} else {
			// Si no tiene código o el que tiene ya caducó, generamos uno nuevo con 5 min de
			// vida
			codigoAEnviar = String.format("%06d", codigoRandom.nextInt(999999));
			codigoLoginRepository.guardarCodigo(emailStr, codigoAEnviar, LocalDateTime.now().plusMinutes(5));
		}

		try {
			emailSenderPort.enviarCodigoLogin(emailStr, codigoAEnviar);
		} catch (Exception e) {
			throw new EmailServiceException("No se pudo enviar el correo con el código", e);
		}
	}

	@Override
	public UsuarioDTO verificarCodigoYAcceder(String email, String codigo) {
		Email emailVO = new Email(email);
		String emailStr = emailVO.value();

		CodigoLogin detalles = codigoLoginRepository.obtenerCodigoPorEmail(emailStr)
				.orElseThrow(() -> new IllegalArgumentException("No hay código solicitado para este email"));

		if (detalles.fechaExpiracion().isBefore(LocalDateTime.now())) {
			codigoLoginRepository.eliminarCodigo(emailStr); // Limpiamos la BD
			throw new IllegalArgumentException("El código ha caducado. Solicita uno nuevo.");
		}

		if (!detalles.codigo().equals(codigo)) {
			throw new IllegalArgumentException("Código incorrecto");
		}

		codigoLoginRepository.eliminarCodigo(emailStr);

		Usuario usuario = usuarioRepository.buscarPorEmail(emailVO)
				.orElseGet(() -> crearNuevoUsuarioEnBD(emailVO, emailStr.split("@")[0]));

		return new UsuarioDTO(usuario.getId().getId(), usuario.getEmail(), usuario.getNombre());
	}

	private Usuario crearNuevoUsuarioEnBD(Email emailVO, String nombre) {
		Usuario nuevoUsuario = new Usuario(new UsuarioId(UUID.randomUUID().toString()), emailVO, nombre);
		usuarioRepository.save(nuevoUsuario);
		return nuevoUsuario;
	}

	@Override
	public Optional<UsuarioDTO> obtenerUsuario(String usuarioId) {
		return usuarioRepository.findById(new UsuarioId(usuarioId)).map(this::toDTO);
	}

	@Override
	public Optional<UsuarioDTO> obtenerUsuarioPorEmail(String email) {
		return usuarioRepository.buscarPorEmail(new Email(email)).map(this::toDTO);
	}

	@Override
	public List<UsuarioDTO> obtenerTodosLosUsuarios() {
		return usuarioRepository.buscarTodos().stream().map(this::toDTO).toList();
	}

	@Override
	public UsuarioDTO editarUsuario(String idUsuario, String nombre) {
		Usuario usuario = usuarioRepository.findById(new UsuarioId(idUsuario))
				.orElseThrow(() -> new NoSuchElementException(EntidadNoEncontradaException.USUARIO_NO_ENCONTRADO + idUsuario));

		// campos modificables
		usuario.setNombre(nombre);
		Usuario actualizado = usuarioRepository.actualizar(usuario);
		return toDTO(actualizado);
	}

	@Override
	public void eliminarUsuario(String usuarioId) {
		usuarioRepository.eliminar(new UsuarioId(usuarioId));
	}

	@Override
	public List<TableroDTO> obtenerTablerosDeUsuario(String usuarioId) {
		Usuario usuario = usuarioRepository.findById(new UsuarioId(usuarioId))
				.orElseThrow(() -> new NoSuchElementException(EntidadNoEncontradaException.USUARIO_NO_ENCONTRADO + usuarioId));

		return tableroRepository.obtenerTablerosPorEmailCreador(usuario.getEmail()).stream().map(this::toDTO).toList();
	}

	private UsuarioDTO toDTO(Usuario usuario) {
		return new UsuarioDTO(usuario.getId().getId(), usuario.getEmail(), usuario.getNombre());
	}

	private TableroDTO toDTO(Tablero tablero) {
		return new TableroDTO(tablero.getIdTablero().getId(), tablero.getNombreTablero(), tablero.getUrlTablero(),
				tablero.getEmailCreador(), tablero.isBloqueadoTablero());
	}
}
