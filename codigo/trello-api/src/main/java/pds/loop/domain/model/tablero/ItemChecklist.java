package pds.loop.domain.model.tablero;

import java.util.Objects;

public class ItemChecklist {
	private String idItem;
	private String contenido;
	private boolean completado;

	public ItemChecklist(String idItem, String contenido, boolean completado) {
		this.idItem = idItem;
		this.contenido = contenido;
		this.completado = completado;
	}

	public String getIdItem() {
		return idItem;
	}

	public String getContenido() {
		return contenido;
	}

	public void setContenido(String contenido) {
		this.contenido = contenido;
	}

	public boolean isCompletado() {
		return completado;
	}

	public void setCompletado(boolean completado) {
		this.completado = completado;
	}

	@Override
	public int hashCode() {
		return Objects.hash(idItem);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		ItemChecklist other = (ItemChecklist) obj;
		return Objects.equals(idItem, other.idItem);
	}
}