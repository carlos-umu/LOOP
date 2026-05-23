package pds.loop.domain.model.plantilla;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TareaPlantillaTest {

    @Test
    void creacionYAcceso() {
        TareaPlantilla t = new TareaPlantilla("Titulo","Desc","Col","#FFF");
        assertEquals("Titulo", t.titulo());
        assertEquals("Desc", t.descripcion());
        assertEquals("Col", t.nombreColumna());
        assertEquals("#FFF", t.colorFondo());
    }
}