package pds.loop.domain.ports.input.requests.tarea;

public record EditarTareaSimpleCommand(
	    String tareaId,
	    String titulo,
	    String descripcion,
	    Boolean completada,
	    String colorFondo
) {}