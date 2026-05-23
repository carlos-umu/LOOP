package pds.loop.adapters.jpa;

import static pds.loop.domain.exceptions.EntidadNoEncontradaException.COLUMNA_NO_ENCONTRADA;
import static pds.loop.domain.exceptions.EntidadNoEncontradaException.ETIQ_NO_ENCONTRADA;
import static pds.loop.domain.exceptions.EntidadNoEncontradaException.TABLERO_NO_ENCONTRADO;
import static pds.loop.domain.exceptions.EntidadNoEncontradaException.TAREA_NO_ENCONTRADA;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaUpdate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import pds.loop.adapters.jpa.entity.ColumnaTareasEntity;
import pds.loop.adapters.jpa.entity.EtiquetaEntity;
import pds.loop.adapters.jpa.entity.ItemChecklistEntity;
import pds.loop.adapters.jpa.entity.TableroEntity;
import pds.loop.adapters.jpa.entity.TareaChecklistEntity;
import pds.loop.adapters.jpa.entity.TareaEntity;
import pds.loop.adapters.jpa.entity.TareaSimpleEntity;
import pds.loop.adapters.jpa.repository.TableroJpaRepository;
import pds.loop.adapters.mappers.TableroMapper;
import pds.loop.domain.exceptions.EntidadNoEncontradaException;
import pds.loop.domain.exceptions.ReglaNegocioViolacionException;
import pds.loop.domain.model.tablero.ColumnaTareas;
import pds.loop.domain.model.tablero.Etiqueta;
import pds.loop.domain.model.tablero.ItemChecklist;
import pds.loop.domain.model.tablero.Tablero;
import pds.loop.domain.model.tablero.Tarea;
import pds.loop.domain.model.tablero.TareaChecklist;
import pds.loop.domain.model.tablero.TareaSimple;
import pds.loop.domain.ports.output.TableroRepository;

/**
 * ADAPTADOR DE SALIDA (Output Adapter) - Capa de Infraestructura / Persistencia
 * 
 * Un único repositorio por agregado raíz Tablero. Su responsabilidad es aislar
 * la lógica de negocio de los detalles técnicos de la base de datos. Recibe las
 * llamadas del Dominio y el repositorio JPA para realizar las operaciones.
 */
@Repository
public class TableroRepositoryImpl implements TableroRepository {

	/*
	 * PROPIEDADES
	 */
	@PersistenceContext
	private EntityManager entityManager;
	private TableroJpaRepository jpa;
	private TableroMapper mapper;
	private static final Logger logger = LoggerFactory.getLogger(TableroRepositoryImpl.class);

	/*
	 * CONSTRUCTOR
	 */
	public TableroRepositoryImpl(TableroJpaRepository jpa, TableroMapper mapper) {
		this.jpa = jpa;
		this.mapper = mapper;
	}

	/*
	 * METODOS TABLEROS
	 */

	@Override
	public List<Tablero> obtenerTodosTableros() {
		logger.info("Solicitando todos los tableros de la base de datos.");
		List<Tablero> tableros = jpa.findAll().stream().map(mapper::toModel).toList();
		logger.info("Se encontraron {} tableros.", tableros.size());
		return tableros;
	}

	@Override
	public Tablero crearNuevoTablero(Tablero tablero) {
		logger.info("Intentando crear un nuevo tablero con nombre '{}' para el usuario '{}'.",
				tablero.getNombreTablero(), tablero.getEmailCreador());
		String nuevoId = UUID.randomUUID().toString();
		jpa.flush();
		if (jpa.existsById(nuevoId)
				|| jpa.existsByEmailCreadorAndNombreTablero(tablero.getEmailCreador(), tablero.getNombreTablero())) {
			logger.warn("Violación de regla de negocio: El usuario '{}' ya tiene un tablero con el nombre '{}'.",
					tablero.getEmailCreador(), tablero.getNombreTablero());
			throw new ReglaNegocioViolacionException("Ya existe un tablero tuyo con ese nombre");
		}

		TableroEntity entity = new TableroEntity(nuevoId, tablero.getNombreTablero(), tablero.getUrlTablero(),
				tablero.getEmailCreador(), false);

		tablero.getColumnas().forEach(columna -> {
			ColumnaTareasEntity columnaEntity = mapper.columnaToEntity(columna, entity);
			entity.getColumnas().add(columnaEntity);
		});
		TableroEntity savedEntity = jpa.save(entity);
		logger.info("Tablero creado con éxito con ID '{}'.", savedEntity.getIdTablero());
		return mapper.toModel(savedEntity);
	}

