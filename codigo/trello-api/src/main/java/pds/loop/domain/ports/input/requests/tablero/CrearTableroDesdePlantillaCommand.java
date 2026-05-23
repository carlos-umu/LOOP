package pds.loop.domain.ports.input.requests.tablero;

public record CrearTableroDesdePlantillaCommand(
    String nombre, 
    String emailCreador, 
    String nombreFichero
) {}