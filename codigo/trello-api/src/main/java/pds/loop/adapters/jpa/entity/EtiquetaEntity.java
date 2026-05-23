package pds.loop.adapters.jpa.entity;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * ENTIDAD JPA (Persistencia) - Capa de Infraestructura / Adaptadores
 * 
 * Esta clase representa la tabla "etiquetas" en la base de datos y se
 * utiliza por los repositorios JPA y mappers para persistir.
 */

@Entity(name = "ETIQUETAS")
@Table(name = "ETIQUETAS")
public class EtiquetaEntity {
	
	 /*
      * PROPIEDADES
      */
	
	
    @Id @Column(name = "ID_ETIQUETA", nullable = false, updatable = false)
	private String idEtiqueta;
    
    @Column(name = "NOMBRE_ETIQUETA", nullable = false)
	private String nombre;

    @Column(name = "COLOR_ETIQUETA", nullable = false)
    private String color;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_TABLERO_FK", nullable = false)
    private TableroEntity tablero;
    
    
    /*
     * METODOS
     */
    
	public EtiquetaEntity() {
	}

	public EtiquetaEntity(String idEtiqueta, String nombre, String color, TableroEntity tablero) {
        this.idEtiqueta = idEtiqueta;
        this.nombre = nombre;
        this.color = color;
        this.tablero = tablero;
    }

	
	/*
     * GETTERS && SETTERS
     */
	
	public String getIdEtiqueta() {
		return idEtiqueta;
	}

	public void setIdEtiqueta(String idEtiqueta) {
		this.idEtiqueta = idEtiqueta;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public TableroEntity getTablero() {
		return tablero;
	}

	public void setTablero(TableroEntity tablero) {
		this.tablero = tablero;
	}


    /*
     * HASHCODE && EQUALS
     */
	
	@Override
	public int hashCode() {
		return Objects.hash(idEtiqueta);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		EtiquetaEntity other = (EtiquetaEntity) obj;
		return Objects.equals(idEtiqueta, other.idEtiqueta);
	}
}
