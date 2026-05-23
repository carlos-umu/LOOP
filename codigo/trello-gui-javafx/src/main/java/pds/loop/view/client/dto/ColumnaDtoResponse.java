package pds.loop.view.client.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@SuppressWarnings("unused")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ColumnaDtoResponse {
	/*
	 * PROPIEDADES
	 */
	private String idColumna;
	private String nombre;
	private int posicionHorizontal;
	private int limiteTareas;
	private String columnaOrigenPermitida;

	/*
	 * GETTERS && SETTERS (constructor vacío ya se añade pq no hay otro)
	 */
	public String getIdColumna() { return idColumna; }
	public String getNombre() { return nombre; }
	public int getPosicionHorizontal() { return posicionHorizontal; }
	public int getLimiteTareas() { return limiteTareas; }
	public String getColumnaOrigenPermitida() { return columnaOrigenPermitida; }

	// Setters son necesarios para json
	public void setIdColumna(String idColumna) { this.idColumna = idColumna; }
	public void setNombre(String nombre) { this.nombre = nombre; }
	public void setPosicionHorizontal(int posicionHorizontal) { this.posicionHorizontal = posicionHorizontal; }
	public void setLimiteTareas(int limiteTareas) { this.limiteTareas = limiteTareas; }
	public void setColumnaOrigenPermitida(String columnaOrigenPermitida) { this.columnaOrigenPermitida = columnaOrigenPermitida; }
}