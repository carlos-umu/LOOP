package pds.loop.domain.ports.input.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.validation.constraints.NotBlank;

public class ColumnaTareasDTO {
	private String idColumna;
	@NotBlank private String nombre;
	private int posicionHorizontal;
	private String tableroId;
	private int limiteTareas;
	private List<TareaDTO> tareas = new ArrayList<>();
	private String columnaOrigenPermitida;

	public ColumnaTareasDTO() {
	}

	public ColumnaTareasDTO(String idColumna, String nombre, int posicionHorizontal, String tableroId,
			int limiteTareas) {
		this.idColumna = idColumna;
		this.nombre = nombre;
		this.posicionHorizontal = posicionHorizontal;
		this.tableroId = tableroId;
		this.limiteTareas = limiteTareas;
		this.columnaOrigenPermitida = null;
	}

	/*
	 * GETTERS && SETTERS
	 */
	public List<TareaDTO> getTareas() {
		return tareas;
	}

	public void setTareas(List<TareaDTO> tareas) {
		this.tareas = tareas;
	}

	public String getIdColumna() {
		return idColumna;
	}

	public String getNombre() {
		return nombre;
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

	public String getColumnaOrigenPermitida() {
		return columnaOrigenPermitida;
	}
	
	public void setColumnaOrigenPermitida(String columnaOrigenPermitida) {
		this.columnaOrigenPermitida = columnaOrigenPermitida;
	}
	/*
	 * HASHCODE && EQUALS
	 */

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof ColumnaTareasDTO other))
			return false;
		return Objects.equals(idColumna, other.idColumna);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idColumna);
	}
}
