package pds.loop.domain.model.usuario;

import java.util.Objects;

public class UsuarioId {

	/*
	 * PROPIEDADES
	 */

	private final String idUsuario;

	public UsuarioId(String idUsuario) {
		this.idUsuario = idUsuario;
	}

	/*
	 * GETTERS && SETTERS
	 */

	public String getId() {
		return this.idUsuario;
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
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		UsuarioId other = (UsuarioId) obj;
		return Objects.equals(idUsuario, other.idUsuario);
	}
}
