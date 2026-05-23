package pds.loop.domain.ports.input.requests.tarea;

import java.util.List;

import pds.loop.domain.ports.input.dto.ItemChecklistDTO;

public record CrearTareaChecklistCommand(
		String nombre, 
		String colorFondo,
		List<ItemChecklistDTO> items
) {}