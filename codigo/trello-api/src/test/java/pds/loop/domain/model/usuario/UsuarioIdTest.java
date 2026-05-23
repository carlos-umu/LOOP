package pds.loop.domain.model.usuario;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioIdTest {

    @Test
    void equalsYHashCodeYGetter() {
        UsuarioId a = new UsuarioId("U1");
        UsuarioId b = new UsuarioId("U1");
        UsuarioId c = new UsuarioId("U2");

        assertEquals("U1", a.getId());
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }
}