package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemChecklistTest {

    @Test
    void gettersSettersEqualsHashCode() {
        ItemChecklist i = new ItemChecklist("I1", "Contenido", false);
        assertEquals("I1", i.getIdItem());
        assertEquals("Contenido", i.getContenido());
        assertFalse(i.isCompletado());

        i.setContenido("Nuevo");
        i.setCompletado(true);

        assertEquals("Nuevo", i.getContenido());
        assertTrue(i.isCompletado());

        ItemChecklist j = new ItemChecklist("I1", "Otra", false);
        assertEquals(i, j);
        assertEquals(i.hashCode(), j.hashCode());
    }
}