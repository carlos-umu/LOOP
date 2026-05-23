package pds.loop.domain.ports.input.requests.tarea;

import java.util.List;

import pds.loop.domain.ports.input.dto.ItemChecklistDTO;

public record EditarTareaChecklistCommand(
	    String tareaId,
	    String titulo,
	    String colorFondo,
	    List<ItemChecklistDTO> items // Lista completa para sincronización atómica
	) {}