package pds.loop.domain.ports.output;

import pds.loop.domain.model.plantilla.PlantillaTablero;

public interface PlantillaRepository {

	PlantillaTablero obtenerPlantilla(String nombreFichero);

}