	@Override
	public Optional<Tablero> obtenerTableroPorId(String id) {
		logger.info("Buscando tablero con ID: {}", id);
		Optional<Tablero> tablero = jpa.findById(id).map(mapper::toModel);
		if (tablero.isPresent()) {
			logger.info("Tablero encontrado con ID: {}", id);
		} else {
			logger.warn("No se encontró ningún tablero con ID: {}", id);
		}
		return tablero;
	}

	@Override
	public Tablero editarTablero(Tablero tablero) {
		logger.info("Editando tablero con ID: {}", tablero.getIdTablero().getId());
		TableroEntity entity = buscarTableroEntity(tablero.getIdTablero().getId());

		entity.setNombreTablero(tablero.getNombreTablero());
		entity.setBloqueadoTablero(tablero.isBloqueadoTablero());

		for (ColumnaTareas colModel : tablero.getColumnas()) {
			entity.getColumnas().stream().filter(cE -> cE.getIdColumna().equals(colModel.getIdColumna().getId()))
					.findFirst().ifPresent(colEntity -> {

						colEntity.getTareas().removeIf(tE -> colModel.getTareas().stream()
								.noneMatch(tM -> tM.getIdTarea().getId().equals(tE.getIdTarea())));

						for (Tarea tM : colModel.getTareas()) {
							colEntity.getTareas().stream().filter(tE -> tE.getIdTarea().equals(tM.getIdTarea().getId()))
									.findFirst().ifPresentOrElse(tE -> {
										tE.setTitulo(tM.getTitulo());
										tE.setCompletada(tM.isCompletada());
										tE.setColorFondo(tM.getColorFondo());
									}, () -> {
										colEntity.getTareas().add(mapper.tareaToEntity(tM, colEntity));
									});
						}
					});
		}
		jpa.flush();

		TableroEntity savedEntity = jpa.save(entity);
		logger.info("Tablero con ID '{}' editado y guardado correctamente.", savedEntity.getIdTablero());
		return mapper.toModel(savedEntity);
	}

	@Override
	public void eliminarTablero(String id) {
		logger.info("Intentando eliminar tablero con ID: {}", id);
		if (!jpa.existsById(id)) {
			logger.error(TABLERO_NO_ENCONTRADO + id);
			throw new EntidadNoEncontradaException(TABLERO_NO_ENCONTRADO + id);
		}
		jpa.deleteById(id);
		logger.info("Tablero con ID '{}' eliminado correctamente.", id);
	}

	@Override
	public List<Tablero> obtenerTablerosPorEmailCreador(String email) {
		logger.info("Buscando tableros para el creador con email: {}", email);
		List<Tablero> tableros = jpa.findByEmailCreador(email).stream().map(mapper::toModel).toList();
		logger.info("Se encontraron {} tableros para el email '{}'.", tableros.size(), email);
		return tableros;
	}

	/*
	 * METODOS COLUMNAS
	 */

	@Override
	public List<ColumnaTareas> obtenerColumnasDeTablero(String tableroId) {
		logger.info("Obteniendo columnas para el tablero con ID: {}", tableroId);
		TableroEntity entity = buscarTableroEntity(tableroId);

		return entity.getColumnas().stream().map(mapper::columnaToModel).toList();
	}

	@Override
	@Transactional
	public ColumnaTareas guardarColumna(String tableroId, ColumnaTareas columna) {
		logger.info("Guardando nueva columna '{}' en tablero '{}'.", columna.getNombre(), tableroId);
		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		ColumnaTareasEntity columnaEntity = mapper.columnaToEntity(columna, tableroEntity);
		tableroEntity.getColumnas().add(columnaEntity);

		TableroEntity guardado = jpa.save(tableroEntity);
		logger.info("Columna '{}' guardada con éxito en tablero '{}'.", columna.getNombre(), tableroId);

		return guardado.getColumnas().stream().filter(c -> c.getIdColumna().equals(columna.getIdColumna().getId()))
				.map(mapper::columnaToModel).findFirst().orElseThrow();
	}

