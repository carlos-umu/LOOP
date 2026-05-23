package pds.loop.adapters.jpa.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * ENTIDAD JPA (Persistencia) - Capa de Infraestructura / Adaptadores
 * 
 * Esta clase representa la tabla "TAREAS" en la base de datos y se
 * utiliza por los repositorios JPA y mappers para persistir.
 */

@Entity(name = "TAREAS")
@Table(name = "TAREAS")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "TIPO_TAREA", discriminatorType = DiscriminatorType.STRING)
public abstract class TareaEntity {

	/*
	 * PROPIEDADES
	 */

	@Id
	@Column(name = "ID_TAREA", nullable = false, updatable = false)
	private String idTarea;

	@Column(name = "TITULO_TAREA", nullable = false)
	private String titulo;

	@Column(name = "COMPLETADA", nullable = false)
	private boolean completada;

	@Column(name = "POSICION_VERTICAL", nullable = false)
	private int posicionVertical;

	@Column(name = "COLOR_FONDO")
	private String colorFondo;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ID_COLUMNA_FK", nullable = false)
	private ColumnaTareasEntity columna;

	@ManyToMany(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
	@JoinTable(name = "TAREA_ETIQUETAS", joinColumns = @JoinColumn(name = "ID_TAREA_FK"), inverseJoinColumns = @JoinColumn(name = "ID_ETIQUETA_FK"))
	private List<EtiquetaEntity> etiquetas = new ArrayList<>();
	// crear tabla intermedia, con las dos fk, y no borramos en cascada

	/*
	 * METODOS
	 */

	protected TareaEntity() {
	}

	protected TareaEntity(String idTarea, String titulo, boolean completada, int posicion,
			ColumnaTareasEntity columna) {
		this.idTarea = idTarea;
		this.titulo = titulo;
		this.completada = completada;
		this.posicionVertical = posicion;
		this.columna = columna;
	}

	/*
	 * GETTERS && SETTERS
	 */

	public String getIdTarea() {
		return idTarea;
	}

	public void setIdTarea(String idTarea) {
		this.idTarea = idTarea;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public boolean isCompletada() {
		return completada;
	}

	public void setCompletada(boolean completada) {
		this.completada = completada;
	}

	public int getPosicionVertical() {
		return posicionVertical;
	}

	public void setPosicionVertical(int posicionVertical) {
		this.posicionVertical = posicionVertical;
	}

	public ColumnaTareasEntity getColumna() {
		return columna;
	}

	public void setColumna(ColumnaTareasEntity columna) {
		this.columna = columna;
	}

	public List<EtiquetaEntity> getEtiquetas() {
		return etiquetas;
	}

	public void setEtiquetas(List<EtiquetaEntity> etiquetas) {
		this.etiquetas = etiquetas;
	}

	public String getColorFondo() {
		return colorFondo;
	}
	
	public void setColorFondo(String colorFondo) {
		this.colorFondo = colorFondo;
	}
	
	/*
	 * HASHCODE && EQUALS
	 */

	@Override
	public int hashCode() {
		return Objects.hash(idTarea);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		TareaEntity other = (TareaEntity) obj;
		return Objects.equals(idTarea, other.idTarea);
	}

}
