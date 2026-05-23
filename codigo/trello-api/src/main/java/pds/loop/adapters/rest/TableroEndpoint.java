package pds.loop.adapters.rest;

import java.util.List;
import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import pds.loop.adapters.mappers.TableroMapper;
import pds.loop.domain.exceptions.*;
import pds.loop.domain.model.tablero.ColumnaTareas;
import pds.loop.domain.model.tablero.Etiqueta;
import pds.loop.domain.model.tablero.Tablero;
import pds.loop.domain.model.tablero.Tarea;
import pds.loop.domain.ports.input.TableroService;
import pds.loop.domain.ports.input.dto.ColumnaTareasDTO;
import pds.loop.domain.ports.input.dto.CrearTableroPlantillaDTO;
import pds.loop.domain.ports.input.dto.EtiquetaDTO;
import pds.loop.domain.ports.input.dto.TableroDTO;
import pds.loop.domain.ports.input.dto.TareaDTO;
import pds.loop.domain.ports.input.requests.columna.CrearColumnaTareasCommand;
import pds.loop.domain.ports.input.requests.columna.EditarColumnaTareasCommand;
import pds.loop.domain.ports.input.requests.columna.EliminarColumnaTareasCommand;
import pds.loop.domain.ports.input.requests.etiqueta.CrearEtiquetaCommand;
import pds.loop.domain.ports.input.requests.etiqueta.EditarEtiquetaCommand;
import pds.loop.domain.ports.input.requests.tablero.CrearTableroDesdePlantillaCommand;
import pds.loop.domain.ports.input.requests.tablero.EditarTableroCommand;
import pds.loop.domain.ports.input.requests.tablero.EliminarTableroCommand;
import pds.loop.domain.ports.input.requests.tarea.CrearTareaChecklistCommand;
import pds.loop.domain.ports.input.requests.tarea.CrearTareaSimpleCommand;
import pds.loop.domain.ports.input.requests.tarea.EditarTareaChecklistCommand;
import pds.loop.domain.ports.input.requests.tarea.EditarTareaSimpleCommand;
import pds.loop.domain.ports.input.requests.tarea.EliminarTareaCommand;

/*
 * ADAPTADOR DE ENTRADA, PUERTA DE ENTRADA AL BACKEND
 * EXPONE LOS ENDPOINTS A LA API Y RECIBE PETICIONES HTTP
 * SOLO DELEGA EN EL SERVICIO
 */
@RestController
@RequestMapping("/tablero")
public class TableroEndpoint {

	private static final Logger log = LoggerFactory.getLogger(TableroEndpoint.class);
	private final TableroService tableroService;
	private final TableroMapper tableroMapper;

	public TableroEndpoint(TableroService tableroService, TableroMapper tableroMapper) {
		this.tableroService = tableroService;
		this.tableroMapper = tableroMapper;
	}

	@ExceptionHandler(DomainException.class)
	public ResponseEntity<String> handleDomainException(DomainException ex) {
		log.warn("Violación de regla de negocio: {}", ex.getMessage());
		return ResponseEntity.badRequest().body(ex.getMessage());
	}

