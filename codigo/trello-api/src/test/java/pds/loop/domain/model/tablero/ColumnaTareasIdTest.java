package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ColumnaTareasIdTest {

    @Test
    void equalsHashCodeGetter() {
        ColumnaTareasId a = new ColumnaTareasId("C1");
        ColumnaTareasId b = new ColumnaTareasId("C1");
        ColumnaTareasId c = new ColumnaTareasId("C2");

        assertEquals("C1", a.getId());
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }
}