	@Override
	@Transactional
	public ColumnaTareas editarColumna(String tableroId, ColumnaTareas columna) {
		logger.info("Editando columna con ID '{}' en tablero '{}'.", columna.getIdColumna().getId(), tableroId);
		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		ColumnaTareasEntity columnaEntity = buscarColumnaEnTablero(tableroEntity, columna.getIdColumna().getId());

		columnaEntity.setNombre(columna.getNombre());
		columnaEntity.setPosicionHorizontal(columna.getPosicionHorizontal());
		columnaEntity.setLimiteTareas(columna.getLimiteTareas());
		columnaEntity.setColumnaOrigenPermitida(columna.getColumnaOrigenPermitida());

		jpa.save(tableroEntity);
		logger.info("Columna con ID '{}' editada correctamente.", columna.getIdColumna().getId());

		return mapper.columnaToModel(columnaEntity);
	}

	@Override
	@Transactional
	public void eliminarColumna(String tableroId, String idColumna) {
		logger.info("Eliminando columna con ID '{}' del tablero '{}'.", idColumna, tableroId);
		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		boolean eliminada = tableroEntity.getColumnas().removeIf(c -> c.getIdColumna().equals(idColumna));

		if (!eliminada) {
			logger.warn("No se pudo eliminar la columna con ID '{}' porque no se encontró en el tablero '{}'.",
					idColumna, tableroId);
			throw new EntidadNoEncontradaException(COLUMNA_NO_ENCONTRADA + idColumna);
		}

		jpa.save(tableroEntity);
		logger.info("Columna con ID '{}' eliminada correctamente del tablero '{}'.", idColumna, tableroId);
	}

	@Override
	@Transactional
	public void actualizarOrdenColumnas(Tablero tablero) {
		logger.info("Actualizando orden de columnas para el tablero ID: {}", tablero.getIdTablero().getId());
		TableroEntity entity = buscarTableroEntity(tablero.getIdTablero().getId());

		int pos = 0;
		for (ColumnaTareas colModel : tablero.getColumnas()) {

			for (ColumnaTareasEntity colEntity : entity.getColumnas()) {
				if (colEntity.getIdColumna().equals(colModel.getIdColumna().getId())) {
					colEntity.setPosicionHorizontal(pos);
				}
			}
			pos++;
		}

		jpa.saveAndFlush(entity);
		logger.info("Orden de columnas para el tablero ID '{}' actualizado.", tablero.getIdTablero().getId());
	}

	/*
	 * METODOS TAREAS
	 */

	@Override
	public List<Tarea> obtenerTareasDeColumna(String tableroId, String columnaId) {
		logger.info("Obteniendo tareas de la columna '{}' en el tablero '{}'.", columnaId, tableroId);
		TableroEntity tablero = buscarTableroEntity(tableroId);

		ColumnaTareasEntity columnaEntity = buscarColumnaEnTablero(tablero, columnaId);

		return columnaEntity.getTareas().stream().map(mapper::tareaToModel).toList();
	}

	@Override
	@Transactional
	public Tarea guardarTarea(String tableroId, String columnaId, Tarea tarea) {
		logger.info("Guardando nueva tarea '{}' en columna '{}' del tablero '{}'.", tarea.getTitulo(), columnaId,
				tableroId);
		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		ColumnaTareasEntity columnaEntity = buscarColumnaEnTablero(tableroEntity, columnaId);

		TareaEntity tareaEntity = mapper.tareaToEntity(tarea, columnaEntity);
		columnaEntity.getTareas().add(tareaEntity);

		jpa.save(tableroEntity);
		logger.info("Tarea '{}' guardada con éxito con ID '{}'.", tareaEntity.getTitulo(), tareaEntity.getIdTarea());

		return mapper.tareaToModel(tareaEntity);
	}

