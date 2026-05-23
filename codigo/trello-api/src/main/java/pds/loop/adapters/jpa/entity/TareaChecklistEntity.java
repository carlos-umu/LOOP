package pds.loop.adapters.jpa.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

/**
 * ENTIDAD JPA (Persistencia) - Capa de Infraestructura / Adaptadores
 * 
 * Esta clase representa la tabla "TAREAS_CHECKLIST" en la base de datos y se
 * utiliza por los repositorios JPA y mappers para persistir.
 */

@Entity
@DiscriminatorValue("CHECKLIST")
public class TareaChecklistEntity extends TareaEntity {

	/*
	 * PROPIEDADES
	 */

	@OneToMany(mappedBy = "tareaChecklist", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ItemChecklistEntity> items = new ArrayList<>();

	/*
	 * CONSTRUCTORES
	 */

	public TareaChecklistEntity() {
		super();
	}

	/*
	 * GETTERS & SETTERS
	 */

	public List<ItemChecklistEntity> getItems() {
		return items;
	}

	public void setItems(List<ItemChecklistEntity> items) {
		this.items = items;
	}

	/*
	 * MÉTODOS
	 */

	public void addItem(ItemChecklistEntity item) {
		items.add(item);
		item.setTareaChecklist(this);
	}
	
	@Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TareaChecklistEntity)) return false;
        if (!super.equals(o)) return false; 

        TareaChecklistEntity that = (TareaChecklistEntity) o;
        return items != null ? items.equals(that.items) : that.items == null;
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (items != null ? items.hashCode() : 0);
        return result;
    }
}