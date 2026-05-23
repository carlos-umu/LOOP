package pds.loop.domain.model.tablero;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import pds.loop.domain.exceptions.DatoInvalidoException;
import pds.loop.domain.exceptions.EntidadNoEncontradaException;
import static pds.loop.domain.exceptions.EntidadNoEncontradaException.TAREA_NO_ENCONTRADA;
import pds.loop.domain.exceptions.LimiteTareasExcedidoException;
import pds.loop.domain.exceptions.ReglaNegocioViolacionException;

public class ColumnaTareas {

	/*
	 * PROPIEDADES
	 */

	private final ColumnaTareasId idColumna;
	private String nombre;
	private int posicionHorizontal;
	private final String tableroId;
	private int limiteTareas; // 0 = sin límite
	private List<Tarea> tareas;
	private String columnaOrigenPermitida;

	/*
	 * CONSTRUCTOR
	 */

	public ColumnaTareas(ColumnaTareasId colId, String nombre, int posicion, String tableroId, int limiteTareas) {
		if (nombre == null || nombre.trim().isEmpty()) {
			throw new DatoInvalidoException("El nombre de la columna no puede ser nulo o vacío.");
		}
		if (posicion < 0) {
			throw new ReglaNegocioViolacionException("La posición no puede ser negativa.");
		}
		if (limiteTareas < 0) {
			throw new ReglaNegocioViolacionException("El límite de tareas no puede ser negativo.");
		}

		this.idColumna = colId;
		this.nombre = nombre;
		this.posicionHorizontal = posicion;
		this.tableroId = tableroId;
		this.limiteTareas = limiteTareas;
		this.tareas = new ArrayList<>();
		this.columnaOrigenPermitida = null;
	}

	/*
	 * FUNCIONALIDAD
	 */

	public void addTarea(Tarea tarea) {
		if (tareas.size() >= limiteTareas && limiteTareas > 0) { // Si el límite es 0 hay tareas ilimitadas
			throw new LimiteTareasExcedidoException("No se pueden añadir más tareas a la columna");
		}
		this.tareas.add(tarea);
	}

	public void removeTarea(Tarea tarea) {
		this.tareas.remove(tarea);
	}

	/*
	 * GETTERS && SETTERS
	 */

	public ColumnaTareasId getIdColumna() {
		return idColumna;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			throw new DatoInvalidoException("El nombre de la columna no puede ser nulo o vacío.");
		}
		this.nombre = nombre;
	}

	public int getPosicionHorizontal() {
		return posicionHorizontal;
	}

	public String getTableroId() {
		return tableroId;
	}

	public int getLimiteTareas() {
		return limiteTareas;
	}

	public void setLimiteTareas(int limiteTareas) {
		if (limiteTareas < 0) {
			throw new ReglaNegocioViolacionException("El límite de tareas no puede ser negativo.");
		}
		this.limiteTareas = limiteTareas;
	}

	public List<Tarea> getTareas() {
		return Collections.unmodifiableList(tareas);
	}

	public String getColumnaOrigenPermitida() {
		return columnaOrigenPermitida;
	}

	public void setColumnaOrigenPermitida(String columnaOrigenPermitida) {
		this.columnaOrigenPermitida = columnaOrigenPermitida;
	}

	public List<Etiqueta> getEtiquetasDeTarea(String idTarea) {
		return buscarTarea(idTarea).getEtiquetas();
	}

	/*
	 * HASHCODE && EQUALS
	 */

	@Override
	public int hashCode() {
		return Objects.hash(idColumna);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ColumnaTareas other = (ColumnaTareas) obj;
		return Objects.equals(idColumna, other.idColumna);
	}

	/*
	 * Métod0 auxiliar
	 */
	private Tarea buscarTarea(String idTarea) {
		return this.getTareas().stream().filter(t -> t.getIdTarea().getId().equals(idTarea)).findFirst()
				.orElseThrow(() -> new EntidadNoEncontradaException(TAREA_NO_ENCONTRADA + idTarea));
	}
}
