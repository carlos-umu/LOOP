package pds.loop.domain.model.usuario;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CodigoLoginTest {

    @Test
    void recordAccesors() {
        LocalDateTime exp = LocalDateTime.now().plusMinutes(15);
        CodigoLogin c = new CodigoLogin("ABC123", exp);
        assertEquals("ABC123", c.codigo());
        assertEquals(exp, c.fechaExpiracion());
    }
}
