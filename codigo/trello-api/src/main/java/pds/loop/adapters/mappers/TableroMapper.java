package pds.loop.adapters.mappers;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import pds.loop.adapters.jpa.entity.ColumnaTareasEntity;
import pds.loop.adapters.jpa.entity.EtiquetaEntity;
import pds.loop.adapters.jpa.entity.ItemChecklistEntity;
import pds.loop.adapters.jpa.entity.TableroEntity;
import pds.loop.adapters.jpa.entity.TareaChecklistEntity;
import pds.loop.adapters.jpa.entity.TareaEntity;
import pds.loop.adapters.jpa.entity.TareaSimpleEntity;
import pds.loop.domain.exceptions.ReglaNegocioViolacionException;
import pds.loop.domain.model.tablero.*;
import pds.loop.domain.ports.input.dto.ColumnaTareasDTO;
import pds.loop.domain.ports.input.dto.EtiquetaDTO;
import pds.loop.domain.ports.input.dto.ItemChecklistDTO;
import pds.loop.domain.ports.input.dto.TableroDTO;
import pds.loop.domain.ports.input.dto.TareaDTO;

/*	
 * 	TRANSFORMA DATOS ENTRE CAPAS 
 */
@Component
public class TableroMapper {
	/*
	 * Tablero es la raiz del agregado(Tablero->Columnas->Tareas->Etiquetas)
	 */

	private static final Logger log = LoggerFactory.getLogger(TableroMapper.class);

	/*
	 * TABLERO
	 */

	public Tablero toModel(TableroEntity entity) {
		if (entity == null)
			return null;

		try {
			List<ColumnaTareas> columnasModel = new ArrayList<>();
			if (entity.getColumnas() != null) {
				columnasModel = entity.getColumnas().stream().map(this::columnaToModel).toList();
			}

			List<Etiqueta> etiquetasModel = new ArrayList<>();
			if (entity.getEtiquetas() != null) {
				etiquetasModel = entity.getEtiquetas().stream().map(this::etiquetaToModel).toList();
			}

			// Recuperamos tablero
			return Tablero.reconstruir(new TableroId(entity.getIdTablero()), entity.getNombreTablero(), entity.getUrlTablero(),
					entity.getEmailCreador(), entity.getBloqueadoTablero(), columnasModel, etiquetasModel);

		} catch (Exception ex) {
			log.error("Error reconstruyendo el Tablero desde la entidad", ex);
			return null;
		}
	}

	public TableroEntity toEntity(Tablero tablero) {
		return new TableroEntity(tablero.getIdTablero() != null ? tablero.getIdTablero().getId() : null,
				tablero.getNombreTablero(), tablero.getUrlTablero(), tablero.getEmailCreador(),
				tablero.isBloqueadoTablero());
	}

	public TableroDTO toDto(Tablero tablero) {
		return new TableroDTO(tablero.getIdTablero() != null ? tablero.getIdTablero().getId() : null,
				tablero.getNombreTablero(), tablero.getUrlTablero(), tablero.getEmailCreador(),
				tablero.isBloqueadoTablero());
	}

	/*
	 * COLUMNA DE TAREAS
	 */

	public ColumnaTareas columnaToModel(ColumnaTareasEntity entity) {
		ColumnaTareas columna = new ColumnaTareas(new ColumnaTareasId(entity.getIdColumna()), entity.getNombre(),
				entity.getPosicionHorizontal(), entity.getTablero().getIdTablero(), entity.getLimiteTareas());
		columna.setColumnaOrigenPermitida(entity.getColumnaOrigenPermitida());
		for (TareaEntity tareaEntity : entity.getTareas()) {
			columna.addTarea(tareaToModel(tareaEntity));
		}
		return columna;
	}

	public ColumnaTareasEntity columnaToEntity(ColumnaTareas columna, TableroEntity tableroEntity) {
		ColumnaTareasEntity entity = new ColumnaTareasEntity(columna.getIdColumna().getId(), columna.getNombre(),
				columna.getPosicionHorizontal(), columna.getLimiteTareas(), tableroEntity);
		entity.setColumnaOrigenPermitida(columna.getColumnaOrigenPermitida());
		return entity;
	}

	public ColumnaTareasDTO columnaToDto(ColumnaTareas columna) {
		ColumnaTareasDTO dto = new ColumnaTareasDTO(
				columna.getIdColumna() != null ? columna.getIdColumna().getId() : null, columna.getNombre(),
				columna.getPosicionHorizontal(), columna.getTableroId(), columna.getLimiteTareas());
		
		dto.setColumnaOrigenPermitida(columna.getColumnaOrigenPermitida());
		if (columna.getTareas() != null) {
			dto.setTareas(columna.getTareas().stream().map(this::tareaToDto).toList());
		}

		return dto;
	}

	/*
	 * TAREAS
	 */

