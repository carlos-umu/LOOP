package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public abstract class TareaTest {
    protected Tarea tarea;

    // Las subclases decidirán qué tipo de tarea instanciar
    protected abstract Tarea crearTareaPrueba();

    @BeforeEach
    void setUp() {
        this.tarea = crearTareaPrueba();
    }

    @Test
    void testCambiarTitulo() {
        tarea.setTitulo("Nuevo Titulo");
        assertEquals("Nuevo Titulo", tarea.getTitulo());
    }

    @Test
    void testCambiarCompletada() {
        tarea.setCompletada(true);
        assertEquals(true, tarea.isCompletada());
    }

    @Test
    void testCambiarCompletada2() {
        tarea.setCompletada(false);
        assertEquals(false, tarea.isCompletada());
    }

    @Test
    void testAnadirYQuitarEtiquetas() {
        Etiqueta etiqueta = new Etiqueta(new EtiquetaId("E1"), "Urgente", "#FF0000");

        tarea.addEtiqueta(etiqueta);
        assertEquals(1, tarea.getEtiquetas().size());
        assertTrue(tarea.getEtiquetas().contains(etiqueta));

        tarea.removeEtiqueta(etiqueta);
        assertTrue(tarea.getEtiquetas().isEmpty());
    }

}