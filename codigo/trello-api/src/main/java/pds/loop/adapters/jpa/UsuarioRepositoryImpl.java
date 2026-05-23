package pds.loop.adapters.jpa;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import pds.loop.adapters.jpa.entity.UsuarioEntity;
import pds.loop.adapters.jpa.repository.UsuarioJpaRepository;
import pds.loop.adapters.mappers.UsuarioMapper;
import pds.loop.domain.exceptions.EntidadNoEncontradaException;
import pds.loop.domain.model.usuario.Email;
import pds.loop.domain.model.usuario.Usuario;
import pds.loop.domain.model.usuario.UsuarioId;
import pds.loop.domain.ports.output.UsuarioRepository;

/**
 * ADAPTADOR DE SALIDA (Output Adapter) - Capa de Infraestructura / Persistencia
 * 
 * Su responsabilidad es aislar la lógica de negocio de los detalles técnicos de
 * la base de datos. Recibe las llamadas del Dominio y el repositorio JPA para
 * realizar las operaciones.
 */
@Repository
public class UsuarioRepositoryImpl implements UsuarioRepository {

	/*
	 * PROPIEDADES
	 */

	private UsuarioJpaRepository jpa;
	private UsuarioMapper mapper;

	/*
	 * CONSTRUCTOR
	 */
	public UsuarioRepositoryImpl(UsuarioJpaRepository jpa, UsuarioMapper mapper) {
		this.jpa = jpa;
		this.mapper = mapper;
	}

	/*
	 * METODOS
	 */

	@Override
	public void save(Usuario usuario) {
		// Guardar Bd
		jpa.save(mapper.toEntity(usuario));
	}

	@Override
	public Optional<Usuario> findById(UsuarioId id) {
		Optional<UsuarioEntity> usuario = jpa.findById(id.getId());
		return usuario.map(mapper::toModel);
	}

	@Override
	public Optional<Usuario> buscarPorEmail(Email email) {
		return jpa.findByEmail(email.value()).map(mapper::toModel);
	}

	@Override
	public List<Usuario> buscarTodos() {
		return jpa.findAll().stream().map(mapper::toModel).toList();
	}

	@Override
	public Usuario actualizar(Usuario usuario) {
		UsuarioEntity entity = jpa.findById(usuario.getId().getId())
				.orElseThrow(() -> new NoSuchElementException("Usuario no encontrado: " + usuario.getId().getId()));
		entity.setNombre(usuario.getNombre());

		return mapper.toModel(jpa.save(entity));
	}

	@Override
	public void eliminar(UsuarioId id) {
		if (!jpa.existsById(id.getId())) {
			throw new NoSuchElementException(EntidadNoEncontradaException.USUARIO_NO_ENCONTRADO + id.getId());
		}
		jpa.deleteById(id.getId());
	}
}
