package pds.loop.domain.model.tablero;

import java.util.Objects;

public class TareaId {

	/*
	 * PROPIEDADES
	 */

	private final String id;

	public TareaId(String id) {
		this.id = id;
	}

	/*
	 * GETTERS && SETTERS
	 */

	public String getId() {
		return this.id;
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
		TareaId other = (TareaId) obj;
		return Objects.equals(id, other.id);
	}
}
