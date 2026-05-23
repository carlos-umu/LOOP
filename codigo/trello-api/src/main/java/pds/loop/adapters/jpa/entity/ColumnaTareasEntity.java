package pds.loop.adapters.jpa.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * ENTIDAD JPA (Persistencia) - Capa de Infraestructura / Adaptadores
 * 
 * Esta clase representa la tabla "columnas_tareas" en la base de datos y se
 * utiliza por los repositorios JPA y mappers para persistir.
 */

@Entity(name = "COLUMNAS_TAREAS")
@Table(name = "COLUMNAS_TAREAS")
public class ColumnaTareasEntity {

	/*
	 * PROPIEDADES
	 */

	@Id
	@Column(name = "ID_COLUMNA", nullable = false, updatable = false)
	private String idColumna;

	@Column(name = "NOMBRE_COLUMNA", nullable = false)
	private String nombre;

	@Column(name = "POSICION_COLUMNA", nullable = false)
	private int posicionHorizontal;

	@Column(name = "LIMITE_TAREAS", nullable = false)
	private int limiteTareas;

	@Column(name = "COLUMNA_ORIGEN")
	private String columnaOrigenPermitida;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ID_TABLERO_FK", nullable = false)
	private TableroEntity tablero;
	// solo es necesario una fk que apunte a la pk de TABLEROS

	@OneToMany(mappedBy = "columna", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<TareaEntity> tareas = new ArrayList<>();

	/*
	 * METODOS
	 */

	public ColumnaTareasEntity() {
	}

	public ColumnaTareasEntity(String idColumna, String nombre, int posicionHorizontal, int limiteTareas,
			TableroEntity tablero) {
		this.idColumna = idColumna;
		this.nombre = nombre;
		this.posicionHorizontal = posicionHorizontal;
		this.limiteTareas = limiteTareas;
		this.tablero = tablero;
	}

	/*
	 * GETTERS && SETTERS
	 */

	public String getIdColumna() {
		return idColumna;
	}

	public void setIdColumna(String idColumna) {
		this.idColumna = idColumna;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public int getPosicionHorizontal() {
		return posicionHorizontal;
	}

	public void setPosicionHorizontal(int posicionHorizontal) {
		this.posicionHorizontal = posicionHorizontal;
	}

	public int getLimiteTareas() {
		return limiteTareas;
	}

	public void setLimiteTareas(int limiteTareas) {
		this.limiteTareas = limiteTareas;
	}

	public TableroEntity getTablero() {
		return tablero;
	}

	public void setTablero(TableroEntity tablero) {
		this.tablero = tablero;
	}

	public List<TareaEntity> getTareas() {
		return tareas;
	}

	public void setTareas(List<TareaEntity> tareas) {
		this.tareas = tareas;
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
		ColumnaTareasEntity other = (ColumnaTareasEntity) obj;
		return Objects.equals(idColumna, other.idColumna);
	}

}