	@Override
	@Transactional
	public Tarea editarTarea(String tableroId, String columnaId, Tarea tarea) {
		logger.info("Editando tarea con ID '{}' en columna '{}' del tablero '{}'.", tarea.getIdTarea().getId(),
				columnaId, tableroId);
		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		ColumnaTareasEntity columnaEntity = buscarColumnaEnTablero(tableroEntity, columnaId);

		TareaEntity tareaEntity = buscarTareaEnColumna(columnaEntity, tarea.getIdTarea().getId());

		tareaEntity.setTitulo(tarea.getTitulo());
		tareaEntity.setCompletada(tarea.isCompletada());
		tareaEntity.setColorFondo(tarea.getColorFondo());

		List<EtiquetaEntity> nuevasEtiquetas = tarea.getEtiquetas().stream()
				.map(e -> entityManager.getReference(EtiquetaEntity.class, e.getIdEtiqueta().getId())).toList();
		tareaEntity.getEtiquetas().clear();
		tareaEntity.getEtiquetas().addAll(nuevasEtiquetas);

		switch (tarea) {
		case TareaChecklist chkModel when tareaEntity instanceof TareaChecklistEntity chkEntity ->
			sincronizarItemsChecklist(chkModel, chkEntity);

		case TareaSimple smpModel when tareaEntity instanceof TareaSimpleEntity smpEntity ->
			smpEntity.setDescripcion(smpModel.getDescripcion());

		default -> {
			logger.error("El tipo de tarea del modelo ({}) no coincide con el de la entidad ({})",
					tarea.getClass().getSimpleName(), tareaEntity.getClass().getSimpleName());
			throw new ReglaNegocioViolacionException("El tipo de tarea no coincide con la entidad persistida.");
		}
		}

		jpa.saveAndFlush(tableroEntity);

		String nuevaColumnaId = tarea.getIdColumna();
		if (nuevaColumnaId != null && !columnaId.equals(nuevaColumnaId)) {
			logger.info("El dominio decidió mover la tarea de la columna '{}' a '{}'. Aplicando movimiento...",
					columnaId, nuevaColumnaId);

			this.moverTareaDeColumna(tableroId, columnaId, tarea.getIdTarea().getId(), nuevaColumnaId);
		}

		logger.info("Tarea con ID '{}' editada correctamente.", tarea.getIdTarea().getId());

		return mapper.tareaToModel(tareaEntity);
	}

	@Override
	@Transactional
	public void eliminarTarea(String tableroId, String columnaId, String idTarea) {
		logger.info("Eliminando tarea con ID '{}' de la columna '{}' en el tablero '{}'.", idTarea, columnaId,
				tableroId);
		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		ColumnaTareasEntity columnaEntity = buscarColumnaEnTablero(tableroEntity, columnaId);

		boolean eliminada = columnaEntity.getTareas().removeIf(t -> t.getIdTarea().equals(idTarea));

		if (!eliminada) {
			logger.warn("No se pudo eliminar la tarea con ID '{}' porque no se encontró.", idTarea);
			throw new EntidadNoEncontradaException(TAREA_NO_ENCONTRADA + idTarea);
		}

		jpa.save(tableroEntity);
		logger.info("Tarea con ID '{}' eliminada correctamente.", idTarea);
	}

	@Override
	@Transactional
	public void moverTareaAFinalizadas(String tableroId, String tareaId) {
		logger.info("Moviendo tarea ID '{}' a la columna 'Finalizadas' en el tablero ID '{}'.", tareaId, tableroId);
		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		ColumnaTareasEntity finalizadas = tableroEntity.getColumnas().stream()
				.filter(c -> c.getNombre() != null && c.getNombre().trim().equalsIgnoreCase("Finalizadas")).findFirst()
				.orElseThrow(() -> new EntidadNoEncontradaException("No existe columna Finalizadas."));

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaUpdate<TareaEntity> update = cb.createCriteriaUpdate(TareaEntity.class);
		Root<TareaEntity> root = update.from(TareaEntity.class);

		update.set("completada", true);
		update.set("columna", finalizadas);
		ejecutarActualizacionTarea(tareaId, cb, update, root);
		logger.info("Tarea ID '{}' movida a 'Finalizadas' correctamente.", tareaId);
	}

