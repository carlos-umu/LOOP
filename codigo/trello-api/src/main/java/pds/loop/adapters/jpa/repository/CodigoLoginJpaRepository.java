package pds.loop.adapters.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pds.loop.adapters.jpa.entity.CodigoLoginEntity;

/**
 * Repositorio JPA
 * 
 * Esta interfaz proporciona los métodos estándar de persistencia (CRUD) .
 */
public interface CodigoLoginJpaRepository extends JpaRepository<CodigoLoginEntity, String> {
}