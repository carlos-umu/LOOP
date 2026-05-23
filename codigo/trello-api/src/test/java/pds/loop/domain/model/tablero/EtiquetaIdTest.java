package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EtiquetaIdTest {

    @Test
    void equalsHashCodeGetter() {
        EtiquetaId a = new EtiquetaId("E1");
        EtiquetaId b = new EtiquetaId("E1");
        EtiquetaId c = new EtiquetaId("E2");

        assertEquals("E1", a.getId());
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }
}