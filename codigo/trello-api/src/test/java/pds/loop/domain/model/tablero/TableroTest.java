package pds.loop.domain.model.tablero;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pds.loop.domain.exceptions.*;
import pds.loop.domain.ports.input.dto.ItemChecklistDTO;
import pds.loop.domain.ports.input.requests.tarea.CrearTareaChecklistCommand;
import pds.loop.domain.ports.input.requests.tarea.CrearTareaSimpleCommand;
import pds.loop.domain.ports.input.requests.tarea.EditarTareaChecklistCommand;
import pds.loop.domain.ports.input.requests.tarea.EditarTareaSimpleCommand;

import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class TableroTest {

    private Tablero tablero;
    private TableroId idTablero;
    private ColumnaTareasId columnaIdPrueba;

    @BeforeEach
    void setUp() {
        idTablero = new TableroId("id-prueba");
        tablero = Tablero.crearNuevo(idTablero, "Mi Tablero", "url-prueba", "andres.m.p@um.es");
        tablero.addColumna("to do", 0, 100);
        columnaIdPrueba = tablero.getColumnas().getFirst().getIdColumna(); // id de la columna "to Do"
    }

    // ==============================================================================================
    // 1. TESTS PROPIOS DEL TABLERO (Creación, Identidad y Edición básica)
    // ==============================================================================================

    @Test
    void testCreacionTablero() {
        assertNotNull(tablero);
        assertEquals(idTablero, tablero.getIdTablero());
        assertEquals("Mi Tablero", tablero.getNombreTablero());
        assertFalse(tablero.isBloqueadoTablero());
        assertFalse(tablero.getColumnas().isEmpty()); // Ahora tiene una columna por setUp
        assertEquals(2, tablero.getColumnas().size()); // se le suma la columna "FINALIZADAS"
    }

    @Test
    void testDosTablerosConMismoIdSonLaMismaEntidad() {
        TableroId mismoId = new TableroId("id-unico");
        Tablero tablero1 = Tablero.crearNuevo(mismoId, "Tablero A", "url-1", "propietario@um.es");
        Tablero tablero2 = Tablero.crearNuevo(mismoId, "Tablero B", "url-2", "propietario@um.es");

        assertEquals(tablero1.getIdTablero(), tablero2.getIdTablero());
        assertEquals(tablero1, tablero2);
    }

    @Test
    void testCambiarNombreTableroConNombreVacioLanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> tablero.setNombreTablero("   "));
    }

    @Test
    void testCambiarNombreTableroConNombreVacioLanzaExcepcionV2() {
        assertThrows(DatoInvalidoException.class, () -> tablero.setNombreTablero(""));
    }

    @Test
    void testBloquearTablero() {
        tablero.setBloqueadoTablero(true);
        assertTrue(tablero.isBloqueadoTablero());
    }

    @Test
    void testCambiarNombreTableroEnTableroBloqueadoLanzaExcepcion() {
        tablero.setBloqueadoTablero(true);
        assertThrows(TableroBloqueadoException.class, () -> tablero.setNombreTablero("Nuevo Nombre"));
    }

    @Test
    void testListasSonMutablesTrasReconstruccionDesdeMapper() {
        List<ColumnaTareas> columnasInmutables = List.of(
                new ColumnaTareas(new ColumnaTareasId("C1"), "Inmutable", 0, idTablero.getId(), 0)
        );
        List<Etiqueta> etiquetasInmutables = List.of(
                new Etiqueta(new EtiquetaId("E1"), "Tag1", "#000000")
        );

        // Reconstruimos el tablero (como hace el TableroMapper.toModel)
        Tablero tableroReconstruido = Tablero.reconstruir(
                idTablero,
                "Tablero Reconstruido",
                "url",
                "propietario@um.es",
                false,
                columnasInmutables,
                etiquetasInmutables
        );

        // Intentamos añadir elementos.
        // Si el constructor no hizo new ArrayList(columnas/etiquetas), aquí saltará UnsupportedOperationException
        assertDoesNotThrow(() -> {
            tableroReconstruido.addColumna("Nueva Columna", 1, 10);
        }, "La lista de columnas debería haber sido convertida a mutable en el constructor");

        assertDoesNotThrow(() -> {
            tableroReconstruido.addEtiqueta("Nueva Etiqueta", "#FFFFFF");
        }, "La lista de etiquetas debería haber sido convertida a mutable en el constructor");

        // Verificamos que ahora tienen el tamaño correcto (el inicial + el nuevo)
        assertEquals(2, tableroReconstruido.getColumnas().size());
        assertEquals(2, tableroReconstruido.getEtiquetas().size());
    }

    // ==============================================================================================
    // 2. TESTS DE COLUMNAS (Añadir, Editar, Mover y Eliminar)
    // ==============================================================================================

    @Test
    void testAnadirColumnaExitosa() {
        tablero.addColumna("Doing", 1, 100);
        assertEquals(3, tablero.getColumnas().size()); // columna "FINALIZADAS" tb
        assertTrue(tablero.getColumnas().stream().anyMatch(columna -> columna.getNombre().equals("Doing")));
    }

    @Test
    void testAnadirColumnaEnPosicionOcupadaDesplazaLasDemasALaDerecha() {
        // PREPARACIÓN
        // Por el setUp ya tenemos "to do" (índice 0) y "Finalizadas" (índice 1).
        // Añadimos "Doing" en la posición 1.
        tablero.addColumna("Doing", 1, 100);

        // Estado actual: [to do, Doing, Finalizadas]
        assertEquals("Doing", tablero.getColumnas().get(1).getNombre());

        // Añadimos "Urgente" forzando la posición 1 (¡Justo donde está Doing!)
        tablero.addColumna("Urgente", 1, 50);

        // VERIFICACIÓN
        List<ColumnaTareas> columnasActuales = tablero.getColumnas();

        // Verificamos que ahora hay 4 columnas (ninguna se ha borrado/sobrescrito)
        assertEquals(4, columnasActuales.size(), "Debe haber 4 columnas en total");

        // Verificamos el nuevo orden exacto: [to do, Urgente, Doing, Finalizadas]
        assertEquals("to do", columnasActuales.get(0).getNombre(), "El índice 0 sigue siendo 'to do'");
        assertEquals("Urgente", columnasActuales.get(1).getNombre(), "La nueva columna 'Urgente' ocupó el índice 1");
        assertEquals("Doing", columnasActuales.get(2).getNombre(), "'Doing' se ha desplazado a salvo al índice 2");
        assertEquals(tablero.getColumnaFinalizadas().getNombre(), columnasActuales.get(3).getNombre(), "Finalizadas se mantiene al final");
    }

    @Test
    void testAnadirColumnaConNombreDuplicadoLanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> tablero.addColumna("To Do", 1, 100));
    }

    @Test
    void testAnadirColumnaPosicionNegativaLanzaExcepcion() {
        assertThrows(ReglaNegocioViolacionException.class, () ->
            tablero.addColumna("a", -1, 100)
        );
    }

    @Test
    void testAnadirColumnaNombreVacioLanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () ->
            tablero.addColumna("", 0, 100)
        );
    }

    @Test
    void testAnadirColumnaLimiteNegativoLanzaExcepcion() {
        assertThrows(ReglaNegocioViolacionException.class, () ->
            tablero.addColumna("a", 0, -100)
        );
    }

    @Test
    void testUpdateColumnaNombreExitosa() {
        // Definimos el nuevo nombre
        String nuevoNombre = "Tareas Pendientes";

        // Ejecutamos la acción sobre el ID específico que creamos en el setUp

        tablero.editarColumna(columnaIdPrueba, nuevoNombre, 0, null);
        // Buscamos la columna por su ID dentro de la lista del tablero
        ColumnaTareas columnaActualizada = tablero.getColumnas().stream()
                .filter(c -> c.getIdColumna().equals(columnaIdPrueba))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No se encontró la columna que se pretendía actualizar"));

        // Verificamos que el nombre ha cambiado en esa columna específicamente
        assertEquals(nuevoNombre, columnaActualizada.getNombre());
    }

    @Test
    void testUpdateColumnaNombreConNombreNuloLanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> tablero.editarColumna(columnaIdPrueba, null, 0, null));
    }

    @Test
    void testUpdateColumnaNombreConNombreDuplicadoLanzaExcepcion() {
        tablero.addColumna("Doing", 1, 100);

        assertThrows(AtributoDuplicadoException.class, () -> tablero.editarColumna(columnaIdPrueba, "Doing", 0, null));
    }

    @Test
    void testUpdateColumnaNombreConNombreVacioLanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () ->
            tablero.editarColumna(columnaIdPrueba, "   ", 0, null)
        );
    }

    @Test
    void testUpdateColumnaNombreConNombreVacioLanzaExcepcionV2() {
        assertThrows(DatoInvalidoException.class, () ->
            tablero.editarColumna(columnaIdPrueba, "", 0, null)
        );
    }

    @Test
    void testUpdateColumnaNombreColumnaNoEncontradaLanzaExcepcion() {
        ColumnaTareasId idNoExistente = new ColumnaTareasId("col-999");
        assertThrows(EntidadNoEncontradaException.class, () -> tablero.editarColumna(idNoExistente, "Nombre Inexistente", 0, null));
    }

    @Test
    void testMoverColumnaCambiaElOrdenEnLaLista() {
        // Estado inicial tras setUp: [to do, Finalizadas]

        // Añadimos "Doing" en la posición 1 (para que Finalizadas siga al final)
        // Estado tras añadir: [to do, Doing, Finalizadas]
        tablero.addColumna("Doing", 1, 100);
        ColumnaTareasId idCol2 = tablero.getColumnas().get(1).getIdColumna();

        // Movemos "Doing" (que está en la 1) a la posición 0
        // Estado esperado: [Doing, to do, Finalizadas]
        tablero.moverColumna(idCol2, 0);

        // Verificaciones
        assertEquals(idCol2.getId(), tablero.getColumnas().get(0).getIdColumna().getId(),
                "La columna 'Doing' debería estar ahora en la posición 0");

        assertEquals(columnaIdPrueba.getId(), tablero.getColumnas().get(1).getIdColumna().getId(),
                "La columna 'To Do' debería haberse desplazado a la posición 1");

        assertEquals("Finalizadas", tablero.getColumnas().get(2).getNombre(),
                "La columna 'Finalizadas' siempre debe ser la última");
    }

    @Test
    void editarPosicionColumnaDesplazaLasOtrasCorrectamente() {
        // PREPARACIÓN
        // Orden inicial: [to do, Doing, Done, Finalizadas]
        tablero.addColumna("Doing", 1, 100);
        ColumnaTareas colDone = tablero.addColumna("Done", 2, 100);

        // Movemos "Done" (que está en la posición 2) al principio (posición 0)
        tablero.moverColumna(colDone.getIdColumna(), 0);

        // VERIFICACIÓN
        // Orden esperado ahora: [Done, to do, Doing, Finalizadas]
        List<ColumnaTareas> columnasActuales = tablero.getColumnas();

        assertEquals(4, columnasActuales.size(), "Debe seguir habiendo 4 columnas");

        assertEquals("Done", columnasActuales.get(0).getNombre(), "'Done' se ha movido al principio (índice 0)");
        assertEquals("to do", columnasActuales.get(1).getNombre(), "'to do' se ha desplazado a la derecha (índice 1)");
        assertEquals("Doing", columnasActuales.get(2).getNombre(), "'Doing' se ha desplazado a la derecha (índice 2)");
        assertEquals(tablero.getColumnaFinalizadas().getNombre(), columnasActuales.get(3).getNombre(), "Finalizadas se mantiene inamovible al final");
    }

    @Test
    void testMoverColumnaQueNoExisteLanzaExcepcion() {
        ColumnaTareasId idNoExistente = new ColumnaTareasId("col-fantasma");

        assertThrows(EntidadNoEncontradaException.class, () ->
                tablero.moverColumna(idNoExistente, 0)
        );
    }

    @Test
    void testEliminarColumnaExitoso() {
        tablero.removeColumna(columnaIdPrueba);
        assertEquals(1, tablero.getColumnas().size()); // Está la columna "FINALIZADAS"
    }

    @Test
    void eliminarColumnaReordenaLasDemasEnLaLista() {
        // PREPARACIÓN
        // Por el setUp ya tenemos "to do" en la pos 0 y "Finalizadas" al final.
        // Vamos a meter dos en medio para tener el orden: [to do, Doing, Done, Finalizadas]
        ColumnaTareas colDoing = tablero.addColumna("Doing", 1, 100);
        tablero.addColumna("Done", 2, 100);

        // Comprobación inicial
        assertEquals(4, tablero.getColumnas().size());
        assertEquals("to do", tablero.getColumnas().get(0).getNombre());
        assertEquals("Doing", tablero.getColumnas().get(1).getNombre());
        assertEquals("Done", tablero.getColumnas().get(2).getNombre());

        // Borramos la que está en medio ("Doing")
        tablero.removeColumna(colDoing.getIdColumna());

        // VERIFICACIÓN
        // Al borrar el elemento 1, el elemento 2 ("Done") debe haberse desplazado a la izquierda (índice 1)
        List<ColumnaTareas> columnasActuales = tablero.getColumnas();

        assertEquals(3, columnasActuales.size(), "Deberían quedar 3 columnas");
        assertEquals("to do", columnasActuales.get(0).getNombre(), "La posición 0 sigue siendo 'to do'");
        assertEquals("Done", columnasActuales.get(1).getNombre(), "La posición 1 ahora debería ser 'Done' (se ha reordenado)");
        assertEquals(tablero.getColumnaFinalizadas().getNombre(), columnasActuales.get(2).getNombre(), "Finalizadas debe seguir siendo la última");
    }

    @Test
    void testEliminarColumnaInexistenteLanzaExcepcion() {
        ColumnaTareasId idInexistente = new ColumnaTareasId("no-existe");

        assertThrows(EntidadNoEncontradaException.class, () ->
                tablero.removeColumna(idInexistente)
        );
    }

    @Test
    void testAnadirColumnaEnTableroBloqueadoLanzaExcepcion() {
        tablero.setBloqueadoTablero(true);

        assertThrows(TableroBloqueadoException.class, () -> tablero.addColumna("Done", 0, 100));
    }

    @Test
    void testUpdateColumnaNombreEnTableroBloqueadoLanzaExcepcion() {
        tablero.setBloqueadoTablero(true);
        assertThrows(TableroBloqueadoException.class, () -> tablero.editarColumna(columnaIdPrueba, "Nuevo Nombre", 0, null));
    }

    @Test
    void testMoverColumnaEnTableroBloqueadoNoLanzaExcepcion() {
        tablero.setBloqueadoTablero(true);
        assertDoesNotThrow(() -> tablero.moverColumna(columnaIdPrueba, 1));
    }

    @Test
    void testEliminarColumnaEnTableroBloqueadoLanzaExcepcion() {
        tablero.setBloqueadoTablero(true);
        assertThrows(TableroBloqueadoException.class, () ->
                tablero.removeColumna(columnaIdPrueba)
        );
    }

    // ==============================================================================================
    // 3. TESTS DE TAREAS (Creación, Estados y Movimientos entre columnas)
    // ==============================================================================================

    @Test
    void testAnadirTareaConNombreDuplicadoLanzaExcepcion() {
        // Creamos la primera tarea normalmente
        tablero.addTareaSimple(
                columnaIdPrueba,
                new CrearTareaSimpleCommand("Tarea Super Importante", "Descripción 1", "#FFFFFF")
        );

        // Preparamos un comando para crear OTRA tarea, pero con el MISMO nombre
        CrearTareaSimpleCommand cmdDuplicado = new CrearTareaSimpleCommand(
                "Tarea Super Importante", // Mismo nombre
                "Descripción totalmente distinta",
                "#000000"
        );

        // Verificamos que el Tablero detecta el duplicado y lanza la excepción
        assertThrows(ReglaNegocioViolacionException.class, () ->
                tablero.addTareaSimple(columnaIdPrueba, cmdDuplicado)
        );
    }

    @Test
    void testEditarTareaConNombreDeOtraTareaExistenteLanzaExcepcion() {
        // Creamos dos tareas distintas
        tablero.addTareaSimple(
                columnaIdPrueba,
                new CrearTareaSimpleCommand("Tarea A", "Desc A", "#FFFFFF")
        );

        Tarea tarea2 = tablero.addTareaSimple(
                columnaIdPrueba,
                new CrearTareaSimpleCommand("Tarea B", "Desc B", "#FFFFFF")
        );

        // Intentamos editar la "Tarea B" para que se llame "Tarea A"
        EditarTareaSimpleCommand cmdEditar = new EditarTareaSimpleCommand(
                tarea2.getIdTarea().getId(),
                "Tarea A", // Nombre que ya está usando la Tarea 1
                "Nueva desc",
                false,
                "#000000"
        );

        // Verificamos que lanza la excepción
        assertThrows(ReglaNegocioViolacionException.class, () ->
                tablero.editTareaSimple(columnaIdPrueba, cmdEditar)
        );
    }

    @Test
    void marcarImplicaMoverAFinalizadas() {
        // Creamos una tarea en la columna inicial ("to do" creada en el setUp)
        Tarea tarea = tablero.addTareaSimple(
                columnaIdPrueba,
                new CrearTareaSimpleCommand("Comprar pan", "Ir a la panadería", "#FFFFFF")
        );

        // Cambiamos su estado a completada (true)
        tablero.cambiarEstadoTarea(tarea.getIdTarea(), true);

        // Recuperamos la columna original para hacer las aserciones
        ColumnaTareas colOrigen = tablero.getColumnas().stream()
                .filter(c -> c.getIdColumna().equals(columnaIdPrueba))
                .findFirst()
                .orElseThrow();

        // Verificaciones
        assertTrue(tarea.isCompletada(), "La tarea debería estar marcada como completada");
        assertFalse(colOrigen.getTareas().contains(tarea), "La tarea ya no debería estar en la columna origen");
        assertTrue(tablero.getColumnaFinalizadas().getTareas().contains(tarea), "La tarea debería estar en la columna de Finalizadas");
        assertEquals(tablero.getColumnaFinalizadas().getIdColumna().getId(), tarea.getIdColumna(), "El ID interno de la columna en la tarea debe actualizarse");
    }

    @Test
    void desmarcarImplicaQuitarDeFinalizadas() {
        // Creamos una tarea y la marcamos como completada para mandarla a Finalizadas
        Tarea tarea = tablero.addTareaSimple(
                columnaIdPrueba,
                new CrearTareaSimpleCommand("Llamar al médico", "", "#FFFFFF")
        );
        tablero.cambiarEstadoTarea(tarea.getIdTarea(), true);

        // Ahora ejecutamos la acción que queremos probar: Desmarcarla (false)
        tablero.cambiarEstadoTarea(tarea.getIdTarea(), false);

        // Recuperamos la primera columna (que según tu lógica es a donde debe volver)
        ColumnaTareas primeraColumna = tablero.getColumnas().getFirst();

        // Verificaciones
        assertFalse(tarea.isCompletada(), "La tarea ya no debería estar completada");
        assertFalse(tablero.getColumnaFinalizadas().getTareas().contains(tarea), "La tarea debería haber salido de Finalizadas");
        assertTrue(primeraColumna.getTareas().contains(tarea), "La tarea debería haber vuelto a la primera columna");
        assertEquals(primeraColumna.getIdColumna().getId(), tarea.getIdColumna(), "El ID interno de la columna en la tarea debe actualizarse a la primera columna");
    }

    @Test
    void marcarTodosLosItemsChecklistImplicaMoverAFinalizadas() {
        // 1. Creamos una tarea checklist en la columna inicial ("to do")
        Tarea tarea = tablero.addTareaCheckList(
                columnaIdPrueba,
                new CrearTareaChecklistCommand("Preparar viaje", "#FFFFFF", null)
        );

        // 2. Simulamos la edición desde el Frontend mandando todos los ítems a true
        List<ItemChecklistDTO> itemsCompletados = List.of(
                new ItemChecklistDTO("1", "Comprar billetes", true),
                new ItemChecklistDTO("2", "Hacer maleta", true)
        );
        EditarTareaChecklistCommand cmdEdit = new EditarTareaChecklistCommand(
                tarea.getIdTarea().getId(), "Preparar viaje", "#FFFFFF", itemsCompletados
        );

        // Ejecutamos la acción
        tablero.editTareaCheckList(columnaIdPrueba, cmdEdit);

        // 3. Recuperamos la columna original para hacer las aserciones
        ColumnaTareas colOrigen = tablero.getColumnas().stream()
                .filter(c -> c.getIdColumna().equals(columnaIdPrueba))
                .findFirst()
                .orElseThrow();

        // Verificaciones
        assertTrue(tarea.isCompletada(), "La tarea checklist debería marcarse como completada automáticamente");
        assertFalse(colOrigen.getTareas().contains(tarea), "La tarea ya no debería estar en la columna origen");
        assertTrue(tablero.getColumnaFinalizadas().getTareas().contains(tarea), "La tarea debería estar en la columna de Finalizadas");
        assertEquals(tablero.getColumnaFinalizadas().getIdColumna().getId(), tarea.getIdColumna(), "El ID interno debe actualizarse");
    }

    @Test
    void desmarcarItemChecklistImplicaQuitarDeFinalizadas() {
        // Creamos y completamos una tarea checklist para mandarla a Finalizadas
        Tarea tarea = tablero.addTareaCheckList(
                columnaIdPrueba,
                new CrearTareaChecklistCommand("Preparar viaje", "#FFFFFF", null)
        );
        List<ItemChecklistDTO> itemsCompletados = List.of(
                new ItemChecklistDTO("1", "Comprar billetes", true),
                new ItemChecklistDTO("2", "Hacer maleta", true)
        );
        tablero.editTareaCheckList(
                columnaIdPrueba,
                new EditarTareaChecklistCommand(tarea.getIdTarea().getId(), "Preparar viaje", "#FFFFFF", itemsCompletados)
        );

        ColumnaTareas colFinalizadas = tablero.getColumnaFinalizadas();

        // Ahora la editamos (sabiendo que ya está en Finalizadas) desmarcando un ítem
        List<ItemChecklistDTO> itemsIncompletos = List.of(
                new ItemChecklistDTO("1", "Comprar billetes", true),
                new ItemChecklistDTO("2", "Hacer maleta", false) // <- ¡Ítem desmarcado!
        );
        EditarTareaChecklistCommand cmdDesmarcar = new EditarTareaChecklistCommand(
                tarea.getIdTarea().getId(), "Preparar viaje", "#FFFFFF", itemsIncompletos
        );

        // le pasamos el ID de la columna Finalizadas, que es donde reside ahora
        tablero.editTareaCheckList(colFinalizadas.getIdColumna(), cmdDesmarcar);

        // Recuperamos la primera columna (a donde debe volver)
        ColumnaTareas primeraColumna = tablero.getColumnas().getFirst();

        // Verificaciones finales
        assertFalse(tarea.isCompletada(), "La tarea checklist ya no debería estar completada al tener un ítem falso");
        assertFalse(colFinalizadas.getTareas().contains(tarea), "La tarea debería haber salido de Finalizadas");
        assertTrue(primeraColumna.getTareas().contains(tarea), "La tarea debería haber vuelto a la primera columna");
        assertEquals(primeraColumna.getIdColumna().getId(), tarea.getIdColumna(), "El ID debe actualizarse a la primera columna");
    }

    @Test
    void testCambiarEstadoTareaFuncionaAunqueTableroEsteBloqueado() {
        ColumnaTareas col = tablero.addColumna("To-Do", 0, 0);
        Tarea tarea = tablero.addTareaSimple(col.getIdColumna(), new CrearTareaSimpleCommand("Tarea", "Desc", ""));

        tablero.setBloqueadoTablero(true);

        // Verificamos que NO salta excepción y nos devuelve la tarea
        Tarea tareaModificada = tablero.cambiarEstadoTarea(tarea.getIdTarea(), true);
        assertNotNull(tareaModificada);

        // La tarea está marcada como completada
        assertTrue(tareaModificada.isCompletada());

        // Su ID de columna interno se ha actualizado al de "Finalizadas"
        assertEquals(tablero.getColumnaFinalizadas().getIdColumna().getId(), tareaModificada.getIdColumna());

        // Físicamente se ha añadido a la lista de tareas de "Finalizadas"
        assertTrue(tablero.getColumnaFinalizadas().getTareas().contains(tareaModificada));

        // Físicamente se ha borrado de la lista de tareas de la columna original "To-Do"
        assertFalse(col.getTareas().contains(tareaModificada));
    }

    @Test
    void testMoverTareaEnTableroBloqueadoEstaPermitido() {
        // 1. Preparación
        ColumnaTareas colDestino = tablero.addColumna("Doing", 1, 100);
        Tarea tarea = tablero.addTareaSimple(columnaIdPrueba,
                new CrearTareaSimpleCommand("Mover tarea bloqueada", "Desc", "#FFFFFF")
        );

        // 2. Bloqueamos el tablero
        tablero.setBloqueadoTablero(true);

        // 3. Verificamos que NO lanza excepción al intentar moverla
        assertDoesNotThrow(() ->
                        tablero.moverTarea(columnaIdPrueba, tarea.getIdTarea(), colDestino.getIdColumna()),
                "Mover una tarea no debería lanzar excepción aunque el tablero esté bloqueado"
        );

        // Comprobación extra: confirmamos que físicamente se ha movido
        assertTrue(colDestino.getTareas().contains(tarea));
    }

    @Test
    void testMarcarYDesmarcarTareaSimpleEnTableroBloqueadoEstaPermitido() {
        // 1. Preparación
        Tarea tarea = tablero.addTareaSimple(columnaIdPrueba,
                new CrearTareaSimpleCommand("Completar bloqueada", "Desc", "#FFFFFF")
        );

        // 2. Bloqueamos el tablero
        tablero.setBloqueadoTablero(true);

        // 3. Verificamos que marcarla (true) no lanza excepción
        assertDoesNotThrow(() ->
                        tablero.cambiarEstadoTarea(tarea.getIdTarea(), true),
                "Marcar la tarea como completada no debería lanzar excepción"
        );

        // 4. Verificamos que desmarcarla (false) tampoco lanza excepción
        assertDoesNotThrow(() ->
                        tablero.cambiarEstadoTarea(tarea.getIdTarea(), false),
                "Desmarcar la tarea no debería lanzar excepción"
        );
    }

    @Test
    void testMarcarYDesmarcarTareaChecklistEnTableroBloqueadoEstaPermitido() {
        // 1. Preparación
        Tarea tareaCheck = tablero.addTareaCheckList(columnaIdPrueba,
                new CrearTareaChecklistCommand("Checklist bloqueada", "#FFFFFF", null)
        );

        // 2. Bloqueamos el tablero
        tablero.setBloqueadoTablero(true);

        // 3. Verificamos que marcarla no lanza excepción usando la función base
        assertDoesNotThrow(() ->
                        tablero.cambiarEstadoTarea(tareaCheck.getIdTarea(), true),
                "Marcar la tarea checklist globalmente no debería lanzar excepción"
        );

        // 4. Verificamos que desmarcarla tampoco lanza excepción
        assertDoesNotThrow(() ->
                        tablero.cambiarEstadoTarea(tareaCheck.getIdTarea(), false),
                "Desmarcar la tarea checklist globalmente no debería lanzar excepción"
        );
    }

    @Test
    void testAnadirTareaSimpleEnTableroBloqueadoLanzaExcepcion() {

        tablero.setBloqueadoTablero(true);
        CrearTareaSimpleCommand cmd = Mockito.mock(CrearTareaSimpleCommand.class);

        assertThrows(TableroBloqueadoException.class, () -> tablero.addTareaSimple(columnaIdPrueba, cmd));
    }

    @Test
    void testAnadirTareaChecklistEnTableroBloqueadoLanzaExcepcion() {
        tablero.setBloqueadoTablero(true);
        CrearTareaChecklistCommand cmd = new CrearTareaChecklistCommand("Checklist Bloqueada", "#FFFFFF", null);

        assertThrows(TableroBloqueadoException.class, () ->
                tablero.addTareaCheckList(columnaIdPrueba, cmd)
        );
    }

    @Test
    void tareaNoPuedeTenerTituloVacio() {
        CrearTareaSimpleCommand cmdSinTitulo = new CrearTareaSimpleCommand(
                "", // Título vacío
                "Descripción de una tarea sin título",
                "#FFFFFF"
        );

        assertThrows(DatoInvalidoException.class, () ->
                        tablero.addTareaSimple(columnaIdPrueba, cmdSinTitulo),
                "Debería lanzar excepción al intentar crear una tarea sin título"
        );
    }

    @Test
    void cambiarDescripcionDebeActualizarElCampo() {
        // 1. Creamos una tarea con una descripción inicial
        TareaSimple tarea = (TareaSimple) tablero.addTareaSimple(
                columnaIdPrueba,
                new CrearTareaSimpleCommand("Tarea de prueba", "Descripción original", "#FFFFFF")
        );

        // 2. Preparamos el comando de edición con una nueva descripción
        String nuevaDescripcion = "Esta es la nueva descripción tras la edición";
        EditarTareaSimpleCommand cmdEditar = new EditarTareaSimpleCommand(
                tarea.getIdTarea().getId(),
                "Tarea de prueba", // Mantenemos el mismo nombre
                nuevaDescripcion,  // <-- Modificamos la descripción
                false,
                "#FFFFFF"
        );

        // 3. Ejecutamos la acción de editar
        TareaSimple tareaEditada = (TareaSimple) tablero.editTareaSimple(columnaIdPrueba, cmdEditar);

        // 4. Verificaciones
        assertNotNull(tareaEditada, "La tarea editada no debería ser nula");
        assertEquals(nuevaDescripcion, tareaEditada.getDescripcion(),
                "La descripción de la tarea debe coincidir con la nueva descripción enviada en el comando");
    }

    @Test
    void testEditarTareaSimpleEnTableroBloqueadoLanzaExcepcion() {
        // Creamos la tarea estando desbloqueado
        Tarea tarea = tablero.addTareaSimple(
                columnaIdPrueba,
                new CrearTareaSimpleCommand("Tarea a editar", "Desc", "#FFFFFF")
        );

        // Bloqueamos
        tablero.setBloqueadoTablero(true);

        // Preparamos el comando de edición
        EditarTareaSimpleCommand cmdEditar = new EditarTareaSimpleCommand(
                tarea.getIdTarea().getId(), "Nuevo Nombre", "Nueva Desc", false, "#000000"
        );

        // Verificamos
        assertThrows(TableroBloqueadoException.class, () ->
                tablero.editTareaSimple(columnaIdPrueba, cmdEditar)
        );
    }

    @Test
    void testEditarTareaChecklistEnTableroBloqueadoLanzaExcepcion() {
        Tarea tarea = tablero.addTareaCheckList(
                columnaIdPrueba,
                new CrearTareaChecklistCommand("Checklist a editar", "#FFFFFF", null)
        );

        tablero.setBloqueadoTablero(true);

        EditarTareaChecklistCommand cmdEditar = new EditarTareaChecklistCommand(
                tarea.getIdTarea().getId(), "Nuevo Nombre", "#000000", new ArrayList<>()
        );

        assertThrows(TableroBloqueadoException.class, () ->
                tablero.editTareaCheckList(columnaIdPrueba, cmdEditar)
        );
    }

    @Test
    void testAsignarYQuitarEtiquetasATareaEstaPermitidoConTableroBloqueado() {
        // Preparamos los datos base
        Tarea tarea = tablero.addTareaSimple(columnaIdPrueba,
                new CrearTareaSimpleCommand("Tarea para etiquetas", "Desc", "#FFF"));
        Etiqueta etiqueta = tablero.addEtiqueta("Bug", "#FF0000");

        // BLOQUEAMOS el tablero
        tablero.setBloqueadoTablero(true);

        // Verificamos que ASIGNAR funciona (no lanza excepción y devuelve la tarea actualizada)
        Tarea tareaConEtiqueta = tablero.asignarEtiquetaATarea(
                columnaIdPrueba.getId(), tarea.getIdTarea().getId(), etiqueta.getIdEtiqueta().getId()
        );
        assertTrue(tareaConEtiqueta.getEtiquetas().contains(etiqueta), "La tarea debería tener la etiqueta asignada");

        // Verificamos que QUITAR funciona
        Tarea tareaSinEtiqueta = tablero.quitarEtiquetaDeTarea(
                columnaIdPrueba.getId(), tarea.getIdTarea().getId(), etiqueta.getIdEtiqueta().getId()
        );
        assertFalse(tareaSinEtiqueta.getEtiquetas().contains(etiqueta), "La tarea ya no debería tener la etiqueta");
    }

    @Test
    void testEliminarTareaEnTableroBloqueadoLanzaExcepcion() {
        // Creamos una tarea mientras el tablero está desbloqueado
        Tarea tarea = tablero.addTareaSimple(
                columnaIdPrueba,
                new CrearTareaSimpleCommand("Tarea a borrar", "Descripción", "#FFFFFF")
        );

        // Bloqueamos el tablero
        tablero.setBloqueadoTablero(true);
        TareaId idDeLaTarea = tarea.getIdTarea();
        // Intentamos borrar la tarea y verificamos que salta la excepción correcta
        assertThrows(TableroBloqueadoException.class, () ->
            tablero.removeTarea(columnaIdPrueba, idDeLaTarea)
        );
    }

    // ==============================================================================================
    // 4. TESTS DE ETIQUETAS
    // ==============================================================================================

    @Test
    void testAnadirEtiquetaConColorDuplicadoLanzaExcepcion() {
        tablero.addEtiqueta("Urgente", "#FF0000");
        assertThrows(AtributoDuplicadoException.class, () -> tablero.addEtiqueta("Crítico", "#FF0000"));
    }

    @Test
    void testAnadirEtiquetaConNombreDuplicadoLanzaExcepcion() {
        tablero.addEtiqueta("Urgente", "#FF0000");
        assertThrows(AtributoDuplicadoException.class, () -> tablero.addEtiqueta("Urgente", "#FFFFFF"));
    }

    @Test
    void testEliminarEtiquetaExitosa() {
        Etiqueta etiqueta = tablero.addEtiqueta("Prueba", "#000000");
        tablero.removeEtiqueta(etiqueta.getIdEtiqueta().getId());
        assertTrue(tablero.getEtiquetas().isEmpty());
    }

    @Test
    void testAnadirEtiquetaEnTableroBloqueadoLanzaExcepcion() {
        // Bloqueamos el tablero
        tablero.setBloqueadoTablero(true);

        // Intentamos añadir una etiqueta y verificamos que salta la excepción
        assertThrows(TableroBloqueadoException.class, () ->
                tablero.addEtiqueta("Etiqueta Bloqueada", "#00FF00")
        );
    }

    @Test
    void testEditarEtiquetaEnTableroBloqueadoLanzaExcepcion() {
        // Añadimos la etiqueta
        Etiqueta etiqueta = tablero.addEtiqueta("Etiqueta a editar", "#0000FF");

        // Bloqueamos
        tablero.setBloqueadoTablero(true);
        String idDeLaEtiqueta = etiqueta.getIdEtiqueta().getId();
        // Intentamos editar y verificamos
        assertThrows(TableroBloqueadoException.class, () ->
            tablero.editEtiqueta(idDeLaEtiqueta, "Nuevo Nombre", "#FFFFFF")
        );
    }

    @Test
    void testEliminarEtiquetaEnTableroBloqueadoLanzaExcepcion() {
        // Añadimos la etiqueta mientras el tablero está DESBLOQUEADO
        Etiqueta etiqueta = tablero.addEtiqueta("Etiqueta a borrar", "#FF0000");

        // Bloqueamos el tablero
        tablero.setBloqueadoTablero(true);
        String idDeLaEtiqueta = etiqueta.getIdEtiqueta().getId();
        // Intentamos eliminar la etiqueta y verificamos que el sistema lo impide
        assertThrows(TableroBloqueadoException.class, () ->
            tablero.removeEtiqueta(idDeLaEtiqueta)
        );
    }
}
