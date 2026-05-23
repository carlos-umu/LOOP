package pds.loop.adapters.mappers;

import org.springframework.stereotype.Component;

import pds.loop.adapters.jpa.entity.UsuarioEntity;
import pds.loop.domain.model.usuario.Email;
import pds.loop.domain.model.usuario.Usuario;
import pds.loop.domain.model.usuario.UsuarioId;

/*	
 * 	TRANSFORMA DATOS ENTRE CAPAS 
 */
@Component
public class UsuarioMapper {

	/*
	 * USUARIO
	 */
	public UsuarioEntity toEntity(Usuario usuario) {
		return new UsuarioEntity(usuario.getId().getId(), usuario.getEmail(), usuario.getNombre());
	}

	public Usuario toModel(UsuarioEntity entity) {
		return new Usuario(new UsuarioId(entity.getIdUsuario()), new Email(entity.getEmail()), entity.getNombre());
	}

}
