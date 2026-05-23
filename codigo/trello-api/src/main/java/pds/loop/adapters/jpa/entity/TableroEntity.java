package pds.loop.adapters.jpa.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * ENTIDAD JPA (Persistencia) - Capa de Infraestructura / Adaptadores
 * 
 * Esta clase representa la tabla "TABLEROS" en la base de datos y se utiliza
 * por los repositorios JPA y mappers para persistir.
 */
@Entity(name = "TABLEROS")
@Table(name = "TABLEROS",
// Para que no deje crear al mismo usuario dos tableros con el mismo nombre
		uniqueConstraints = @UniqueConstraint(columnNames = { "EMAIL_CREADOR", "NOMBRE_TABLERO" }))
public class TableroEntity {

	/*
	 * PROPIEDADES
	 */

	@Id
	@Column(name = "ID_TABLERO", nullable = false, updatable = false)
	private String idTablero;

	@Column(name = "NOMBRE_TABLERO", nullable = false)
	private String nombreTablero;

	@Column(name = "URL_TABLERO", nullable = false, unique = true)
	private String urlTablero;

	@Column(name = "EMAIL_CREADOR", nullable = false)
	private String emailCreador;

	@Column(name = "BLOQUEAR_TABLERO", nullable = false)
	private Boolean bloqueadoTablero;

	// orphanRemoval si quitas una columna, se borra de la BD
	@OneToMany(mappedBy = "tablero", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("posicionHorizontal ASC")
	private List<ColumnaTareasEntity> columnas = new ArrayList<>();

	@OneToMany(mappedBy = "tablero", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<EtiquetaEntity> etiquetas = new ArrayList<>();

	/*
	 * METODOS
	 */

	public TableroEntity() {
	}

	public TableroEntity(String id, String nombre, String url, String email, Boolean bloqueado) {
		this.idTablero = id;
		this.nombreTablero = nombre;
		this.urlTablero = url;
		this.emailCreador = email;
		this.bloqueadoTablero = bloqueado;
	}

	/*
	 * GETTERS && SETTERS
	 */

	public String getIdTablero() {
		return idTablero;
	}

	public String getNombreTablero() {
		return nombreTablero;
	}

	public void setNombreTablero(String nombreTablero) {
		this.nombreTablero = nombreTablero;
	}

	public String getUrlTablero() {
		return urlTablero;
	}

	public String getEmailCreador() {
		return emailCreador;
	}

	public Boolean getBloqueadoTablero() {
		return bloqueadoTablero;
	}

	public void setBloqueadoTablero(Boolean bloqueadoTablero) {
		this.bloqueadoTablero = bloqueadoTablero;
	}

	public List<ColumnaTareasEntity> getColumnas() {
		return columnas;
	}

	public List<EtiquetaEntity> getEtiquetas() {
		return etiquetas;
	}
	
	public void setColumnas(List<ColumnaTareasEntity> col) {
		this.columnas = new ArrayList<>(col);
	}
	public void setEtiquetas(List<EtiquetaEntity> etiqueta) {
		this.etiquetas = new ArrayList<>(etiqueta);
	}

	/*
	 * HASHCODE && EQUALS
	 */

	@Override
	public int hashCode() {
		return Objects.hash(idTablero);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		TableroEntity other = (TableroEntity) obj;
		return Objects.equals(idTablero, other.idTablero);
	}

}
