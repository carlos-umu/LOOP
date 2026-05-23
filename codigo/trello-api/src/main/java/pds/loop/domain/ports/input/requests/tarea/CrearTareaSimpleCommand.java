package pds.loop.domain.ports.input.requests.tarea;

public record CrearTareaSimpleCommand(
		String nombre, 
		String descripcion,
		String colorFondo
) {}