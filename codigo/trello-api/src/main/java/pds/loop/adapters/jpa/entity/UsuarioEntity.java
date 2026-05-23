package pds.loop.adapters.jpa.entity;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * ENTIDAD JPA (Persistencia) - Capa de Infraestructura / Adaptadores
 * 
 * Esta clase representa la tabla "USUARIOS" en la base de datos y se
 * utiliza por los repositorios JPA y mappers para persistir.
 */
@Entity(name = "USUARIOS")
@Table(name = "USUARIOS")
public class UsuarioEntity {
	
	/*
     * PROPIEDADES
     */
	
	@Id @Column(name = "ID_USUARIO", nullable = false, updatable = false)
    private String idUsuario;
	
	@Column(name = "EMAIL_USUARIO", nullable = false, unique = true)
	private String email;

	@Column(name = "NOMBRE_USUARIO", nullable = false)
	private String nombre;
	
	/*
     * METODOS
     */

	public UsuarioEntity() { }
	
	public UsuarioEntity(String idUsuario, String email,String nombre) {
        this.idUsuario = idUsuario;
        this.email = email;
        this.nombre = nombre;
    }
	
	
	/*
     * GETTERS && SETTERS
     */

    public String getIdUsuario() { 
    	return idUsuario; 
    }
    
    public void setIdUsuario(String idUsuario) {
    	this.idUsuario = idUsuario; 
    }

    public String getEmail() { 
    	return email; 
    }
    
    public void setEmail(String email) { 
    	this.email = email; 
    }

    public String getNombre() { 
    	return nombre; 
    }
    
    public void setNombre(String nombre) { 
    	this.nombre = nombre; 
    }

    /*
     * HASHCODE && EQUALS
     */


    @Override
    public int hashCode() {
    	return Objects.hash(idUsuario); 
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;
        UsuarioEntity other = (UsuarioEntity) obj;
        return Objects.equals(idUsuario, other.idUsuario);
    }
	
	

}
