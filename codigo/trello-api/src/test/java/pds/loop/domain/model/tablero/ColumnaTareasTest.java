package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pds.loop.domain.exceptions.DatoInvalidoException;
import pds.loop.domain.exceptions.LimiteTareasExcedidoException;
import pds.loop.domain.exceptions.ReglaNegocioViolacionException;

import static org.junit.jupiter.api.Assertions.*;

class ColumnaTareasTest {

    // Declaramos las variables a nivel de clase para que todos los tests las vean
    private ColumnaTareasId colId;
    private ColumnaTareas columna;

    @BeforeEach
    void setUp() {
        // Inicializamos los objetos antes de cada test
        colId = new ColumnaTareasId("c1");
        columna = new ColumnaTareas(colId, "To Do", 0, "tablero-1", 100);
    }

    /* ---------------------------------------------------------
     * TESTS DE CREACIÓN
     * --------------------------------------------------------- */

    @Test
    void crearColumnaNombreVacioLanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () ->
                new ColumnaTareas(colId, "", 0, "tablero-1", 100)
        );
    }

    @Test
    void crearColumnaConLimiteNegativoLanzaExcepcion() {
        assertThrows(ReglaNegocioViolacionException.class, () ->
                new ColumnaTareas(colId, "To Do", 0, "tablero-1", -5)
        );
    }

    @Test
    void crearColumnaPosicionNegativaLanzaExcepcion() {
        // Aquí faltaba cerrar el paréntesis final ")"
        assertThrows(ReglaNegocioViolacionException.class, () ->
                new ColumnaTareas(colId, "To Do", -1, "tablero-1", 100)
        );
    }

    /* ---------------------------------------------------------
     * TESTS DE EDICIÓN (Probando la entidad directamente)
     * --------------------------------------------------------- */

    @Test
    void cambiarNombreColumnaCorrectamente() {
        columna.setNombre("Haciendo");
        assertEquals("Haciendo", columna.getNombre());
    }

    @Test
    void cambiarNombreConNombreVacioLanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> columna.setNombre("   "));
    }

    @Test
    void cambiarNombreConNombreVacioLanzaExcepcionV2() {
        assertThrows(DatoInvalidoException.class, () -> columna.setNombre(""));
    }

    /* ---------------------------------------------------------
     * TESTS DE LÍMITES DE TAREAS
     * --------------------------------------------------------- */

    @Test
    void anadirTareaLanzaExcepcionSiColumnaEstaLlena() {
        // Creamos una columna con límite estricto de 1 tarea
        ColumnaTareas columnaEstricta = new ColumnaTareas(colId, "Bloqueada", 0, "tablero-1", 1);

        // Creamos un par de tareas "falsas" (Mocks) para no tener que instanciar toda la lógica de Tarea
        Tarea tarea1 = Mockito.mock(Tarea.class);
        Tarea tarea2 = Mockito.mock(Tarea.class);

        // Añadimos la primera tarea (debería funcionar bien)
        columnaEstricta.addTarea(tarea1);

        // Intentamos añadir la segunda tarea y verificamos que salta la excepción
        assertThrows(LimiteTareasExcedidoException.class, () ->
                columnaEstricta.addTarea(tarea2)
        );
    }
}