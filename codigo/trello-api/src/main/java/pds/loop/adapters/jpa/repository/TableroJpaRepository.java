package pds.loop.adapters.jpa.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pds.loop.adapters.jpa.entity.TableroEntity;

/**
 * Repositorio JPA
 * 
 * Esta interfaz proporciona los métodos estándar de persistencia (CRUD) .
 */
@Repository
public interface TableroJpaRepository extends JpaRepository<TableroEntity, String> {
	List<TableroEntity> findByEmailCreador(String emailCreador);

	boolean existsByEmailCreadorAndNombreTablero(String emailCreador, String nombreTablero);

}
