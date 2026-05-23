package pds.loop.application;

import static pds.loop.domain.exceptions.EntidadNoEncontradaException.TABLERO_NO_ENCONTRADO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import pds.loop.domain.exceptions.AtributoDuplicadoException;
import pds.loop.domain.exceptions.EntidadNoEncontradaException;
import pds.loop.domain.model.plantilla.ColumnaPlantilla;
import pds.loop.domain.model.plantilla.PlantillaTablero;
import pds.loop.domain.model.tablero.ColumnaTareas;
import pds.loop.domain.model.tablero.ColumnaTareasId;
import pds.loop.domain.model.tablero.Etiqueta;
import pds.loop.domain.model.tablero.Tablero;
import pds.loop.domain.model.tablero.Tarea;
import pds.loop.domain.model.tablero.TareaId;
import pds.loop.domain.model.usuario.Email;
import pds.loop.domain.ports.input.TableroService;
import pds.loop.domain.ports.input.requests.columna.CrearColumnaTareasCommand;
import pds.loop.domain.ports.input.requests.columna.EditarColumnaTareasCommand;
import pds.loop.domain.ports.input.requests.columna.EliminarColumnaTareasCommand;
import pds.loop.domain.ports.input.requests.etiqueta.CrearEtiquetaCommand;
import pds.loop.domain.ports.input.requests.etiqueta.EditarEtiquetaCommand;
import pds.loop.domain.ports.input.requests.tablero.CrearTableroCommand;
import pds.loop.domain.ports.input.requests.tablero.CrearTableroDesdePlantillaCommand;
import pds.loop.domain.ports.input.requests.tablero.EditarTableroCommand;
import pds.loop.domain.ports.input.requests.tablero.EliminarTableroCommand;
import pds.loop.domain.ports.input.requests.tarea.CrearTareaChecklistCommand;
import pds.loop.domain.ports.input.requests.tarea.CrearTareaSimpleCommand;
import pds.loop.domain.ports.input.requests.tarea.EditarTareaChecklistCommand;
import pds.loop.domain.ports.input.requests.tarea.EditarTareaSimpleCommand;
import pds.loop.domain.ports.input.requests.tarea.EliminarTareaCommand;
import pds.loop.domain.ports.output.PlantillaRepository;
import pds.loop.domain.ports.output.TableroRepository;
import pds.loop.domain.ports.output.UsuarioRepository;

/*	
 * 	CASOS DE USO
 * 	CONTIENE LOGICA SENCILLA Y COORDINA FLUJOS
 *  ORQUESTA LAS LLAMADAS AL REPOSITORIO
 */
@Service
public class TableroServiceImpl implements TableroService {
	private static final Logger log = LoggerFactory.getLogger(TableroServiceImpl.class);
	/*
	 * PROPIEDADES
	 */

	private final TableroRepository tablerosRepository;
	private final UsuarioRepository usuarioRepository;
	private final PlantillaRepository plantillaRepository;

	public TableroServiceImpl(TableroRepository tablerosRepository, UsuarioRepository usuarioRepository,
			PlantillaRepository plantillaRepository) {
		this.tablerosRepository = tablerosRepository;
		this.usuarioRepository = usuarioRepository;
		this.plantillaRepository = plantillaRepository;
	}

	/*
	 * METODOS TABLEROS
	 */

	public List<Tablero> obtenerTodosTableros() {
		return tablerosRepository.obtenerTodosTableros();
	}

	@Override
	public Tablero obtenerTableroPorId(String idTablero) {
		return getTablero(idTablero);
	}

	@Override
	public List<Tablero> obtenerTablerosPorUsuario(String email) {
		return tablerosRepository.obtenerTablerosPorEmailCreador(email);
	}

	public Tablero crearTablero(@Valid CrearTableroCommand cmd) {

		if (usuarioRepository.buscarPorEmail(new Email(cmd.emailCreador())).isEmpty()) {
		    throw new EntidadNoEncontradaException("No existe ningún usuario con el email: " + cmd.emailCreador());
		}
		boolean nombreDuplicado = tablerosRepository.obtenerTablerosPorEmailCreador(cmd.emailCreador()).stream()
				.anyMatch(t -> t.getNombreTablero().equalsIgnoreCase(cmd.nombre()));

		if (nombreDuplicado) {
			throw new AtributoDuplicadoException("Ya tienes un tablero creado con el nombre: " + cmd.nombre());
		}

		String urlUnica = UUID.randomUUID().toString();
		Tablero nuevoTablero = Tablero.crearNuevo(null, cmd.nombre(), urlUnica, cmd.emailCreador());

		return tablerosRepository.crearNuevoTablero(nuevoTablero);
	}

