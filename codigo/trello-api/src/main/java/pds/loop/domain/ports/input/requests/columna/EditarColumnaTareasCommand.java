package pds.loop.domain.ports.input.requests.columna;

public record EditarColumnaTareasCommand(String idColumna, String nombreColumna, int posicionHorizontal,
		int limiteTareas,String columnaOrigenPermitida) {

}