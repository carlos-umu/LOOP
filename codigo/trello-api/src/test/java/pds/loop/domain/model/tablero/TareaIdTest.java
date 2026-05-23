package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TareaIdTest {

    @Test
    void equalsHashCodeGetter() {
        TareaId a = new TareaId("T1");
        TareaId b = new TareaId("T1");
        TareaId c = new TareaId("T2");

        assertEquals("T1", a.getId());
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }
}