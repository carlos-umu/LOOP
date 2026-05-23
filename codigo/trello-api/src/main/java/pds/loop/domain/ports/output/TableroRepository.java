package pds.loop.domain.ports.output;

import java.util.List;
import java.util.Optional;

import pds.loop.domain.model.tablero.ColumnaTareas;
import pds.loop.domain.model.tablero.Etiqueta;
import pds.loop.domain.model.tablero.Tablero;
import pds.loop.domain.model.tablero.Tarea;

/*	
 * 	PUERTO DE SALIDA
 * 	OPERACIONES DE PERSISTENCIA
 */
public interface TableroRepository {

	/*
	 * METODOS TABLEROS
	 */

	List<Tablero> obtenerTodosTableros();

	Tablero crearNuevoTablero(Tablero tablero);

	Tablero editarTablero(Tablero tablero);

	void eliminarTablero(String id);

	Optional<Tablero> obtenerTableroPorId(String id);

	List<Tablero> obtenerTablerosPorEmailCreador(String email);

	/*
	 * METODOS COLUMNAS
	 */
	List<ColumnaTareas> obtenerColumnasDeTablero(String tableroId);

	ColumnaTareas guardarColumna(String tableroid, ColumnaTareas columna);

	ColumnaTareas editarColumna(String tableroid, ColumnaTareas columna);

	void eliminarColumna(String tableroid, String idColumna);

	void actualizarOrdenColumnas(Tablero tablero);

	/*
	 * METODOS TAREAS
	 */

	List<Tarea> obtenerTareasDeColumna(String tableroId, String columnaId);

	Tarea guardarTarea(String tableroId, String columnaId, Tarea tarea);

	Tarea editarTarea(String tableroId, String columnaId, Tarea tarea);

	void eliminarTarea(String tableroId, String columnaId, String idTarea);

	void moverTareaAFinalizadas(String tableroId, String tareaId);

	void moverTareaDeColumna(String tableroId, String idColOrigen, String idTarea, String idColDestino);

	/*
	 * METODOS ETIQUETAS-TABLERO
	 */

	Etiqueta crearEtiquetaEnTablero(String tableroId, Etiqueta etiqueta);

	Etiqueta editarEtiquetaEnTablero(String tableroId, Etiqueta etiqueta);

	void eliminarEtiquetaDeTablero(String tableroId, String idEtiqueta);

	/*
	 * METODOS ETIQUETAS-TAREA
	 */

	Tarea asignarEtiquetaATarea(String tableroId, String columnaId, String tareaId, String idEtiqueta);

	Tarea quitarEtiquetaDeTarea(String tableroId, String columnaId, String tareaId, String idEtiqueta);

}
