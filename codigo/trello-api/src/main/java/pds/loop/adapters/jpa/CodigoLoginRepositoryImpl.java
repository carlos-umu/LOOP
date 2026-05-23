package pds.loop.adapters.jpa;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import pds.loop.adapters.jpa.entity.CodigoLoginEntity;
import pds.loop.adapters.jpa.repository.CodigoLoginJpaRepository;
import pds.loop.domain.model.usuario.CodigoLogin;
import pds.loop.domain.ports.output.CodigoLoginRepository;

/**
 * ADAPTADOR DE SALIDA (Output Adapter) - Capa de Infraestructura / Persistencia
 * 
 * Su responsabilidad es aislar la lógica de negocio de los detalles técnicos de
 * la base de datos. Recibe las llamadas del Dominio y el repositorio JPA para
 * realizar las operaciones.
 */
@Repository
public class CodigoLoginRepositoryImpl implements CodigoLoginRepository {

	/*
	 * PROPIEDADES
	 */
	private final CodigoLoginJpaRepository jpaRepository;

	/*
	 * CONSTRUCTOR
	 */
	public CodigoLoginRepositoryImpl(CodigoLoginJpaRepository jpaRepository) {
		this.jpaRepository = jpaRepository;
	}

	/*
	 * METODOS
	 */
	@Override
	public void guardarCodigo(String email, String codigo, LocalDateTime expiracion) {
		jpaRepository.save(new CodigoLoginEntity(email, codigo, expiracion));
	}

	@Override
	public Optional<CodigoLogin> obtenerCodigoPorEmail(String email) {
		return jpaRepository.findById(email)
				.map(entity -> new CodigoLogin(entity.getCodigo(), entity.getFechaExpiracion()));
	}

	@Override
	public void eliminarCodigo(String email) {
		jpaRepository.deleteById(email);
	}
}