package pds.loop.adapters.jpa;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.hibernate.exception.ConstraintViolationException;
import pds.loop.domain.model.tablero.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("mem") // perfil de base de datos
@Transactional // para limpiar la BD después de cada test
class TableroRepositoryIntegrationTest {

    @Autowired
    private TableroRepositoryImpl repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void debeGuardarYRecuperarUnTableroCorrectamente() {
        Tablero tableroOriginal = Tablero.crearNuevo(null, "Prueba", "url", "user@um.es");

        // guardamos y capturamos el resultado (el ID se genera en el repositorio!)
        Tablero guardado = repository.crearNuevoTablero(tableroOriginal);
        String idReal = guardado.getIdTablero().getId();

        // Buscamos por el ID que el repositorio le ha puesto
        Optional<Tablero> resultado = repository.obtenerTableroPorId(idReal);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().getNombreTablero()).isEqualTo("Prueba");
    }

    @Test
    void debeFallarAlIntentarGuardarDosTablerosConMismaUrl() {
        // Preparamos dos tableros con la MISMA URL
        Tablero t1 = Tablero.crearNuevo(new TableroId("1"), "Tablero1", "url-repetida", "u@um.es");
        Tablero t2 = Tablero.crearNuevo(new TableroId("2"), "Tablero2", "url-repetida", "u@um.es");

        // El primero se guarda.
        // Hacemos flush para que Hibernate lo mande a la BD inmediatamente.
        repository.crearNuevoTablero(t1);
        entityManager.flush();
        entityManager.clear();

        // El segundo debe fallar.
        // La excepción saltará al intentar hacer el flush, que es cuando
        // la base de datos detecta el duplicado.
        repository.crearNuevoTablero(t2);
        assertThrows(ConstraintViolationException.class, () -> {
            entityManager.flush();
        });
    }

    @Test
    void debeObtenerTodosLosTableros() {
        // Guardamos un par de tableros
        repository.crearNuevoTablero(Tablero.crearNuevo(new TableroId("id-a"), "TAB-A", "url-a", "user@um.es" ));
        repository.crearNuevoTablero(Tablero.crearNuevo(new TableroId("id-b"), "TAB-B", "url-b", "user@um.es" ));

        entityManager.flush();
        
        // Ejecución
        List<Tablero> lista = repository.obtenerTodosTableros();

        // Verificación
        assertThat(lista).hasSize(2);
        assertThat(lista).extracting(Tablero::getNombreTablero).containsExactlyInAnyOrder("TAB-A", "TAB-B");
    }

    
    @Test
    void debeFiltrarPorEmailDelCreador() {
        repository.crearNuevoTablero(Tablero.crearNuevo(new TableroId("1"), "Tablero1", "u1", "autor1@um.es"));
        repository.crearNuevoTablero(Tablero.crearNuevo(new TableroId("2"), "Tablero2", "u2", "autor2@um.es"));

        List<Tablero> tablerosAutor1 = repository.obtenerTablerosPorEmailCreador("autor1@um.es");

        assertThat(tablerosAutor1).hasSize(1);
        assertThat(tablerosAutor1.getFirst().getEmailCreador()).isEqualTo("autor1@um.es");
    }

    @Test
    @Transactional
    void debeMoverTareaAFinalizadasCorrectamente() {
        // 1. Crear el tablero
        Tablero tablero = Tablero.crearNuevo(new TableroId("T-MOVE"), "Tablero Movimiento", "url-move", "tester@um.es");
        Tablero guardado = repository.crearNuevoTablero(tablero);
        String tableroId = guardado.getIdTablero().getId();

        // 2. CREACIÓN MANUAL DE LAS COLUMNAS (Asegura que existan en la BD del test)
        // Creamos To-Do
        ColumnaTareas colTodo = repository.guardarColumna(tableroId,
                new ColumnaTareas(new ColumnaTareasId("C-TODO"), "To-Do", 0, tableroId, 0));

        // 3. Crear la tarea en To-Do
        TareaId idTarea = new TareaId("TASK-1");
        Tarea tarea = new TareaSimple(idTarea, "Tarea a mover", "Prueba", false, colTodo.getIdColumna().getId(), "#FFFFFF");
        repository.guardarTarea(tableroId, colTodo.getIdColumna().getId(), tarea);

        // 4. Ejecutar el movimiento
        repository.moverTareaAFinalizadas(tableroId, idTarea.getId());
        entityManager.flush();
        entityManager.clear();

        // 5. Verificamos los cambios
        // Ahora recuperamos el ID directamente de la columna "Finalizadas"
        String idColFinalizadas = tablero.getColumnaFinalizadas().getIdColumna().getId();

        // La tarea debe estar en la columna Finalizadas
        List<Tarea> tareasFinalizadas = repository.obtenerTareasDeColumna(tableroId, idColFinalizadas);

        assertThat(tareasFinalizadas)
                .as("La tarea debería haberse movido a la columna Finalizadas")
                .hasSize(1);

        assertThat(tareasFinalizadas.getFirst().getIdTarea().getId()).isEqualTo("TASK-1");
        assertThat(tareasFinalizadas.getFirst().isCompletada()).isTrue();

        // La tarea NO debe estar ya en la columna de origen
        List<Tarea> tareasTodo = repository.obtenerTareasDeColumna(tableroId, colTodo.getIdColumna().getId());
        assertThat(tareasTodo).isEmpty();
    }

    @Test
    @Transactional
    void debeSincronizarTareasAlEditarTablero() {
        // 1. Preparación: Tablero con una columna y una tarea
        Tablero tablero = Tablero.crearNuevo(new TableroId("T-Edit"), "Board", "url", "andres@um.es");
        Tablero guardado = repository.crearNuevoTablero(tablero);
        repository.guardarColumna(guardado.getIdTablero().getId(),
                new ColumnaTareas(new ColumnaTareasId("C1"), "Col", 0, guardado.getIdTablero().getId(), 10));
        
        // Usamos TareaSimple
        Tarea nuevaTarea = new TareaSimple(new TareaId("T1"), "Tarea 1", "Desc", false, "C1", "#FFFFFF");        repository.guardarTarea(guardado.getIdTablero().getId(), "C1", nuevaTarea);
        
        // borramos la tarea T1 en memoria
        Tablero modeloDominio = repository.obtenerTableroPorId(guardado.getIdTablero().getId()).get();
        modeloDominio.getColumnas().stream()
                .filter(c -> c.getIdColumna().getId().equals("C1"))
                .findFirst()
                .orElseThrow()
                .removeTarea(nuevaTarea);

        // editarTablero debe detectar el cambio
        repository.editarTablero(modeloDominio);

        // La tarea T1 ya no debe existir en la base de datos para esa columna
        List<Tarea> tareasActuales = repository.obtenerTareasDeColumna(guardado.getIdTablero().getId(), "C1");
        assertThat(tareasActuales).isEmpty();
    }
    
    @Test
    @Transactional
    void debeRecuperarTareaConSusEtiquetasAsociadas() {
        // Creamos tablero, columna, etiqueta y tarea
        Tablero t = repository.crearNuevoTablero(Tablero.crearNuevo(null, "Test", "url", "u@u.es"));
        String tid = t.getIdTablero().getId();

        repository.guardarColumna(tid, new ColumnaTareas(new ColumnaTareasId("C1"), "Col", 0, tid, 0));
        repository.crearEtiquetaEnTablero(tid, new Etiqueta(new EtiquetaId("E1"), "Roja", "#FF0000"));

        Tarea tarea = new TareaSimple(new TareaId("T1"), "Tarea", "Desc", false, "C1", "#FFF");
        repository.guardarTarea(tid, "C1", tarea);

        // Asignamos la etiqueta
        repository.asignarEtiquetaATarea(tid, "C1", "T1", "E1");

        entityManager.flush();
        entityManager.clear(); // Limpiamos caché para forzar lectura de BD

        List<Tarea> tareas = repository.obtenerTareasDeColumna(tid, "C1");

        assertThat(tareas).hasSize(1);
        assertThat(tareas.getFirst().getEtiquetas()).hasSize(1);
        assertThat(tareas.getFirst().getEtiquetas().getFirst().getNombre()).isEqualTo("Roja");
    }
}