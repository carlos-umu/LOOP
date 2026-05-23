package pds.loop.domain.model.usuario;

import org.junit.jupiter.api.Test;
import pds.loop.domain.exceptions.DatoInvalidoException;
import pds.loop.domain.exceptions.ReglaNegocioViolacionException;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {
    
    @Test
    void testCreacionEmail() {
        String emailValue = "test@um.es";
        Email email = Email.of(emailValue);
        assertNotNull(email);
        assertEquals(emailValue, email.value());
    }

    @Test
    void testEmailEquality() {
        Email email1 = Email.of("test@um.es");
        Email email2 = Email.of("test@um.es");
        assertEquals(email1, email2);
    }

    @Test
    void testEmailInequality() {
        Email email1 = Email.of("test@um.es");
        Email email2 = Email.of("another@um.es");
        assertNotEquals(email1, email2);
    }

    @Test
    void testEmailNuloLanzaExcepcion() {
        DatoInvalidoException exception = assertThrows(
                DatoInvalidoException.class,
                () -> Email.of(null)
        );
        assertEquals("El email no puede estar vacío", exception.getMessage());
    }

    @Test
    void testEmailVacioOEnBlancoLanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> Email.of(""));
        assertThrows(DatoInvalidoException.class, () -> Email.of("   "));
    }

    @Test
    void testEmailNoTerminaEnUmLanzaExcepcion() {
        ReglaNegocioViolacionException exception1 = assertThrows(
                ReglaNegocioViolacionException.class,
                () -> Email.of("alumno@gmail.com")
        );
        assertEquals("El email debe pertenecer al dominio @um.es", exception1.getMessage());

        // Comprobación extra: que no cuele si tiene "um.es" pero no al final
        assertThrows(ReglaNegocioViolacionException.class, () -> Email.of("alumno@um.es.com"));

        // Comprobación extra: falta el arroba
        assertThrows(ReglaNegocioViolacionException.class, () -> Email.of("alumnoum.es"));
    }

    @Test
    void testEmailSeFormateaCorrectamente() {
        // Verifica que se aplica el .trim() y el .toLowerCase() correctamente
        Email email = Email.of("  ALUMNO.PRUEBA@UM.ES  ");

        assertEquals("alumno.prueba@um.es", email.value());
    }
}