	public Tarea tareaToModel(TareaEntity entity) {
		Tarea tarea;

		switch (entity) {
			case TareaChecklistEntity chkEntity -> {
				TareaChecklist tareaChk = new TareaChecklist(new TareaId(entity.getIdTarea()), entity.getTitulo(),
						entity.isCompletada(), entity.getColumna().getIdColumna(), entity.getColorFondo());

				if (chkEntity.getItems() != null) {
					chkEntity.getItems().forEach(item -> tareaChk.addItem(itemToModel(item)));
				}
				tarea = tareaChk;
			}
			case TareaSimpleEntity smpEntity ->
				tarea = new TareaSimple(new TareaId(entity.getIdTarea()), entity.getTitulo(), smpEntity.getDescripcion(),
						entity.isCompletada(), entity.getColumna().getIdColumna(),
						entity.getColorFondo());

			default ->
				throw new ReglaNegocioViolacionException("Tipo de tarea no permitida");

		}

		if (entity.getEtiquetas() != null) {
			for (EtiquetaEntity etiquetaEntity : entity.getEtiquetas()) {
				tarea.addEtiqueta(etiquetaToModel(etiquetaEntity));
			}
		}

		return tarea;
	}

	public TareaEntity tareaToEntity(Tarea tarea, ColumnaTareasEntity columnaEntity) {
		TareaEntity entity;

		switch (tarea) {
			case TareaChecklist chk -> {
				TareaChecklistEntity chkEntity = new TareaChecklistEntity();
				if (chk.getItems() != null) {
					chk.getItems().forEach(item -> {
						ItemChecklistEntity itemEntity = new ItemChecklistEntity(
								item.getIdItem(), item.getContenido(), item.isCompletado(), chkEntity);
						chkEntity.getItems().add(itemEntity);
					});
				}
				entity = chkEntity;
			}
			case TareaSimple smp -> {
				TareaSimpleEntity smpEntity = new TareaSimpleEntity();
				smpEntity.setDescripcion(smp.getDescripcion());
				entity = smpEntity;
			}
			default ->
				throw new ReglaNegocioViolacionException("Tipo de tarea no permitida");

		}

		entity.setIdTarea(tarea.getIdTarea().getId());
		entity.setTitulo(tarea.getTitulo());

		entity.setCompletada(tarea.isCompletada());
		entity.setColumna(columnaEntity);
		entity.setColorFondo(tarea.getColorFondo());

		if (tarea.getEtiquetas() != null) {
			List<EtiquetaEntity> etiquetasEntity = tarea.getEtiquetas().stream().map(e -> {
				EtiquetaEntity etiquetaEntity = new EtiquetaEntity();
				etiquetaEntity.setIdEtiqueta(e.getIdEtiqueta().getId());
				return etiquetaEntity;
			}).toList();
			
			entity.setEtiquetas(etiquetasEntity);
		}

		return entity;
	}

	public TareaDTO tareaToDto(Tarea tarea) {
		List<ItemChecklistDTO> checklistDto = null;
		String descripcionOpcional = "";
		if (tarea instanceof TareaChecklist chk) {
			if (chk.getItems() != null) {
				checklistDto = chk.getItems().stream().map(this::itemToDto).toList();
			} else {
				checklistDto = new ArrayList<>(); // Checklist vacía
			}
		} else if (tarea instanceof TareaSimple smp) {
			descripcionOpcional = smp.getDescripcion();
		}

		return new TareaDTO(
				tarea.getIdTarea() != null ? tarea.getIdTarea().getId() : null, 
				tarea.getTitulo(),
				descripcionOpcional,
				tarea.isCompletada(), 
				tarea.getIdColumna(),
				tarea.getEtiquetas() != null ? tarea.getEtiquetas().stream().map(this::etiquetaToDto).toList() : new ArrayList<>(),
				(tarea instanceof TareaSimple) ? TipoTarea.SIMPLE.name() : TipoTarea.CHECKLIST.name(),
				tarea.getColorFondo(),
				checklistDto 
		);
	}

	/*
	 * ETIQUETAS
	 */

	public Etiqueta etiquetaToModel(EtiquetaEntity entity) {
		return new Etiqueta(new EtiquetaId(entity.getIdEtiqueta()), entity.getNombre(), entity.getColor());
	}

	public EtiquetaDTO etiquetaToDto(Etiqueta etiqueta) {
		return new EtiquetaDTO(etiqueta.getIdEtiqueta().getId(), etiqueta.getNombre(), etiqueta.getColor());
	}

	public EtiquetaEntity etiquetaToEntity(Etiqueta etiqueta, TableroEntity tableroEntity) {
		if (etiqueta == null) return null;
		return new EtiquetaEntity(
				etiqueta.getIdEtiqueta() != null ? etiqueta.getIdEtiqueta().getId() : null,
				etiqueta.getNombre(),
				etiqueta.getColor(),
				tableroEntity
		);
	}

	/*
	 * HELPERS DE CHECKLIST 
	 */
	public ItemChecklistDTO itemToDto(ItemChecklist item) {
		return new ItemChecklistDTO(item.getIdItem(), item.getContenido(), item.isCompletado());
	}

	public ItemChecklist itemToModel(ItemChecklistEntity entity) {
		return new ItemChecklist(entity.getIdItem(), entity.getContenido(), entity.isCompletado());
	}
}