	@ExceptionHandler({EntidadNoEncontradaException.class, NoSuchElementException.class})
	public ResponseEntity<String> handleNotFound(Exception ex) {
		log.warn("Recurso no encontrado: {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
	}

	@ExceptionHandler({TableroBloqueadoException.class, ReglaNegocioViolacionException.class, IllegalStateException.class})
	public ResponseEntity<String> handleForbidden(Exception ex) {
		log.warn("Acción prohibida o estado inválido: {}", ex.getMessage());
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
	}
    
	@ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
	public ResponseEntity<String> handleValidationExceptions(org.springframework.web.bind.MethodArgumentNotValidException ex) {
	    log.warn("Error de validación en la petición: {}", ex.getMessage());
	    return ResponseEntity.badRequest().body("Campos obligatorios ausentes o inválidos");
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> handleGlobalError(Exception ex) {
		log.error("ERROR INTERNO NO CONTROLADO: ", ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error interno del servidor");
	}

	/*
	 * ==========================================
	 * METODOS TABLEROS
	 * ==========================================
	 */

	@GetMapping
	public ResponseEntity<List<TableroDTO>> getTableros() {
		log.info("Listando todos los tableros");
		List<Tablero> tableros = tableroService.obtenerTodosTableros();
		return ResponseEntity.ok(tableros.stream().map(tableroMapper::toDto).toList());
	}

	@GetMapping("/{idTablero}")
	public ResponseEntity<TableroDTO> getTableroPorId(@PathVariable String idTablero) {
		log.info("Obteniendo tablero por ID: {}", idTablero);
		Tablero tablero = tableroService.obtenerTableroPorId(idTablero);
		return ResponseEntity.ok(tableroMapper.toDto(tablero));
	}
	
	@GetMapping("/usuario/{email}")
	public ResponseEntity<List<TableroDTO>> getTablerosPorUsuario(@PathVariable String email) {
		log.info("Listando tableros para el usuario: {}", email);
		List<Tablero> tableros = tableroService.obtenerTablerosPorUsuario(email);
		return ResponseEntity.ok(tableros.stream().map(tableroMapper::toDto).toList());
	}
	
	@PostMapping
	public ResponseEntity<TableroDTO> createTableroDesdePlantilla(@Valid @RequestBody CrearTableroPlantillaDTO req) {
		if (log.isInfoEnabled()) {
		    log.info("Creando tablero '{}' desde plantilla: {}", req.nombreTablero(), req.nombreFichero());
		}
		CrearTableroDesdePlantillaCommand cmd = new CrearTableroDesdePlantillaCommand(
				req.nombreTablero(),
				req.emailUsuario(),
				req.nombreFichero()
		);
		Tablero nuevoTablero = tableroService.crearTableroDesdePlantilla(cmd);
		return ResponseEntity.ok(tableroMapper.toDto(nuevoTablero));
	}

	@PutMapping("/{idTablero}")
	public ResponseEntity<TableroDTO> updateTablero(@PathVariable String idTablero, @Valid @RequestBody TableroDTO tableroDto) {
		log.info("Editando tablero: {}", tableroDto.getNombreTablero());
		EditarTableroCommand cmd = new EditarTableroCommand(idTablero, tableroDto.getNombreTablero(), tableroDto.isBloqueadoTablero());
		Tablero updatedTablero = tableroService.editarTablero(cmd);
		return ResponseEntity.ok(tableroMapper.toDto(updatedTablero));
	}

	@DeleteMapping("/{idTablero}")
	public ResponseEntity<Void> eliminarTablero(@PathVariable String idTablero) {
		log.info("Eliminando tablero: {}", idTablero);
		tableroService.eliminarTablero(new EliminarTableroCommand(idTablero));
		return ResponseEntity.ok().build();
	}

	/*
	 * ==========================================
	 * METODOS COLUMNAS
	 * ==========================================
	 */
	 
	@GetMapping("/{tableroId}/columna")
	public ResponseEntity<List<ColumnaTareasDTO>> getColumnas(@PathVariable String tableroId) {
		log.info("Listando columnas del tablero: {}", tableroId);
		List<ColumnaTareas> columnas = tableroService.obtenerColumnasDeTablero(tableroId);
		return ResponseEntity.ok(columnas.stream().map(tableroMapper::columnaToDto).toList());
	}

	@PostMapping("/{tableroId}/columna")
	public ResponseEntity<ColumnaTareasDTO> crearColumna(@PathVariable String tableroId, @Valid @RequestBody ColumnaTareasDTO columnaDto) {
		log.info("Creando columna: {} en tablero: {}", columnaDto.getNombre(), tableroId);

		if (columnaDto.getIdColumna() != null) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
		}

		CrearColumnaTareasCommand cmd = new CrearColumnaTareasCommand(columnaDto.getNombre(),
				columnaDto.getPosicionHorizontal(), tableroId, columnaDto.getLimiteTareas());

		ColumnaTareas nuevaColumna = tableroService.crearColumnaEnTablero(tableroId, cmd);
		return ResponseEntity.ok(tableroMapper.columnaToDto(nuevaColumna));
	}

	@PutMapping("/{tableroId}/columna/{idColumna}")
	public ResponseEntity<ColumnaTareasDTO> updateColumna(@PathVariable String tableroId, @PathVariable String idColumna, @Valid @RequestBody ColumnaTareasDTO columnaDto) {
		log.info("Editando columna: {}", idColumna);
		EditarColumnaTareasCommand cmd = new EditarColumnaTareasCommand(idColumna, columnaDto.getNombre(),
				columnaDto.getPosicionHorizontal(), columnaDto.getLimiteTareas(), columnaDto.getColumnaOrigenPermitida());

		ColumnaTareas updatedColumna = tableroService.editarColumnaEnTablero(tableroId, cmd);
		return ResponseEntity.ok(tableroMapper.columnaToDto(updatedColumna));
	}

	@DeleteMapping("/{tableroId}/columna/{idColumna}")
	public ResponseEntity<Void> eliminarColumna(@PathVariable String tableroId, @PathVariable String idColumna) {
		log.info("Eliminando columna: {}", idColumna);
		tableroService.eliminarColumnaEnTablero(tableroId, new EliminarColumnaTareasCommand(idColumna));
		return ResponseEntity.ok().build();
	}

	@PutMapping("/{tableroId}/columna/{idColumna}/columnaDest/{nuevaPosicion}")
	public ResponseEntity<Void> moverColumna(@PathVariable String tableroId, @PathVariable String idColumna, @PathVariable int nuevaPosicion) {
		log.info("Moviendo columna {} a posición {}", idColumna, nuevaPosicion);
		tableroService.moverColumna(tableroId, idColumna, nuevaPosicion);
		return ResponseEntity.ok().build();
	}

	/*
	 * ==========================================
	 * METODOS TAREAS
	 * ==========================================
	 */
	 
	@GetMapping("/{tableroId}/columna/{columnaId}/tarea")
	public ResponseEntity<List<TareaDTO>> getTareas(@PathVariable String tableroId, @PathVariable String columnaId) {
		log.info("Listando tareas de la columna: {} en tablero: {}", columnaId, tableroId);
		List<Tarea> tareas = tableroService.obtenerTareasDeColumna(tableroId, columnaId);
		return ResponseEntity.ok(tareas.stream().map(tableroMapper::tareaToDto).toList());
	}

	@PostMapping("/{tableroId}/columna/{columnaId}/tarea")
	public ResponseEntity<TareaDTO> crearTarea(@PathVariable String tableroId, @PathVariable String columnaId, @Valid @RequestBody TareaDTO tareaDto) {
	    log.info("Creando tarea en columna: {}", columnaId);
	    if (tareaDto.getIdTarea() != null) {
	        throw new DomainException("La tarea nueva no debe traer ID");
	    }

        Tarea nuevaTarea;
        if ("CHECKLIST".equalsIgnoreCase(tareaDto.tipo())) {
            CrearTareaChecklistCommand cmd = new CrearTareaChecklistCommand(
                    tareaDto.getTitulo(),
                    tareaDto.colorFondo(),
                    tareaDto.getChecklist()
            );
            nuevaTarea = tableroService.crearTareaChecklist(tableroId, columnaId, cmd);
        } else {
            CrearTareaSimpleCommand cmd = new CrearTareaSimpleCommand(
                    tareaDto.getTitulo(),
                    tareaDto.getDescripcion(),
                    tareaDto.colorFondo()
            );
            nuevaTarea = tableroService.crearTareaSimple(tableroId, columnaId, cmd);
        }
        return ResponseEntity.ok(tableroMapper.tareaToDto(nuevaTarea));
	}

	@PutMapping("/{tableroId}/columna/{columnaId}/tarea/{tareaId}")
	public ResponseEntity<TareaDTO> editarTarea(@PathVariable String tableroId, @PathVariable String columnaId, @PathVariable String tareaId, @Valid @RequestBody TareaDTO tareaDto) {
		String tipoTarea = tareaDto.tipo(); 
	    log.info("Editando tarea {} de tipo {}", tareaId, tipoTarea);	    
	    Tarea tareaEditada;
	    if ("CHECKLIST".equalsIgnoreCase(tareaDto.tipo())) {
	    	EditarTareaChecklistCommand cmd = new EditarTareaChecklistCommand(
	    			tareaId, 
	                tareaDto.getTitulo(),
	                tareaDto.colorFondo(),
	                tareaDto.getChecklist() 
	    			);
	    	tareaEditada = tableroService.editarTareaChecklist(tableroId, columnaId, cmd);
	    } else {
	    	EditarTareaSimpleCommand cmd = new EditarTareaSimpleCommand(
	                tareaId, 
	                tareaDto.getTitulo(),
	                tareaDto.getDescripcion(), 
	                tareaDto.getCompletada(), 
	                tareaDto.colorFondo()
	    			);
	        tareaEditada = tableroService.editarTareaSimple(tableroId, columnaId, cmd);
	    }
	    return ResponseEntity.ok(tableroMapper.tareaToDto(tareaEditada));
	}

	@DeleteMapping("/{tableroId}/columna/{columnaId}/tarea/{tareaId}")
	public ResponseEntity<Void> eliminarTarea(@PathVariable String tableroId, @PathVariable String columnaId, @PathVariable String tareaId) {
		log.info("Eliminando tarea: {}", tareaId);
		tableroService.eliminarTareaEnColumna(tableroId, columnaId, tareaId, new EliminarTareaCommand(tareaId));
		return ResponseEntity.ok().build();
	}

	@PutMapping("/{tableroId}/columna/{columnaId}/tarea/{tareaId}/estado/{estado}")
	public ResponseEntity<Void> completarTarea(@PathVariable String tableroId, @PathVariable String columnaId, @PathVariable String tareaId, @PathVariable Boolean estado) {
		tableroService.cambiarEstadoTarea(tableroId, columnaId, tareaId, estado);
		return ResponseEntity.ok().build();
	}
	@PutMapping("/{idTablero}/columna/{idColOrigen}/tarea/{idTarea}/columnaDest/{idColDestino}")
	public ResponseEntity<Void> moverTarea(@PathVariable String idTablero, @PathVariable String idColOrigen, @PathVariable String idTarea, @PathVariable String idColDestino) {
		log.info("Moviendo tarea {} a columna {}", idTarea, idColDestino);
		tableroService.moverTareaEntreColumnas(idTablero, idColOrigen, idTarea, idColDestino);
		return ResponseEntity.ok().build();
	}

	/*
	 * ==========================================
	 * METODOS ETIQUETAS-TABLEROS
	 * ==========================================
	 */

	@GetMapping("/{tableroId}/etiqueta")
	public ResponseEntity<List<EtiquetaDTO>> listarEtiquetasDeTablero(@PathVariable String tableroId) {
			List<Etiqueta> etiquetas = tableroService.obtenerEtiquetasDeTablero(tableroId);
			List<EtiquetaDTO> etiquetasDTO = etiquetas.stream().map(tableroMapper::etiquetaToDto).toList();
			return ResponseEntity.ok(etiquetasDTO);
	}

	@PostMapping("/{tableroId}/etiqueta")
	public ResponseEntity<EtiquetaDTO> crearEtiqueta(@PathVariable String tableroId, @Valid @RequestBody CrearEtiquetaCommand cmd) {
		Etiqueta etiqueta = tableroService.crearEtiquetaEnTablero(tableroId, cmd);
		return ResponseEntity.ok(tableroMapper.etiquetaToDto(etiqueta));
	}

	@PutMapping("/{tableroId}/etiqueta/{idEtiqueta}")
	public ResponseEntity<EtiquetaDTO> editarEtiqueta(@PathVariable String tableroId, @Valid @RequestBody EditarEtiquetaCommand cmd) {
		Etiqueta etiqueta = tableroService.editarEtiquetaEnTablero(tableroId, cmd);
		return ResponseEntity.ok(tableroMapper.etiquetaToDto(etiqueta));
	}

	@DeleteMapping("/{tableroId}/etiqueta/{idEtiqueta}")
	public ResponseEntity<Void> eliminarEtiqueta(@PathVariable String tableroId, @PathVariable String idEtiqueta) {
		tableroService.eliminarEtiquetaDeTablero(tableroId, idEtiqueta);
		return ResponseEntity.ok().build();
	}
	
	/*
	 * ==========================================
	 * METODOS ETIQUETAS-TAREAS
	 * ==========================================
	 */

	@GetMapping("/{tableroId}/columna/{columnaId}/tarea/{tareaId}/etiqueta")
	public ResponseEntity<List<EtiquetaDTO>> listarEtiquetasDeTarea(@PathVariable String tableroId, @PathVariable String columnaId, @PathVariable String tareaId) {
		List<Etiqueta> etiquetas = tableroService.obtenerEtiquetasDeTarea(tableroId, columnaId, tareaId);
		List<EtiquetaDTO> etiquetasDTO = etiquetas.stream().map(tableroMapper::etiquetaToDto).toList();
		return ResponseEntity.ok(etiquetasDTO);

	}

	@PostMapping("/{tableroId}/columna/{columnaId}/tarea/{tareaId}/etiqueta/{idEtiqueta}")
	public ResponseEntity<TareaDTO> asignarEtiqueta(@PathVariable String tableroId, @PathVariable String columnaId, @PathVariable String tareaId, @PathVariable String idEtiqueta) {
		Tarea tarea = tableroService.asignarEtiquetaATarea(tableroId, columnaId, tareaId, idEtiqueta);
		return ResponseEntity.ok(tableroMapper.tareaToDto(tarea));
	}

	@DeleteMapping("/{tableroId}/columna/{columnaId}/tarea/{tareaId}/etiqueta/{idEtiqueta}")
	public ResponseEntity<TareaDTO> quitarEtiqueta(@PathVariable String tableroId, @PathVariable String columnaId, @PathVariable String tareaId, @PathVariable String idEtiqueta) {
		Tarea tarea = tableroService.quitarEtiquetaDeTarea(tableroId, columnaId, tareaId, idEtiqueta);
		return ResponseEntity.ok(tableroMapper.tareaToDto(tarea));
	}
}