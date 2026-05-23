package pds.loop.domain.model.tablero;

import java.util.Objects;

public class ColumnaTareasId {

	/*
	 * PROPIEDADES
	 */

	private final String idColumna;

	public ColumnaTareasId(String idColumna) {
		this.idColumna = idColumna;
	}

	/*
	 * GETTERS && SETTERS
	 */

	public String getId() {
		return this.idColumna;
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
		ColumnaTareasId other = (ColumnaTareasId) obj;
		return Objects.equals(idColumna, other.idColumna);
	}
}