	@Override
	@Transactional
	public void moverTareaDeColumna(String tableroId, String idColOrigen, String idTarea, String idColDestino) {
		logger.info("Moviendo tarea ID '{}' de columna '{}' a columna '{}' en el tablero ID '{}'.", idTarea,
				idColOrigen, idColDestino, tableroId);
		TableroEntity tablero = buscarTableroEntity(tableroId);

		ColumnaTareasEntity colDestino = buscarColumnaEnTablero(tablero, idColDestino);

		boolean esFinalizada = colDestino.getNombre().equalsIgnoreCase("Finalizadas");

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();
		CriteriaUpdate<TareaEntity> update = cb.createCriteriaUpdate(TareaEntity.class);
		Root<TareaEntity> root = update.from(TareaEntity.class);

		update.set("columna", colDestino);
		update.set("completada", esFinalizada);
		ejecutarActualizacionTarea(idTarea, cb, update, root);
		logger.info("Tarea ID '{}' movida de columna '{}' a '{}' correctamente.", idTarea, idColOrigen, idColDestino);
	}

	// Metodo auxiliar
	private void ejecutarActualizacionTarea(String idTarea, CriteriaBuilder cb, CriteriaUpdate<TareaEntity> update,
			Root<TareaEntity> root) {
		logger.debug("Ejecutando CriteriaUpdate para la tarea ID: {}", idTarea);
		update.where(cb.equal(root.get("idTarea"), idTarea));

		int filasActualizadas = entityManager.createQuery(update).executeUpdate();

		if (filasActualizadas == 0) {
			logger.error("No se pudo actualizar la tarea con ID '{}' porque no se encontró en la BD.", idTarea);
			throw new EntidadNoEncontradaException("Tarea no encontrada en la BD: " + idTarea);
		}

		entityManager.flush();
		entityManager.clear();
	}

	/*
	 * METODOS ETIQUETAS-TABLERO
	 */

	@Override
	@Transactional
	public Etiqueta crearEtiquetaEnTablero(String tableroId, Etiqueta etiqueta) {
		logger.info("Creando etiqueta '{}' en tablero ID '{}'.", etiqueta.getNombre(), tableroId);
		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		EtiquetaEntity etiquetaEntity = mapper.etiquetaToEntity(etiqueta, tableroEntity);

		tableroEntity.getEtiquetas().add(etiquetaEntity);
		jpa.save(tableroEntity);
		logger.info("Etiqueta '{}' creada con ID '{}' en tablero ID '{}'.", etiquetaEntity.getNombre(),
				etiquetaEntity.getIdEtiqueta(), tableroId);

		return mapper.etiquetaToModel(etiquetaEntity);
	}

	@Override
	@Transactional
	public Etiqueta editarEtiquetaEnTablero(String tableroId, Etiqueta etiqueta) {
		logger.info("Editando etiqueta ID '{}' en tablero ID '{}'.", etiqueta.getIdEtiqueta().getId(), tableroId);
		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		EtiquetaEntity etiquetaEntity = buscarEtiquetaEnTablero(tableroEntity, etiqueta.getIdEtiqueta().getId());

		// Campos modificables
		etiquetaEntity.setNombre(etiqueta.getNombre());
		etiquetaEntity.setColor(etiqueta.getColor());

		jpa.save(tableroEntity);
		logger.info("Etiqueta ID '{}' editada correctamente.", etiqueta.getIdEtiqueta().getId());
		return mapper.etiquetaToModel(etiquetaEntity);
	}

	@Override
	@Transactional
	public void eliminarEtiquetaDeTablero(String tableroId, String idEtiqueta) {
		logger.info("Eliminando etiqueta ID '{}' del tablero ID '{}'.", idEtiqueta, tableroId);
		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		for (ColumnaTareasEntity columna : tableroEntity.getColumnas()) {
			for (TareaEntity tarea : columna.getTareas()) {
				tarea.getEtiquetas().removeIf(e -> e.getIdEtiqueta().equals(idEtiqueta));
			}
		}

		boolean eliminada = tableroEntity.getEtiquetas().removeIf(e -> e.getIdEtiqueta().equals(idEtiqueta));

		if (!eliminada) {
			logger.warn("No se pudo eliminar la etiqueta ID '{}' porque no se encontró en el tablero.", idEtiqueta);
			throw new EntidadNoEncontradaException(ETIQ_NO_ENCONTRADA + idEtiqueta);
		}

		jpa.save(tableroEntity);
		logger.info("Etiqueta ID '{}' eliminada correctamente.", idEtiqueta);
	}

	/*
	 * METODOS ETIQUETAS-TAREAS
	 */

