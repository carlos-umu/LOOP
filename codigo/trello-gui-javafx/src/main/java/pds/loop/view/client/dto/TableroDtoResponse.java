package pds.loop.view.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@SuppressWarnings("unused")
@JsonIgnoreProperties(ignoreUnknown = true)
public class TableroDtoResponse {
	/*
	 * PROPIEDADES
	 */
	private String idTablero;
	private String nombreTablero;
	private String urlTablero;
	private String emailCreador;
	private boolean bloqueadoTablero;

	/*
	 * GETTERS && SETTERS
	 */
	public String getIdTablero() { return idTablero; }
	public String getNombreTablero() { return nombreTablero; }
	public String getUrlTablero() { return urlTablero; }
	public String getEmailCreador() { return emailCreador; }
	public boolean isBloqueadoTablero() { return bloqueadoTablero; } // Los booleanos usan 'is'

	// Setters necesarios para Jackson
	public void setIdTablero(String idTablero) { this.idTablero = idTablero; }
	public void setNombreTablero(String nombreTablero) { this.nombreTablero = nombreTablero; }
	public void setUrlTablero(String urlTablero) { this.urlTablero = urlTablero; }
	public void setEmailCreador(String emailCreador) { this.emailCreador = emailCreador; }
	public void setBloqueadoTablero(boolean bloqueadoTablero) { this.bloqueadoTablero = bloqueadoTablero; }
}