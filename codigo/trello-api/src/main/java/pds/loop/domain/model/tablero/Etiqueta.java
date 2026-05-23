package pds.loop.domain.model.tablero;

import java.util.Objects;

public class Etiqueta {

	/*
	 * PROPIEDADES
	 */

	private EtiquetaId idEtiqueta;
	private String nombre;
	private String color;

	/*
	 * CONSTRUCTOR
	 */

	public Etiqueta(EtiquetaId idEtiqueta, String nombre, String color) {
		this.idEtiqueta = idEtiqueta;
		this.nombre = nombre;
		this.color = color;
	}

	/*
	 * GETTERS && SETTERS
	 */

	public EtiquetaId getIdEtiqueta() {
		return idEtiqueta;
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
		Etiqueta other = (Etiqueta) obj;
		return Objects.equals(idEtiqueta, other.idEtiqueta);
	}
}
