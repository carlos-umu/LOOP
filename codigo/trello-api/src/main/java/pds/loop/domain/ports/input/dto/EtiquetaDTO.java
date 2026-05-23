package pds.loop.domain.ports.input.dto;

import java.util.Objects;

public record EtiquetaDTO(String idEtiqueta, String nombre, String color) {

	public EtiquetaDTO() {
		this(null, null, null);
	}

	/*
	 * GETTERS && SETTERS
	 */

	public String getIdEtiqueta() {
		return idEtiqueta;
	}

	public String getNombre() {
		return nombre;
	}

	public String getColor() {
		return color;
	}

	/*
	 * EQUALS & HASHCODE
	 */

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof EtiquetaDTO other))
			return false;
		return Objects.equals(idEtiqueta, other.idEtiqueta);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idEtiqueta);
	}
}
