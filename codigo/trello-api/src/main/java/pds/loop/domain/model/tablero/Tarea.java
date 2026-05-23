package pds.loop.domain.model.tablero;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Tarea {

	/*
	 * PROPIEDADES
	 */

	private TareaId idTarea;
	private String titulo;
	private Boolean completada;
	private String idColumna;
	private List<Etiqueta> etiquetas;
	private String colorFondo;
	
	/*
	 * CONSTRUCTOR
	 */

	protected Tarea(TareaId idTarea, String titulo, Boolean completada, String columnaId, String colorFondo) {
        this.idTarea = idTarea;
        this.titulo = titulo;
        this.completada = completada;
		this.idColumna = columnaId;
        this.etiquetas = new ArrayList<>();
        this.colorFondo = colorFondo;
    }

	/*
	 * GETTERS && SETTERS
	 */

	public TareaId getIdTarea() {
		return idTarea;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public Boolean isCompletada() {
		return completada;
	}

	public void setCompletada(Boolean completada) {
		this.completada = completada;
	}

	public String getIdColumna() {
		return idColumna;
	}

	public void setIdColumna(String idColumna){
		this.idColumna = idColumna; // necesario para que al mover tarea, se actualice la columna en la que está
	}

	public void addEtiqueta(Etiqueta etiqueta) {
		this.etiquetas.add(etiqueta);
	}

	public void removeEtiqueta(Etiqueta etiqueta) {
		this.etiquetas.remove(etiqueta);
	}

	public String getColorFondo() {
		return colorFondo;
	}

	public void setColorFondo(String colorFondo) {
		this.colorFondo = colorFondo;
	}

	public List<Etiqueta> getEtiquetas() {
		return etiquetas;
	}

	/*
	 * HASHCODE && EQUALS
	 */

	@Override
	public int hashCode() {
		return Objects.hash(idTarea);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Tarea other = (Tarea) obj;
		return Objects.equals(idTarea, other.idTarea);
	}

}
