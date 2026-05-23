package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EtiquetaTest {

    @Test
    @DisplayName("Constructor y Getters - Debe instanciar correctamente la etiqueta")
    void constructorYGettersDebeFuncionarCorrectamente() {
        // Arrange
        EtiquetaId id = new EtiquetaId("E1");
        String nombre = "Prioridad Alta";
        String color = "#FF0000";

        // Act
        Etiqueta etiqueta = new Etiqueta(id, nombre, color);

        // Assert
        assertEquals(id, etiqueta.getIdEtiqueta());
        assertEquals(nombre, etiqueta.getNombre());
        assertEquals(color, etiqueta.getColor());
    }

    @Test
    @DisplayName("Setters - Debe permitir modificar nombre y color")
    void settersDebePermitirModificaciones() {
        // Arrange
        Etiqueta etiqueta = new Etiqueta(new EtiquetaId("E1"), "Original", "#000");

        // Act
        etiqueta.setNombre("Modificado");
        etiqueta.setColor("#FFF");

        // Assert
        assertEquals("Modificado", etiqueta.getNombre());
        assertEquals("#FFF", etiqueta.getColor());
    }

    @Test
    @DisplayName("Equals y HashCode - Dos etiquetas con mismo ID deben ser iguales")
    void equalsDebeCompararPorId() {
        // Arrange
        EtiquetaId idComun = new EtiquetaId("ID-UNICO");
        Etiqueta e1 = new Etiqueta(idComun, "Urgente", "#FF0000");
        Etiqueta e2 = new Etiqueta(idComun, "Hacer pronto", "#0000FF"); // Diferente nombre/color
        Etiqueta e3 = new Etiqueta(new EtiquetaId("OTRO-ID"), "Urgente", "#FF0000");

        // Assert
        assertEquals(e1, e2, "Deben ser iguales porque comparten el mismo ID");
        assertNotEquals(e1, e3, "No deben ser iguales porque tienen IDs diferentes");
        assertEquals(e1.hashCode(), e2.hashCode(), "El HashCode debe ser idéntico para el mismo ID");
    }

    @Test
    @DisplayName("Equals - Verificaciones de seguridad (null y clase distinta)")
    void equalsDebeSerRobusto() {
        Etiqueta etiqueta = new Etiqueta(new EtiquetaId("E1"), "Nombre", "#000");

        assertNotEquals(null, etiqueta);
        assertNotEquals("Soy un String", etiqueta);
        assertEquals(etiqueta, etiqueta); // Referencia idéntica
    }
}