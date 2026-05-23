package pds.loop.domain.model.plantilla;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlantillaTableroTest {

    @Test
    void creacionYListas() {
        ColumnaPlantilla c = new ColumnaPlantilla("ToDo", 0, 5);
        EtiquetaPlantilla e = new EtiquetaPlantilla("Imp", "#F00");
        TareaPlantilla t = new TareaPlantilla("Bienv", "desc", "ToDo", "#FFF");
        PlantillaTablero p = new PlantillaTablero("Plant1", List.of(c), List.of(e), List.of(t));

        assertEquals("Plant1", p.nombrePlantilla());
        assertEquals(1, p.columnas().size());
        assertEquals(c, p.columnas().get(0));
        assertEquals(1, p.etiquetas().size());
        assertEquals(1, p.tareasBienvenida().size());
    }
}