	@Override
	@Transactional
	public Tarea asignarEtiquetaATarea(String tableroId, String columnaId, String tareaId, String idEtiqueta) {
		logger.info("Asignando etiqueta ID '{}' a tarea ID '{}'.", idEtiqueta, tareaId);
		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		EtiquetaEntity etiquetaEntity = buscarEtiquetaEnTablero(tableroEntity, idEtiqueta);

		ColumnaTareasEntity columnaEntity = buscarColumnaEnTablero(tableroEntity, columnaId);

		TareaEntity tareaEntity = buscarTareaEnColumna(columnaEntity, tareaId);

		if (!tareaEntity.getEtiquetas().contains(etiquetaEntity)) {
			tareaEntity.getEtiquetas().add(etiquetaEntity);
		}

		jpa.save(tableroEntity);
		logger.info("Etiqueta ID '{}' asignada a tarea ID '{}' correctamente.", idEtiqueta, tareaId);
		return mapper.tareaToModel(tareaEntity);
	}

	@Override
	@Transactional
	public Tarea quitarEtiquetaDeTarea(String tableroId, String columnaId, String tareaId, String idEtiqueta) {
		logger.info("Quitando etiqueta ID '{}' de la tarea ID '{}'.", idEtiqueta, tareaId);

		TableroEntity tableroEntity = buscarTableroEntity(tableroId);

		ColumnaTareasEntity columnaEntity = buscarColumnaEnTablero(tableroEntity, columnaId);

		TareaEntity tareaEntity = buscarTareaEnColumna(columnaEntity, tareaId);

		boolean quitada = tareaEntity.getEtiquetas().removeIf(e -> e.getIdEtiqueta().equals(idEtiqueta));

		if (!quitada) {
			logger.warn("No se pudo quitar la etiqueta ID '{}' de la tarea ID '{}' porque no estaba asignada.",
					idEtiqueta, tareaId);
			throw new EntidadNoEncontradaException("La tarea no tiene esa etiqueta: " + idEtiqueta);
		}

		jpa.save(tableroEntity);
		logger.info("Etiqueta ID '{}' quitada de la tarea ID '{}' correctamente.", idEtiqueta, tareaId);
		return mapper.tareaToModel(tareaEntity);
	}

	/*
	 * METODOS AUXILIARES
	 */
	private void sincronizarItemsChecklist(TareaChecklist model, TareaChecklistEntity entity) {
		logger.debug("Sincronizando items de checklist para la tarea '{}'", entity.getTitulo());
		entity.getItems()
				.removeIf(ent -> model.getItems().stream().noneMatch(m -> m.getIdItem().equals(ent.getIdItem())));

		for (ItemChecklist m : model.getItems()) {
			entity.getItems().stream().filter(ent -> ent.getIdItem().equals(m.getIdItem())).findFirst()
					.ifPresentOrElse(ent -> {
						ent.setContenido(m.getContenido());
						ent.setCompletado(m.isCompletado());
					}, () -> {
						entity.addItem(
								new ItemChecklistEntity(m.getIdItem(), m.getContenido(), m.isCompletado(), entity));
					});
		}
	}

	private TableroEntity buscarTableroEntity(String id) {
		return jpa.findById(id).orElseThrow(() -> new EntidadNoEncontradaException(TABLERO_NO_ENCONTRADO + id));
	}

	private ColumnaTareasEntity buscarColumnaEnTablero(TableroEntity tablero, String columnaId) {
		return tablero.getColumnas().stream().filter(c -> c.getIdColumna().equals(columnaId)).findFirst()
				.orElseThrow(() -> new EntidadNoEncontradaException(COLUMNA_NO_ENCONTRADA + columnaId));
	}

	private TareaEntity buscarTareaEnColumna(ColumnaTareasEntity columna, String tareaId) {
		return columna.getTareas().stream().filter(t -> t.getIdTarea().equals(tareaId)).findFirst()
				.orElseThrow(() -> new EntidadNoEncontradaException(TAREA_NO_ENCONTRADA + tareaId));
	}

	private EtiquetaEntity buscarEtiquetaEnTablero(TableroEntity tablero, String etiquetaId) {
		return tablero.getEtiquetas().stream().filter(e -> e.getIdEtiqueta().equals(etiquetaId)).findFirst()
				.orElseThrow(() -> new EntidadNoEncontradaException(ETIQ_NO_ENCONTRADA + etiquetaId));
	}
}
