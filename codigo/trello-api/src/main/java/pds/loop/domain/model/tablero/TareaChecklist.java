package pds.loop.domain.model.tablero;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TareaChecklist extends Tarea {

	private List<ItemChecklist> items;

	public TareaChecklist(TareaId idTarea, String titulo, Boolean completada, String columnaId,
			String colorFondo) {
		super(idTarea, titulo, completada, columnaId, colorFondo);
		this.items = new ArrayList<>();
	}

	public List<ItemChecklist> getItems() {
		return items;
	}

	public void addItem(ItemChecklist item) {
		this.items.add(item);
	}

	public void removeItem(ItemChecklist item) {
		this.items.remove(item);
	}

	@Override
	public void setCompletada(Boolean completada) {
		if (Objects.equals(this.isCompletada(), completada)) {
			return;
		}
		super.setCompletada(completada);
		if (this.items != null) {
			for (ItemChecklist item : this.items) {
				item.setCompletado(completada);
			}
		}
	}

	public void actualizarEstadoItem(String idItem, boolean completado) {
		this.items.stream().filter(item -> item.getIdItem().equals(idItem)).findFirst().ifPresent(item -> {
			item.setCompletado(completado);
			evaluarEstadoGlobal(); // Después de cambiar el ítem, evaluamos a la madre
		});
	}

	public void evaluarEstadoGlobal() {
		if (this.items == null || this.items.isEmpty())
			return;

		boolean todosCompletados = this.items.stream().allMatch(ItemChecklist::isCompletado);

		super.setCompletada(todosCompletados);
	}

	@Override
	public boolean equals(Object obj) {
		return super.equals(obj);
	}

	@Override
	public int hashCode() {
		return super.hashCode();
	}
}