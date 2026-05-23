package pds.loop.view.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@SuppressWarnings("unused")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ItemChecklistDtoResponse {
	/*
	 * PROPIEDADES
	 */
	private String idItem;
	private String contenido;
	private boolean completado;

	/*
	 * GETTERS && SETTERS
	 */
	public String getIdItem() { return idItem; }
	public String getContenido() { return contenido; }
	public boolean isCompletado() { return completado; }

	// Setters necesarios para Jackson
	public void setIdItem(String idItem) { this.idItem = idItem; }
	public void setContenido(String contenido) { this.contenido = contenido; }
	public void setCompletado(boolean completado) { this.completado = completado; }
}