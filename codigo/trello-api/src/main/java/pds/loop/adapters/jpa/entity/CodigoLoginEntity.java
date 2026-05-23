package pds.loop.adapters.jpa.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * ENTIDAD JPA (Persistencia) - Capa de Infraestructura / Adaptadores
 * 
 * Esta clase representa la tabla "codigos_login" en la base de datos y se
 * utiliza por los repositorios JPA y mappers para persistir.
 */
@Entity
@Table(name = "codigos_login")
public class CodigoLoginEntity {

	/*
	 * PROPIEDADES:
	 */
	@Id
	private String email;
	private String codigo;
	private LocalDateTime fechaExpiracion; // <-- NUEVO CAMPO

	/*
	 * CONSTRUCTOR:
	 */

	public CodigoLoginEntity() {
	}

	public CodigoLoginEntity(String email, String codigo, LocalDateTime fechaExpiracion) {
		this.email = email;
		this.codigo = codigo;
		this.fechaExpiracion = fechaExpiracion;
	}

	/*
	 * GETTERS & SETTERS
	 */

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public LocalDateTime getFechaExpiracion() {
		return fechaExpiracion;
	}

	public void setFechaExpiracion(LocalDateTime fechaExpiracion) {
		this.fechaExpiracion = fechaExpiracion;
	}
}