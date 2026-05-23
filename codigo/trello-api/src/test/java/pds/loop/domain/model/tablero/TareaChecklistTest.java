package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TareaChecklistTest extends TareaTest {

    @Override
    protected Tarea crearTareaPrueba() {
        return new TareaChecklist(new TareaId("T-CHK-1"), "Mi Checklist", false, "COL-1", "#FFFFFF");
    }

    @Test
    void testAddYBorrarItems() {
        TareaChecklist chk = (TareaChecklist) tarea;
        ItemChecklist item = new ItemChecklist("I-1", "Comprar leche", false);

        chk.addItem(item);
        assertEquals(1, chk.getItems().size());
        assertTrue(chk.getItems().contains(item));

        chk.removeItem(item);
        assertTrue(chk.getItems().isEmpty());
    }

    @Test
    void testCompletarTareaMarcaTodosLosItems() {
        TareaChecklist chk = (TareaChecklist) tarea;
        ItemChecklist i1 = new ItemChecklist("I-1", "Paso 1", false);
        ItemChecklist i2 = new ItemChecklist("I-2", "Paso 2", false);
        chk.addItem(i1);
        chk.addItem(i2);

        // Al marcar la tarea madre como completada...
        chk.setCompletada(true);

        // ...los hijos deberían marcarse también
        assertTrue(chk.isCompletada());
        assertTrue(i1.isCompletado(), "El ítem 1 debería estar completado");
        assertTrue(i2.isCompletado(), "El ítem 2 debería estar completado");
    }

    @Test
    void testSiSeMarcanTodosLosItemsSeMarcaLaTareaMadre() {
        TareaChecklist chk = (TareaChecklist) tarea;
        chk.addItem(new ItemChecklist("I-1", "Paso 1", false));
        chk.addItem(new ItemChecklist("I-2", "Paso 2", false));

        // Completamos el primero
        chk.actualizarEstadoItem("I-1", true);
        assertFalse(chk.isCompletada(), "La tarea no debe estar completada si falta un ítem");

        // Completamos el segundo (y último)
        chk.actualizarEstadoItem("I-2", true);
        assertTrue(chk.isCompletada(), "La tarea debe haberse completado automáticamente");
    }

    @Test
    void testSiSeDesmarcaUnItemSeDesmarcaLaTareaMadre() {
        TareaChecklist chk = (TareaChecklist) tarea;
        chk.addItem(new ItemChecklist("I-1", "Paso 1", false));
        chk.addItem(new ItemChecklist("I-2", "Paso 2", false));

        // Usamos tu método existente que pone la madre a true y propaga a los hijos
        chk.setCompletada(true);
        assertTrue(chk.isCompletada());
        assertTrue(chk.getItems().getFirst().isCompletado()); // Verificamos que los hijos están true

        // Ahora el usuario desmarca una sola casilla
        chk.actualizarEstadoItem("I-1", false);

        // Verificamos que la tarea madre reacciona
        assertFalse(chk.isCompletada(), "La tarea madre debe haberse desmarcado");
        assertTrue(chk.getItems().get(1).isCompletado(), "El otro ítem debe seguir marcado");
    }

}
