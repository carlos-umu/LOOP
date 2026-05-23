package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TareaSimpleTest extends TareaTest {

    @Override
    protected Tarea crearTareaPrueba() {
        // Instanciamos la tarea concreta para que la clase padre pase sus tests
        return new TareaSimple(new TareaId("Simple1"), "Mi Tarea Simple", "Descripción inicial", false, "COL-1", "#FFFFFF");
    }

    @Test
    void testCambiarDescripcion() {
        // Hacemos cast para acceder a los métodos específicos
        TareaSimple simple = (TareaSimple) tarea;

        simple.setDescripcion("Descripción editada");

        assertEquals("Descripción editada", simple.getDescripcion());
    }
}