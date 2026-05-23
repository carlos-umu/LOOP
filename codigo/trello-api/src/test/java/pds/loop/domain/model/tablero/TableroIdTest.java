package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TableroIdTest {

    @Test
    void equalsHashCodeGetter() {
        TableroId a = new TableroId("B1");
        TableroId b = new TableroId("B1");
        TableroId c = new TableroId("B2");

        assertEquals("B1", a.getId());
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }
}