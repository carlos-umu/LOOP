package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TipoTareaTest {

    @Test
    void enumValuesExist() {
        assertEquals(TipoTarea.SIMPLE, TipoTarea.valueOf("SIMPLE"));
        assertEquals(TipoTarea.CHECKLIST, TipoTarea.valueOf("CHECKLIST"));
    }
}