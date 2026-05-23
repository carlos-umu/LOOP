package pds.loop.domain.model.plantilla;

import java.util.List;

public record PlantillaTablero(
        String nombrePlantilla, 
        List<ColumnaPlantilla> columnas,
        List<EtiquetaPlantilla> etiquetas, 
        List<TareaPlantilla> tareasBienvenida
) {}