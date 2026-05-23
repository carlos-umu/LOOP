package pds.loop.adapters.jpa.entity;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * ENTIDAD JPA (Persistencia) - Capa de Infraestructura / Adaptadores
 * 
 * Esta clase representa la tabla "ITEMS_CHECKLIST" en la base de datos y se
 * utiliza por los repositorios JPA y mappers para persistir.
 */

@Entity(name = "ITEMS_CHECKLIST")
@Table(name = "ITEMS_CHECKLIST")
public class ItemChecklistEntity {

	/*
	 * PROPIEDADES
	 */

	@Id
	@Column(name = "ID_ITEM", nullable = false, updatable = false)
	private String idItem;

	@Column(name = "CONTENIDO", nullable = false)
	private String contenido;

	@Column(name = "COMPLETADO", nullable = false)
	private boolean completado;

	// Relación N:1 -> Muchos items pertenecen a 1 TareaChecklist
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ID_TAREA_FK", nullable = false)
	private TareaChecklistEntity tareaChecklist;

	/*
	 * CONSTRUCTORES
	 */
	public ItemChecklistEntity() {
	}

	public ItemChecklistEntity(String idItem, String contenido, boolean completado,
			TareaChecklistEntity tareaChecklist) {
		this.idItem = idItem;
		this.contenido = contenido;
		this.completado = completado;
		this.tareaChecklist = tareaChecklist;
	}

	/*
	 * GETTERS & SETTERS
	 */
	public String getIdItem() {
		return idItem;
	}

	public void setIdItem(String idItem) {
		this.idItem = idItem;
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

	public TareaChecklistEntity getTareaChecklist() {
		return tareaChecklist;
	}

	public void setTareaChecklist(TareaChecklistEntity tareaChecklist) {
		this.tareaChecklist = tareaChecklist;
	}

	/*
	 * HASHCODE & EQUALS
	 */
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
		ItemChecklistEntity other = (ItemChecklistEntity) obj;
		return Objects.equals(idItem, other.idItem);
	}
}