	@Override
	@Transactional
	public Tablero crearTableroDesdePlantilla(@Valid CrearTableroDesdePlantillaCommand cmd) {

		CrearTableroCommand crearTableroCommand = new CrearTableroCommand(cmd.nombre(), cmd.emailCreador());

		if (esPlantillaEnBlanco(cmd.nombreFichero())) {
			return this.crearTablero(crearTableroCommand);
		}

		PlantillaTablero plantilla = plantillaRepository.obtenerPlantilla(cmd.nombreFichero());
		Tablero nuevoTablero = this.crearTablero(crearTableroCommand);
		String tableroId = nuevoTablero.getIdTablero().getId();

		Map<String, String> mapaColumnas = inicializarMapaColumnas(nuevoTablero);

		procesarColumnas(plantilla, tableroId, mapaColumnas);
		procesarEtiquetas(plantilla, tableroId);
		procesarTareas(plantilla, tableroId, mapaColumnas);

		return obtenerTableroPorId(tableroId);
	}

	public Tablero editarTablero(@Valid EditarTableroCommand cmd) {
		Tablero tablero = getTablero(cmd.idTablero());

		tablero.actualizarDatos(cmd.nombreTablero(), cmd.bloqueadoTablero());
		return tablerosRepository.editarTablero(tablero);
	}

	public void eliminarTablero(@Valid EliminarTableroCommand cmd) {
		Tablero tablero = getTablero(cmd.idTablero());

		tablero.validarTableroNoBloqueado();
		tablerosRepository.eliminarTablero(cmd.idTablero());
	}

	/*
	 * METODOS COLUMNAS
	 */

	@Override
	public List<ColumnaTareas> obtenerColumnasDeTablero(String tableroId) {
		return tablerosRepository.obtenerColumnasDeTablero(tableroId);
	}

	@Override
	public ColumnaTareas crearColumnaEnTablero(String tableroId, @Valid CrearColumnaTareasCommand cmd) {
		Tablero tablero = getTablero(tableroId);

		ColumnaTareas nuevaColumna = tablero.addColumna(cmd.nombre(), cmd.posicionHorizontal(), cmd.limiteTareas());

		return tablerosRepository.guardarColumna(tableroId, nuevaColumna);
	}

	@Override
	public ColumnaTareas editarColumnaEnTablero(String tableroId, @Valid EditarColumnaTareasCommand cmd) {
		Tablero tablero = getTablero(tableroId);

		ColumnaTareasId idColumna = new ColumnaTareasId(cmd.idColumna());
		ColumnaTareas columnaEditada = tablero.editarColumna(idColumna, cmd.nombreColumna(), cmd.limiteTareas(),
				cmd.columnaOrigenPermitida());

		return tablerosRepository.editarColumna(tableroId, columnaEditada);

	}

	@Override
	public void eliminarColumnaEnTablero(String tableroId, @Valid EliminarColumnaTareasCommand cmd) {
		Tablero tablero = getTablero(tableroId);

		tablero.removeColumna(new ColumnaTareasId(cmd.idColumna()));

		tablerosRepository.eliminarColumna(tableroId, cmd.idColumna());
	}

	@Override
	@Transactional
	public void moverColumna(String tableroId, String idColumna, int nuevaPosicion) {
		Tablero tablero = getTablero(tableroId);

		tablero.moverColumna(new ColumnaTareasId(idColumna), nuevaPosicion);

		tablerosRepository.actualizarOrdenColumnas(tablero);
	}

	/*
	 * METODOS TAREAS
	 */

	@Override
	public List<Tarea> obtenerTareasDeColumna(String tableroId, String columnaId) {
		return tablerosRepository.obtenerTareasDeColumna(tableroId, columnaId);
	}

