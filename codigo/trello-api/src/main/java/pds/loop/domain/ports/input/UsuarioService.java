package pds.loop.domain.ports.input;

import java.util.List;
import java.util.Optional;

import pds.loop.domain.ports.input.dto.TableroDTO;
import pds.loop.domain.ports.input.dto.UsuarioDTO;

public interface UsuarioService {

	/*
	 * USUARIOS
	 */

	void solicitarCodigoLogin(String email);
	
	UsuarioDTO verificarCodigoYAcceder(String email, String codigo);
	
	Optional<UsuarioDTO> obtenerUsuario(String usuarioId);

	Optional<UsuarioDTO> obtenerUsuarioPorEmail(String email);

	List<UsuarioDTO> obtenerTodosLosUsuarios();

	UsuarioDTO editarUsuario(String idUsuario, String nombre);

	void eliminarUsuario(String usuarioId);

	List<TableroDTO> obtenerTablerosDeUsuario(String usuarioId);
}