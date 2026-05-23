package pds.loop.domain.ports.input.requests.etiqueta;

public record EditarEtiquetaCommand(String idEtiqueta, String nombre, String color) {
}