	@Override
	public Tarea crearTareaSimple(String tableroId, String columnaId, @Valid CrearTareaSimpleCommand cmd) {
		Tablero tablero = getTablero(tableroId);

		Tarea nuevaTarea = tablero.addTareaSimple(new ColumnaTareasId(columnaId), cmd);

		return tablerosRepository.guardarTarea(tableroId, columnaId, nuevaTarea);
	}

	@Override
	public Tarea crearTareaChecklist(String tableroId, String columnaId, @Valid CrearTareaChecklistCommand cmd) {
		Tablero tablero = getTablero(tableroId);

		Tarea nuevaTarea = tablero.addTareaCheckList(new ColumnaTareasId(columnaId), cmd);

		return tablerosRepository.guardarTarea(tableroId, columnaId, nuevaTarea);
	}

	@Override
	@Transactional
	public Tarea editarTareaSimple(String tableroId, String columnaId, @Valid EditarTareaSimpleCommand cmd) {
		Tablero tablero = getTablero(tableroId);

		Tarea tareaModificada = tablero.editTareaSimple(new ColumnaTareasId(columnaId), cmd);

		return tablerosRepository.editarTarea(tableroId, columnaId, tareaModificada);

	}

	@Override
	@Transactional
	public Tarea editarTareaChecklist(String tableroId, String columnaId, @Valid EditarTareaChecklistCommand cmd) {
		Tablero tablero = getTablero(tableroId);

		Tarea tareaModificada = tablero.editTareaCheckList(new ColumnaTareasId(columnaId), cmd);

		return tablerosRepository.editarTarea(tableroId, columnaId, tareaModificada);
	}

	@Override
	@Transactional
	public void eliminarTareaEnColumna(String tableroId, String columnaId, String tareaId,
			@Valid EliminarTareaCommand cmd) {
		Tablero tablero = getTablero(tableroId);

		tablero.removeTarea(new ColumnaTareasId(columnaId), new TareaId(tareaId));

		tablerosRepository.eliminarTarea(tableroId, columnaId, tareaId);
	}

	@Override
	@Transactional
	public void cambiarEstadoTarea(String tableroId, String columnaId, String tareaId, Boolean nuevoEstado) {
		Tablero tablero = getTablero(tableroId);

		Tarea tareaModificada = tablero.cambiarEstadoTarea(new TareaId(tareaId), nuevoEstado);

		tablerosRepository.editarTarea(tableroId, columnaId, tareaModificada);

		if (!columnaId.equals(tareaModificada.getIdColumna())) {
			tablerosRepository.moverTareaDeColumna(tableroId, columnaId, tareaId, tareaModificada.getIdColumna());
		}
	}

	@Override
	@Transactional
	public void moverTareaEntreColumnas(String tableroId, String idColOrigen, String idTarea, String idColDestino) {
		log.info("Moviendo tarea entre columnas");

		Tablero tablero = getTablero(tableroId);

		tablero.moverTarea(new ColumnaTareasId(idColOrigen), new TareaId(idTarea), new ColumnaTareasId(idColDestino));

		tablerosRepository.moverTareaDeColumna(tableroId, idColOrigen, idTarea, idColDestino);
	}

	/*
	 * METODOS ETIQUETAS-TABLERO
	 */

	@Override
	public List<Etiqueta> obtenerEtiquetasDeTablero(String tableroId) {
		Tablero tablero = getTablero(tableroId);

		return tablero.getEtiquetas();
	}

	@Override
	public Etiqueta crearEtiquetaEnTablero(String tableroId, @Valid CrearEtiquetaCommand cmd) {
		Tablero tablero = getTablero(tableroId);

		Etiqueta nuevaEtiqueta = tablero.addEtiqueta(cmd.nombre(), cmd.color());

		return tablerosRepository.crearEtiquetaEnTablero(tableroId, nuevaEtiqueta);
	}

	@Override
	public Etiqueta editarEtiquetaEnTablero(String tableroId, @Valid EditarEtiquetaCommand cmd) {
		Tablero tablero = getTablero(tableroId);

		Etiqueta etiquetaEditada = tablero.editEtiqueta(cmd.idEtiqueta(), cmd.nombre(), cmd.color());

		return tablerosRepository.editarEtiquetaEnTablero(tableroId, etiquetaEditada);
	}

