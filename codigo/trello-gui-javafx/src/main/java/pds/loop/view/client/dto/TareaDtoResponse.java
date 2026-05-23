package pds.loop.view.client.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@SuppressWarnings("unused")
@JsonIgnoreProperties(ignoreUnknown = true)
public class TareaDtoResponse {
	/*
	 * PROPIEDADES
	 */
	private String idTarea;
	private String titulo;
	private String descripcion;
	private boolean completada;
	private int posicionVertical;
	private String idColumna;
	private String tipo;
	private String colorFondo;
	private List<EtiquetaDtoResponse> etiquetas;
	private List<ItemChecklistDtoResponse> checklist;

	/*
	 * GETTERS && SETTERS
	 */
	public String getIdTarea() { return idTarea; }
	public String getTitulo() { return titulo; }
	public String getDescripcion() { return descripcion; }
	public boolean isCompletada() { return completada; }
	public int getPosicionVertical() { return posicionVertical; }
	public String getIdColumna() { return idColumna; }
	public String getTipo() { return tipo; }
	public String getColorFondo() { return colorFondo; }
	public List<EtiquetaDtoResponse> getEtiquetas() { return etiquetas; }
	public List<ItemChecklistDtoResponse> getChecklist() { return checklist; }

	// Setters necesarios para Jackson y para tu lógica interna
	public void setIdTarea(String idTarea) { this.idTarea = idTarea; }
	public void setTitulo(String titulo) { this.titulo = titulo; }
	public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
	public void setCompletada(boolean completada) { this.completada = completada; }
	public void setPosicionVertical(int posicionVertical) { this.posicionVertical = posicionVertical; }
	public void setIdColumna(String idColumna) { this.idColumna = idColumna; }
	public void setTipo(String tipo) { this.tipo = tipo; }
	public void setColorFondo(String colorFondo) { this.colorFondo = colorFondo; }
	public void setEtiquetas(List<EtiquetaDtoResponse> etiquetas) { this.etiquetas = etiquetas; }
	public void setChecklist(List<ItemChecklistDtoResponse> checklist) { this.checklist = checklist; }

	/*
	 * MÉTODOS
	 */
	public TareaDtoResponse clonar() {
		TareaDtoResponse copia = new TareaDtoResponse();

		copia.setIdTarea(this.idTarea);
		copia.setTitulo(this.titulo);
		copia.setDescripcion(this.descripcion);
		copia.setCompletada(this.completada);
		copia.setPosicionVertical(this.posicionVertical);
		copia.setIdColumna(this.idColumna);
		copia.setTipo(this.tipo);
		copia.setColorFondo(this.colorFondo);

		if (this.etiquetas != null) {
			copia.setEtiquetas(new ArrayList<>(this.etiquetas));
		}

		if (this.checklist != null) {
			List<ItemChecklistDtoResponse> checklistCopia = new ArrayList<>();
			for (ItemChecklistDtoResponse item : this.checklist) {
				ItemChecklistDtoResponse itemCopia = new ItemChecklistDtoResponse();
				itemCopia.setIdItem(item.getIdItem());
				itemCopia.setContenido(item.getContenido());
				itemCopia.setCompletado(item.isCompletado());
				checklistCopia.add(itemCopia);
			}
			copia.setChecklist(checklistCopia);
		}

		return copia;
	}
}