package pds.loop.adapters.jpa.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pds.loop.adapters.jpa.entity.UsuarioEntity;

/**
 * Repositorio JPA
 * 
 * Esta interfaz proporciona los métodos estándar de persistencia (CRUD) .
 */
@Repository
public interface UsuarioJpaRepository extends JpaRepository<UsuarioEntity, String> {
	Optional<UsuarioEntity> findByEmail(String value);
}