	@Override
	public void eliminarEtiquetaDeTablero(String tableroId, String idEtiqueta) {
		Tablero tablero = getTablero(tableroId);

		tablero.removeEtiqueta(idEtiqueta);

		tablerosRepository.eliminarEtiquetaDeTablero(tableroId, idEtiqueta);
	}

	/*
	 * METODOS ETIQUETAS-TAREAS
	 */

	@Override
	@Transactional
	public Tarea asignarEtiquetaATarea(String tableroId, String columnaId, String tareaId, String idEtiqueta) {
		Tablero tablero = getTablero(tableroId);

		Tarea tareaActualizada = tablero.asignarEtiquetaATarea(columnaId, tareaId, idEtiqueta);

		tablerosRepository.asignarEtiquetaATarea(tableroId, columnaId, tareaId, idEtiqueta);

		return tareaActualizada;
	}

	@Override
	@Transactional
	public List<Etiqueta> obtenerEtiquetasDeTarea(String tableroId, String columnaId, String tareaId) {
		Tablero tablero = getTablero(tableroId);

		return tablero.obtenerEtiquetasDeTarea(columnaId, tareaId);
	}

	@Override
	@Transactional
	public Tarea quitarEtiquetaDeTarea(String tableroId, String columnaId, String tareaId, String idEtiqueta) {
		Tablero tablero = getTablero(tableroId);

		Tarea tareaActualizada = tablero.quitarEtiquetaDeTarea(columnaId, tareaId, idEtiqueta);

		tablerosRepository.quitarEtiquetaDeTarea(tableroId, columnaId, tareaId, idEtiqueta);

		return tareaActualizada;
	}

	/*
	 * ==================================================================== MÉTODOS
	 * PRIVADOS AUXILIARES (Para delegación y reducir complejidad)
	 * ====================================================================
	 */

	private @NonNull Tablero getTablero(String tableroId) {
		return tablerosRepository.obtenerTableroPorId(tableroId)
				.orElseThrow(() -> new EntidadNoEncontradaException(TABLERO_NO_ENCONTRADO + tableroId));
	}

	private boolean esPlantillaEnBlanco(String nombreFichero) {
		return nombreFichero == null || nombreFichero.equals("blanco.yaml");
	}

	private Map<String, String> inicializarMapaColumnas(Tablero tablero) {
		Map<String, String> mapaColumnas = new HashMap<>();
		tablero.getColumnas().forEach(c -> mapaColumnas.put(c.getNombre().toLowerCase(), c.getIdColumna().getId()));
		return mapaColumnas;
	}

	private void procesarColumnas(PlantillaTablero plantilla, String tableroId, Map<String, String> mapaColumnas) {
		if (plantilla.columnas() == null)
			return;

		for (ColumnaPlantilla cp : plantilla.columnas()) {
			String nombreNormalizado = cp.nombre().toLowerCase();

			mapaColumnas.computeIfAbsent(nombreNormalizado, key -> {
				ColumnaTareas nuevaCol = this.crearColumnaEnTablero(tableroId,
						new CrearColumnaTareasCommand(cp.nombre(), cp.posicion(), tableroId, cp.limite()));

				return nuevaCol.getIdColumna().getId();
			});
		}
	}

	private void procesarEtiquetas(PlantillaTablero plantilla, String tableroId) {
		if (plantilla.etiquetas() == null)
			return;

		for (var et : plantilla.etiquetas()) {
			this.crearEtiquetaEnTablero(tableroId, new CrearEtiquetaCommand(et.nombre(), et.color()));
		}
	}

	private void procesarTareas(PlantillaTablero plantilla, String tableroId, Map<String, String> mapaColumnas) {
		if (plantilla.tareasBienvenida() == null)
			return;

		Map<String, Integer> contadoresPosicion = new HashMap<>();

		for (var t : plantilla.tareasBienvenida()) {
			String colId = mapaColumnas.get(t.nombreColumna().toLowerCase());

			if (colId == null && !mapaColumnas.isEmpty()) {
				colId = mapaColumnas.values().iterator().next();
			}

			if (colId != null) {
				int posicionActual = contadoresPosicion.getOrDefault(colId, 0);

				this.crearTareaSimple(tableroId, colId,
						new CrearTareaSimpleCommand(t.titulo(), t.descripcion(), t.colorFondo()));

				contadoresPosicion.put(colId, posicionActual + 1);
			}
		}
	}
}
