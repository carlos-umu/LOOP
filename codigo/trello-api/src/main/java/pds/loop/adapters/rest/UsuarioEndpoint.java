package pds.loop.adapters.rest;

import java.util.List;
import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pds.loop.domain.ports.input.UsuarioService;
import pds.loop.domain.ports.input.dto.TableroDTO;
import pds.loop.domain.ports.input.dto.UsuarioDTO;
import pds.loop.domain.ports.input.requests.usuario.EditarUsuarioCommand;
import pds.loop.domain.ports.input.requests.usuario.LoginCommand;
import pds.loop.domain.ports.input.requests.usuario.RegistrarUsuarioCommand;

/*
 * ADAPTADOR DE ENTRADA, PUERTA DE ENTRA AL BACKEND
 * EXPONE LOS ENDPOINTS A LA API Y RECIBE PETICIONES HTTP
 * SOLO DELEGA EN EL SERVICIO
 * */

@RestController
@RequestMapping("/usuarios")
public class UsuarioEndpoint {

	private static final Logger log = LoggerFactory.getLogger(UsuarioEndpoint.class);
	private final UsuarioService usuarioService;

	public UsuarioEndpoint(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	/*
	 * ==========================================
	 * GESTIÓN GLOBAL DE EXCEPCIONES
	 * ==========================================
	 */

	@ExceptionHandler(NoSuchElementException.class)
	public ResponseEntity<String> handleNotFound(NoSuchElementException ex) {
		log.warn("Usuario/Recurso no encontrado: {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
		log.warn("Error de validación/autorización: {}", ex.getMessage());
		// Distinguimos si es un error de credenciales (401) o de formato (400)
		if (ex.getMessage() != null && (ex.getMessage().toLowerCase().contains("código") || ex.getMessage().contains("caducado"))) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ex.getMessage());
		}
		return ResponseEntity.badRequest().body(ex.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> handleGlobalError(Exception ex) {
		log.error("Error interno del servidor en Usuarios: ", ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error inesperado");
	}

	/*
	 * ==========================================
	 * METODOS DE AUTENTICACIÓN (LOGIN / REGISTRO)
	 * ==========================================
	 */

	@PostMapping("/solicitar-codigo")
	public ResponseEntity<Void> solicitarCodigo(@RequestBody LoginCommand request) {
		String email = request.email(); // 1. Extraemos el valor a una variable
		log.info("Solicitando código para: {}", email); // 2. Ya no hay ejecución de métodos aquí
		usuarioService.solicitarCodigoLogin(email); // 3. Reusamos la variable
		return ResponseEntity.ok().build();
	}

	@PostMapping("/verificar-codigo")
	public ResponseEntity<UsuarioDTO> verificarCodigo(@RequestBody RegistrarUsuarioCommand request) {
		String email = request.email(); // Lo mismo aquí
		log.info("Verificando código para: {}", email);
		UsuarioDTO dto = usuarioService.verificarCodigoYAcceder(email, request.codigo());
		return ResponseEntity.ok(dto);
	}

	/*
	 * ==========================================
	 * METODOS DE GESTIÓN DE USUARIOS
	 * ==========================================
	 */

	@GetMapping
	public ResponseEntity<List<UsuarioDTO>> obtenerTodos() {
		return ResponseEntity.ok(usuarioService.obtenerTodosLosUsuarios());
	}

	@GetMapping("/{id}")
	public ResponseEntity<UsuarioDTO> obtenerPorId(@PathVariable String id) {
		return usuarioService.obtenerUsuario(id)
				.map(ResponseEntity::ok)
				// Lanzamos la excepción para que el Handler la procese y saque el log unificado
				.orElseThrow(() -> new NoSuchElementException("Usuario no encontrado con ID: " + id));
	}

	@GetMapping("/email/{email}")
	public ResponseEntity<UsuarioDTO> obtenerPorEmail(@PathVariable String email) {
		return usuarioService.obtenerUsuarioPorEmail(email)
				.map(ResponseEntity::ok)
				.orElseThrow(() -> new NoSuchElementException("Usuario no encontrado con email: " + email));
	}

	@PutMapping("/{id}")
	public ResponseEntity<UsuarioDTO> editarUsuario(@PathVariable String id, @RequestBody EditarUsuarioCommand cmd) {
		log.info("Editando usuario: {}", id);
		UsuarioDTO dto = usuarioService.editarUsuario(id, cmd.nombre());
		return ResponseEntity.ok(dto);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminarUsuario(@PathVariable String id) {
		log.info("Eliminando usuario: {}", id);
		usuarioService.eliminarUsuario(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/{id}/tableros")
	public ResponseEntity<List<TableroDTO>> obtenerTablerosDeUsuario(@PathVariable String id) {
		return ResponseEntity.ok(usuarioService.obtenerTablerosDeUsuario(id));
	}
}