package pds.loop.domain.model.usuario;

import java.util.Objects;

public class Usuario {

	/*
	 * PROPIEDADES
	 */

	private UsuarioId id;
	private String email;
	private String nombre;

	public Usuario(UsuarioId id, Email email, String nombre) {
		this.id = id;
		this.email = email.value();
		this.nombre = nombre;
	}

	/*
	 * GETTERS && SETTERS
	 */

	public UsuarioId getId() {
		return id;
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
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Usuario other = (Usuario) obj;
		return Objects.equals(id, other.id);
	}

	@Override
	public String toString() {
		return "Usuario [id=" + id + ", email=" + email + ", nombre=" + nombre + "]";
	}

}
