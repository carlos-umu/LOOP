package pds.loop.domain.ports.output;

import java.util.List;
import java.util.Optional;

import pds.loop.domain.model.usuario.Email;
import pds.loop.domain.model.usuario.Usuario;
import pds.loop.domain.model.usuario.UsuarioId;

/*	
 * 	PUERTO DE SALIDA
 * 	OPERACIONES DE PERSISTENCIA
 */
public interface UsuarioRepository {

	/*
	 * METODOS USUARIO
	 */

	void save(Usuario usuario);

	Optional<Usuario> findById(UsuarioId id);

	Optional<Usuario> buscarPorEmail(Email email);

	List<Usuario> buscarTodos();

	Usuario actualizar(Usuario usuario);

	void eliminar(UsuarioId id);
}
