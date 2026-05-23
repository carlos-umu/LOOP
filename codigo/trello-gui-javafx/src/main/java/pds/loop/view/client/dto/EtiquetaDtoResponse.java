package pds.loop.view.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@SuppressWarnings("unused")
@JsonIgnoreProperties(ignoreUnknown = true)
public class EtiquetaDtoResponse {
	/*
	 * PROPIEDADES
	 */
	private String idEtiqueta;
	private String nombre;
	private String color;

	/*
	 * GETTERS && SETTERS (constructor vacío ya se añade pq no hay otro)
	 */
	public String getIdEtiqueta(){ return idEtiqueta; }
	public String getNombre(){ return nombre; }
	public String getColor(){ return color; }
	public void setIdEtiqueta(String idEtiqueta) { this.idEtiqueta = idEtiqueta; }
	public void setColor(String color) { this.color = color; }
	public void setNombre(String nombre) { this.nombre = nombre; }
}