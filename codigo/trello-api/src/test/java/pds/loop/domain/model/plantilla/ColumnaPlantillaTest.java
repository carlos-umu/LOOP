package pds.loop.domain.model.plantilla;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ColumnaPlantillaTest {

    @Test
    void creacionYAcceso() {
        ColumnaPlantilla c = new ColumnaPlantilla("Doing", 2, 10);
        assertEquals("Doing", c.nombre());
        assertEquals(2, c.posicion());
        assertEquals(10, c.limite());
    }
}