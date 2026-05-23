package pds.loop.domain.ports.input.requests.columna;

public record CrearColumnaTareasCommand(String nombre,int posicionHorizontal,String tableroId,int limiteTareas) {}
