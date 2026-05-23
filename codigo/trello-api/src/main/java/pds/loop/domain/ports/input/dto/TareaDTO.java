package pds.loop.domain.ports.input.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.validation.constraints.NotBlank;

public record TareaDTO(String idTarea, @NotBlank String titulo, String descripcion, Boolean completada,
		String idColumna, List<EtiquetaDTO> etiquetas, String tipo, String colorFondo, List<ItemChecklistDTO> checklist) {
	public TareaDTO() {
		this(null, null, null, null, null, new ArrayList<>(), null, null,  new ArrayList<>());
	}

	/*
	 * GETTERS && SETTERS
	 */

	public String getIdTarea() {
		return idTarea;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public Boolean getCompletada() {
		return completada;
	}

	public String getIdColumna() {
		return idColumna;
	}

	public List<EtiquetaDTO> getEtiquetas() {
		return etiquetas;
	}

	public String getTipo() {
		return tipo;
	}

	public String getColorFondo() {
		return colorFondo;
	}

	public List<ItemChecklistDTO> getChecklist() { 
		return checklist; 
	}
	/*
	 * HASHCODE && EQUALS
	 */

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof TareaDTO other))
			return false;
		return Objects.equals(idTarea, other.idTarea);
	}

	@Override
	public int hashCode() {
		return Objects.hash(idTarea);
	}
}