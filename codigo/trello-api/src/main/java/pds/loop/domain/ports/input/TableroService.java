package pds.loop.domain.ports.input;

import java.util.List;

import pds.loop.domain.model.tablero.ColumnaTareas;
import pds.loop.domain.model.tablero.Etiqueta;
import pds.loop.domain.model.tablero.Tablero;
import pds.loop.domain.model.tablero.Tarea;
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

/*
 * El servicio es la clase que define que puede hacer la aplicacion
 * con los tableros, el controller solo conoce este servicio, no como
 * esta implementado por dentro.
 * 
 * */

public interface TableroService {

	/*
	 * TABLEROS
	 */

	List<Tablero> obtenerTodosTableros();

	Tablero obtenerTableroPorId(String idTablero);

	List<Tablero> obtenerTablerosPorUsuario(String email);

	Tablero crearTablero(CrearTableroCommand cmd);

	Tablero crearTableroDesdePlantilla(CrearTableroDesdePlantillaCommand cmd);

	Tablero editarTablero(EditarTableroCommand cmd);

	void eliminarTablero(EliminarTableroCommand cmd);

	/*
	 * COLUMNAS
	 */

	List<ColumnaTareas> obtenerColumnasDeTablero(String tableroId);

	ColumnaTareas crearColumnaEnTablero(String tableroId, CrearColumnaTareasCommand cmd);

	ColumnaTareas editarColumnaEnTablero(String tableroId, EditarColumnaTareasCommand cmd);

	void eliminarColumnaEnTablero(String tableroId, EliminarColumnaTareasCommand cmd);

	void moverColumna(String tableroId, String idColumna, int nuevaPosicion);

	/*
	 * TAREAS
	 */

	List<Tarea> obtenerTareasDeColumna(String tableroId, String columnaId);

	Tarea crearTareaSimple(String tableroId, String columnaId, CrearTareaSimpleCommand cmd);

	Tarea crearTareaChecklist(String tableroId, String columnaId, CrearTareaChecklistCommand cmd);

	Tarea editarTareaSimple(String tableroId, String columnaId, EditarTareaSimpleCommand cmd);

	Tarea editarTareaChecklist(String tableroId, String columnaId, EditarTareaChecklistCommand cmd);

	void eliminarTareaEnColumna(String tableroId, String columnaId, String tareaId, EliminarTareaCommand cmd);

	void cambiarEstadoTarea(String tableroId, String columnaId, String tareaId, Boolean nuevoEstado);

	void moverTareaEntreColumnas(String tableroId, String idColOrigen, String idTarea, String idColDestino);

	/*
	 * ETIQUETAS-TABLERO
	 */

	List<Etiqueta> obtenerEtiquetasDeTablero(String tableroId);

	Etiqueta crearEtiquetaEnTablero(String tableroId, CrearEtiquetaCommand cmd);

	Etiqueta editarEtiquetaEnTablero(String tableroId, EditarEtiquetaCommand cmd);

	void eliminarEtiquetaDeTablero(String tableroId, String idEtiqueta);

	/*
	 * ETIQUETAS-TAREA
	 */
	List<Etiqueta> obtenerEtiquetasDeTarea(String tableroId, String columnaId, String tareaId);

	Tarea asignarEtiquetaATarea(String tableroId, String columnaId, String tareaId, String idEtiqueta);

	Tarea quitarEtiquetaDeTarea(String tableroId, String columnaId, String tareaId, String idEtiqueta);
}
