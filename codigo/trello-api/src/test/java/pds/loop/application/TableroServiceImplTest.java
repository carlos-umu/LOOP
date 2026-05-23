package pds.loop.application;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pds.loop.domain.exceptions.*;
import pds.loop.domain.model.plantilla.ColumnaPlantilla;
import pds.loop.domain.model.plantilla.EtiquetaPlantilla;
import pds.loop.domain.model.plantilla.PlantillaTablero;
import pds.loop.domain.model.plantilla.TareaPlantilla;
import pds.loop.domain.model.tablero.*;
import pds.loop.domain.model.usuario.Email;
import pds.loop.domain.model.usuario.Usuario;
import pds.loop.domain.ports.input.requests.columna.CrearColumnaTareasCommand;
import pds.loop.domain.ports.input.requests.etiqueta.CrearEtiquetaCommand;
import pds.loop.domain.ports.input.requests.etiqueta.EliminarEtiquetaCommand;
import pds.loop.domain.ports.input.requests.tablero.CrearTableroCommand;
import pds.loop.domain.ports.input.requests.tablero.CrearTableroDesdePlantillaCommand;
import pds.loop.domain.ports.input.requests.tablero.EditarTableroCommand;
import pds.loop.domain.ports.input.requests.tablero.EliminarTableroCommand;
import pds.loop.domain.ports.input.requests.tarea.CrearTareaSimpleCommand;
import pds.loop.domain.ports.input.requests.tarea.CrearTareaChecklistCommand;
import pds.loop.domain.ports.input.requests.tarea.EditarTareaSimpleCommand;
import pds.loop.domain.ports.input.requests.tarea.EditarTareaChecklistCommand;
import pds.loop.domain.ports.input.requests.tarea.EliminarTareaCommand;
import pds.loop.domain.ports.input.requests.columna.EditarColumnaTareasCommand;
import pds.loop.domain.ports.input.requests.columna.EliminarColumnaTareasCommand;
import pds.loop.domain.ports.input.requests.etiqueta.EditarEtiquetaCommand;
import pds.loop.domain.ports.output.PlantillaRepository;
import pds.loop.domain.ports.output.TableroRepository;
import pds.loop.domain.ports.output.UsuarioRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TableroServiceImplTest {
    @Mock
    private TableroRepository tableroRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PlantillaRepository plantillaRepository;
    @InjectMocks
    private TableroServiceImpl tableroService;


    @Test
    void testCrearTableroCuandoElRepositorioFallaPorDuplicado() {
        // 1. Preparación: Datos del comando
        Email email = new Email("andres.m.p@um.es");
        CrearTableroCommand cmd = new CrearTableroCommand("Nuevo Tablero", email.value());

        // 2. MOCKS:
        Usuario usuarioMock = mock(Usuario.class);
        // El usuario debe existir para pasar la primera validación del servicio
        when(usuarioRepository.buscarPorEmail(email)).thenReturn(Optional.of(usuarioMock));

        // simulamos que el repositorio falla al crear el tablero
        doThrow(new RuntimeException("Error de duplicado en BD"))
                .when(tableroRepository).crearNuevoTablero(any(Tablero.class));

        // 3. Verificación:
        // Comprobamos que el servicio lanza la excepción que le llega del repo
        assertThrows(RuntimeException.class, () -> tableroService.crearTablero(cmd));
    }

    @Test
    void crearTableroDebeLanzarExcepcionSiElUsuarioCreadorNoExiste() {
        // 1. Preparación del comando
        CrearTableroCommand cmd = new CrearTableroCommand("Tablero Huérfano", "fantasma@um.es");

        // 2. MOCK: Simulamos que la base de datos devuelve vacío (isEmpty() será true)
        when(usuarioRepository.buscarPorEmail(any())).thenReturn(Optional.empty());

        // 3. Ejecución y Verificación
        EntidadNoEncontradaException excepcion = assertThrows(
                EntidadNoEncontradaException.class, 
                () -> tableroService.crearTablero(cmd)
        );

        // Verificamos que el mensaje es el correcto
        assertTrue(excepcion.getMessage().contains("No existe ningún usuario con el email"));
        
        // Verificamos que, al saltar el error, NUNCA se intenta guardar el tablero
        verify(tableroRepository, never()).crearNuevoTablero(any());
    }
    
    @Test
    void testCrearTableroDebeLanzarExcepcionSiRepoFalla() {
        String emailStr = "andres@um.es";
        CrearTableroCommand cmd = new CrearTableroCommand("Tablero Duplicado", emailStr);

        when(usuarioRepository.buscarPorEmail(any())).thenReturn(Optional.of(mock(Usuario.class)));
        doThrow(new DomainException("Tablero ya existe")).when(tableroRepository).crearNuevoTablero(any());

        assertThrows(DomainException.class, () -> tableroService.crearTablero(cmd));
    }

    @Test
    void editarTableroDebeLanzarExcepcionSiTableroEstaBloqueado() {
        // Preparamos un tablero bloqueado en la BD
        String idId = "tablero-1";
        TableroId id = new TableroId(idId);
        Tablero tableroBloqueado = Tablero.crearNuevo(id, "Nombre Original", "url", "autor@um.es");
        tableroBloqueado.setBloqueadoTablero(true);

        when(tableroRepository.obtenerTableroPorId(idId)).thenReturn(Optional.of(tableroBloqueado));

        // Intentamos editarlo
        EditarTableroCommand cmd = new EditarTableroCommand(idId, "Nuevo Nombre", true);

        // El servicio debe dejar que la excepción del Dominio suba
        assertThrows(TableroBloqueadoException.class, () -> tableroService.editarTablero(cmd));

        // Verificamos que NO se guarda en el repositorio
        verify(tableroRepository, never()).editarTablero(any());
    }


    @Test
    void editarTableroDebeMantenerDatosOriginalesAlEditar() {
        String idId = "tablero-1";
        String emailOriginal = "creador.original@um.es";
        String urlOriginal = "url-que-no-debe-cambiar";

        Tablero tableroExistente = Tablero.crearNuevo(new TableroId(idId), "Viejo Nombre", urlOriginal, emailOriginal);

        when(tableroRepository.obtenerTableroPorId(idId)).thenReturn(Optional.of(tableroExistente));
        when(tableroRepository.editarTablero(any())).thenAnswer(i -> i.getArgument(0));

        // Editamos el nombre
        EditarTableroCommand cmd = new EditarTableroCommand(idId, "Nuevo Nombre", false);
        Tablero resultado = tableroService.editarTablero(cmd);

        // El nombre cambia, pero el email y la URL son los de la BD, no nulls (SE MANTIENEN)
        assertEquals("Nuevo Nombre", resultado.getNombreTablero());
        assertEquals(emailOriginal, resultado.getEmailCreador());
        assertEquals(urlOriginal, resultado.getUrlTablero());
    }

    @Test
    void eliminarTableroDebeLanzarEntidadNoEncontradaSiElIdNoExiste() {
        String idInexistente = "id-que-no-esta-en-bd";
        EliminarTableroCommand cmd = new EliminarTableroCommand(idInexistente);

        // Simulamos que el repositorio devuelve un Optional vacío
        when(tableroRepository.obtenerTableroPorId(idInexistente)).thenReturn(Optional.empty());

        assertThrows(EntidadNoEncontradaException.class, () -> tableroService.eliminarTablero(cmd));

        // El metodo de borrado físico del repo NUNCA debe llamarse
        verify(tableroRepository, never()).eliminarTablero(anyString());
    }

    @Test
    void crearTareaDebeLanzarExcepcionSiLaColumnaEstaLlena() {
        String tableroId = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tableroId), "Test", "url", "a@a.es");

        // Añadimos la columna al tablero (él generará un ID aleatorio)
        tablero.addColumna("Full", 0, 1);

        // Recuperamos el ID real que el tablero le ha puesto a esa columna
        ColumnaTareas columnaEnTablero = tablero.getColumnas().getFirst();
        String colIdReal = columnaEnTablero.getIdColumna().getId();

        // metodo real tablero para añadir una tarea.
        tablero.addTareaSimple(columnaEnTablero.getIdColumna(), new CrearTareaSimpleCommand("Tarea Previa", "Desc", ""));

        // Configuramos el Mock del repositorio
        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tablero));

        // El comando usa el ID para intentar meter la SEGUNDA tarea (que debe fallar)
        CrearTareaSimpleCommand cmd = new CrearTareaSimpleCommand("Nueva Tarea", "Desc", "#FFF");

        // lanzará LimiteTareasExcedidoException
        assertThrows(LimiteTareasExcedidoException.class, () -> tableroService.crearTareaSimple(tableroId, colIdReal, cmd));

        verify(tableroRepository, never()).guardarTarea(any(), any(), any());
    }

    @Test
    void crearEtiquetaEnTableroDebeLanzarExcepcionSiTableroBloqueado() {
        String tableroId = "Tablero Bloqueado";
        Tablero tableroBloqueado = Tablero.crearNuevo(new TableroId(tableroId), "Bloqueado", "url", "a@um.es");
        tableroBloqueado.setBloqueadoTablero(true);

        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tableroBloqueado));
        CrearEtiquetaCommand cmd = mock(CrearEtiquetaCommand.class);
        assertThrows(TableroBloqueadoException.class, () ->
                tableroService.crearEtiquetaEnTablero(tableroId, cmd)
        );
    }

    @Test
    void eliminarEtiquetaEnTableroDebeLanzarExcepcionSiTableroBloqueado() {
        String tableroId = "Tablero Bloqueado";
        Tablero tableroBloqueado = Tablero.crearNuevo(new TableroId(tableroId), "Bloqueado", "url", "a@um.es");

        Etiqueta nueva = tableroBloqueado.addEtiqueta("Full", "#FFFFFF");

        tableroBloqueado.setBloqueadoTablero(true);

        EliminarEtiquetaCommand cmd = new EliminarEtiquetaCommand(nueva.getIdEtiqueta().getId());
        String idEtiqueta = cmd.idEtiqueta();

        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(java.util.Optional.of(tableroBloqueado));

        assertThrows(TableroBloqueadoException.class, () -> tableroService.eliminarEtiquetaDeTablero(tableroId, idEtiqueta));
    }

    @Test
    void cambiarNombreTableroDebeLanzarExcepcionSiTableroBloqueado() {
        String tableroId = "Tablero Bloqueado";
        Tablero tableroBloqueado = Tablero.crearNuevo(new TableroId(tableroId), "Bloqueado", "url", "a@um.es");

        tableroBloqueado.setBloqueadoTablero(true);

        assertThrows(TableroBloqueadoException.class, () ->
                tableroBloqueado.setNombreTablero("Nuevo nombre")
        );
    }

    @Test
    void crearColumnaDebeLanzarExcepcionSiLaPosicionEsInvalida() {
        // GIVEN
        String tableroId = "T1";
        // Tablero con 2 columnas (posiciones 0 y 1)
        Tablero tablero = Tablero.crearNuevo(new TableroId(tableroId), "Test", "u", "a@a.es");
        tablero.addColumna("C1", 0, 1);
        tablero.addColumna("C2", 1, 1);

        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tablero));

        // Intentamos crear una columna en la posición 10 (dejando huecos)
        CrearColumnaTareasCommand cmd = new CrearColumnaTareasCommand("Columna Fantasma", 10, tableroId, 10);

        // ReglaNegocioViolacionException
        assertThrows(ReglaNegocioViolacionException.class, () -> tableroService.crearColumnaEnTablero(tableroId, cmd));

        // Verificamos que el repositorio NUNCA llega a intentar guardarla
        verify(tableroRepository, never()).guardarColumna(anyString(), any());
    }

    @Test
    void crearColumnaDebeLanzarExcepcionSiLaPosicionEsNegativa() {
        String tableroId = "T1";
        // Tablero con 2 columnas (posiciones 0 y 1)
        Tablero tablero = Tablero.crearNuevo(new TableroId(tableroId), "Test", "u", "a@a.es");
        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tablero));

        // Intentamos crear una columna en la posición -1
        CrearColumnaTareasCommand cmd = new CrearColumnaTareasCommand("Columna Negativa", -1, tableroId, 10);

        // ReglaNegocioViolacionException
        assertThrows(ReglaNegocioViolacionException.class, () -> tableroService.crearColumnaEnTablero(tableroId, cmd));

        // Verificamos que el repositorio NUNCA llega a intentar guardarla
        verify(tableroRepository, never()).guardarColumna(anyString(), any());
    }

    @Test
    void crearColumnaDebeLanzarExcepcionSiElNombreYaExiste() {
        String tableroId = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tableroId), "Test", "u", "a@a.es");
        // Ya existe una columna llamada "Backlog"
        tablero.addColumna("Creada", 0, 1);

        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tablero));

        // Intentamos crear otra con el mismo nombre (probamos el ignoreCase)
        CrearColumnaTareasCommand cmd = new CrearColumnaTareasCommand("Creada", 1, tableroId, 0);

        assertThrows(DatoInvalidoException.class, () -> tableroService.crearColumnaEnTablero(tableroId, cmd));

    }

    @Test
    void crearColumnaDebeLanzarExcepcionSiElNombreEsFinalizadas() {
        String tableroId = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tableroId), "Test", "u", "a@a.es");
        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tablero));

        // Intentamos crear la columna predeterminada ya existente
        CrearColumnaTareasCommand cmd = new CrearColumnaTareasCommand("Finalizadas", 1, tableroId,0);

        // Debe fallar
        assertThrows(ReglaNegocioViolacionException.class, () -> tableroService.crearColumnaEnTablero(tableroId, cmd));
    }

    @Test
    void crearTableroDesdePlantillaDebeCrearTableroVacioSiFicheroEsNuloOBlanco() {
        // Preparación
        String email = "autor@um.es";
        CrearTableroDesdePlantillaCommand cmd = new CrearTableroDesdePlantillaCommand("Tablero Vacio", email, "blanco.yaml");

        Usuario usuarioMock = mock(Usuario.class);
        when(usuarioRepository.buscarPorEmail(any())).thenReturn(Optional.of(usuarioMock));

        Tablero tableroBase = Tablero.crearNuevo(new TableroId("tab-1"), "Tablero Vacio", "url", email);
        when(tableroRepository.crearNuevoTablero(any())).thenReturn(tableroBase);

        // Ejecución
        Tablero resultado = tableroService.crearTableroDesdePlantilla(cmd);

        // Verificación
        assertNotNull(resultado);
        // Comprobamos que el flujo se cortó pronto y NUNCA se llamó al repositorio de plantillas
        verify(plantillaRepository, never()).obtenerPlantilla(anyString());
    }

    @Test
    void crearTableroDesdePlantillaDebeCrearColumnasDeLaPlantilla() {
        // Preparación
        String tableroId = "tab-2";
        CrearTableroDesdePlantillaCommand cmd = new CrearTableroDesdePlantillaCommand("Kanban", "autor@um.es", "kanban.yaml");

        when(usuarioRepository.buscarPorEmail(any())).thenReturn(Optional.of(mock(Usuario.class)));

        Tablero tableroBase = Tablero.crearNuevo(new TableroId(tableroId), "Kanban", "url", "autor@um.es");

        when(tableroRepository.crearNuevoTablero(any())).thenReturn(tableroBase);
        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tableroBase));
        when(tableroRepository.guardarColumna(eq(tableroId), any())).thenAnswer(i -> i.getArgument(1));

        // Mock de la plantilla SOLO con columnas
        PlantillaTablero plantillaMock = mock(PlantillaTablero.class);
        when(plantillaMock.columnas()).thenReturn(List.of(new ColumnaPlantilla("To Do", 1, 0)));
        when(plantillaRepository.obtenerPlantilla("kanban.yaml")).thenReturn(plantillaMock);

        Tablero resultado = tableroService.crearTableroDesdePlantilla(cmd);

        // Comprobación
        assertEquals(2, resultado.getColumnas().size(), "Debe tener 'Finalizadas' y 'To Do'");
        assertTrue(resultado.getColumnas().stream().anyMatch(c -> c.getNombre().equals("To Do")));
    }

    @Test
    void crearTableroDesdePlantillaDebeCrearEtiquetasDeLaPlantilla() {
        // Preparación
        String tableroId = "tab-2";
        CrearTableroDesdePlantillaCommand cmd = new CrearTableroDesdePlantillaCommand("Kanban", "autor@um.es", "kanban.yaml");

        when(usuarioRepository.buscarPorEmail(any())).thenReturn(Optional.of(mock(Usuario.class)));

        Tablero tableroBase = Tablero.crearNuevo(new TableroId(tableroId), "Kanban", "url", "autor@um.es");

        when(tableroRepository.crearNuevoTablero(any())).thenReturn(tableroBase);
        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tableroBase));
        when(tableroRepository.crearEtiquetaEnTablero(eq(tableroId), any())).thenAnswer(i -> i.getArgument(1));

        // Mock de la plantilla SOLO con etiquetas
        PlantillaTablero plantillaMock = mock(PlantillaTablero.class);
        when(plantillaMock.etiquetas()).thenReturn(List.of(new EtiquetaPlantilla("Bug", "#FF0000")));
        when(plantillaRepository.obtenerPlantilla("kanban.yaml")).thenReturn(plantillaMock);

        Tablero resultado = tableroService.crearTableroDesdePlantilla(cmd);

        // Comprobación
        assertEquals(1, resultado.getEtiquetas().size());
        assertEquals("Bug", resultado.getEtiquetas().getFirst().getNombre());
        assertEquals("#FF0000", resultado.getEtiquetas().getFirst().getColor());
    }

    @Test
    void crearTableroDesdePlantillaDebeAsignarPosicionCorrecta() {
        // Preparación
        String tableroId = "tab-2";
        CrearTableroDesdePlantillaCommand cmd = new CrearTableroDesdePlantillaCommand("Kanban", "autor@um.es", "kanban.yaml");

        when(usuarioRepository.buscarPorEmail(any())).thenReturn(Optional.of(mock(Usuario.class)));

        Tablero tableroBase = Tablero.crearNuevo(new TableroId(tableroId), "Kanban", "url", "autor@um.es");

        when(tableroRepository.crearNuevoTablero(any())).thenReturn(tableroBase);
        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tableroBase));

        // Para las tareas necesitamos que se guarden tanto columnas como tareas
        when(tableroRepository.guardarColumna(eq(tableroId), any())).thenAnswer(i -> i.getArgument(1));
        when(tableroRepository.guardarTarea(eq(tableroId), anyString(), any())).thenAnswer(i -> i.getArgument(2));

        // Mock de la plantilla con Columnas y Tareas
        PlantillaTablero plantillaMock = mock(PlantillaTablero.class);
        when(plantillaMock.columnas()).thenReturn(List.of(new ColumnaPlantilla("To Do", 1, 0)));
        when(plantillaMock.tareasBienvenida()).thenReturn(List.of(
                new TareaPlantilla("Hacer Frontend", "Desc", "To Do", "#FFF"),
                new TareaPlantilla("Hacer Backend", "Desc", "To Do", "#FFF")
        ));
        when(plantillaRepository.obtenerPlantilla("kanban.yaml")).thenReturn(plantillaMock);

        Tablero resultado = tableroService.crearTableroDesdePlantilla(cmd);

        ColumnaTareas columnaToDo = resultado.getColumnas().stream()
                .filter(c -> c.getNombre().equals("To Do")).findFirst().orElseThrow();

        assertEquals(2, columnaToDo.getTareas().size(), "Debe haber 2 tareas en la columna To Do");

        assertEquals("Hacer Frontend", columnaToDo.getTareas().get(0).getTitulo());
        assertEquals("Hacer Backend", columnaToDo.getTareas().get(1).getTitulo());
    }


    @Test
    void crearTableroLanzaExcepcionSiYaExisteNombreYEmail() {
        // 1. Preparación de los datos
        String nombreTablero = "Mi Proyecto";
        String emailCreador = "andres.m.p@um.es";
        CrearTableroCommand cmd = new CrearTableroCommand(nombreTablero, emailCreador);

        // 2. Simulamos que el usuario existe (suele ser el primer paso del servicio)
        when(usuarioRepository.buscarPorEmail(any())).thenReturn(Optional.of(mock(Usuario.class)));

        // 3. Simulamos que el usuario YA TIENE un tablero con ese mismo nombre
        Tablero tableroExistente = Tablero.crearNuevo(new TableroId("t-antiguo"), nombreTablero, "url-vieja", emailCreador);

        when(tableroRepository.obtenerTablerosPorEmailCreador(emailCreador))
                .thenReturn(List.of(tableroExistente));

        // 4. Verificamos que al intentar crear uno nuevo con ese nombre, lanza la excepción
        assertThrows(AtributoDuplicadoException.class, () ->
                tableroService.crearTablero(cmd)
        );

        // Opcional pero recomendado: Verificamos que NUNCA llega a guardarlo en BD
        verify(tableroRepository, never()).crearNuevoTablero(any());
    }


    @Test
    void obtenerTodosTablerosDelegarEnRepo() {
        when(tableroRepository.obtenerTodosTableros()).thenReturn(List.of(mock(Tablero.class)));

        List<Tablero> res = tableroService.obtenerTodosTableros();

        assertEquals(1, res.size());
        verify(tableroRepository).obtenerTodosTableros();
    }

    @Test
    void obtenerTableroPorIdDebeRetornarTablero() {
        String id = "t-99";
        Tablero t = Tablero.crearNuevo(new TableroId(id), "nombre", "url", "a@um.es");

        when(tableroRepository.obtenerTableroPorId(id)).thenReturn(Optional.of(t));

        Tablero res = tableroService.obtenerTableroPorId(id);

        assertSame(t, res);
    }

    @Test
    void obtenerTableroPorIdLanzaSiNoExiste() {
        when(tableroRepository.obtenerTableroPorId(anyString())).thenReturn(Optional.empty());

        assertThrows(EntidadNoEncontradaException.class, () -> tableroService.obtenerTableroPorId("no-existe"));
    }

    @Test
    void moverColumnaDebeLlamarActualizarOrdenColumnas() {
        String tableroId = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tableroId), "nombre", "u", "a@um.es");
        tablero.addColumna("C1", 0, 10);

        ColumnaTareas col = tablero.getColumnas().getFirst();
        String colId = col.getIdColumna().getId();

        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tablero));
        doNothing().when(tableroRepository).actualizarOrdenColumnas(any());

        tableroService.moverColumna(tableroId, colId, 1);

        verify(tableroRepository).actualizarOrdenColumnas(tablero);
    }

    @Test
    void moverTareaEntreColumnasDebePersistir() {
        String tableroId = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tableroId), "nombre", "u", "a@um.es");
        tablero.addColumna("C1", 0, 10);
        tablero.addColumna("C2", 1, 10);

        ColumnaTareas c1 = tablero.getColumnas().getFirst();
        ColumnaTareas c2 = tablero.getColumnas().getLast();

        Tarea tarea = tablero.addTareaSimple(c1.getIdColumna(), new CrearTareaSimpleCommand("t", "d", ""));
        String idTarea = tarea.getIdTarea().getId();

        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tablero));
        doNothing().when(tableroRepository).moverTareaDeColumna(tableroId, c1.getIdColumna().getId(), idTarea, c2.getIdColumna().getId());

        tableroService.moverTareaEntreColumnas(tableroId, c1.getIdColumna().getId(), idTarea, c2.getIdColumna().getId());

        verify(tableroRepository).moverTareaDeColumna(tableroId, c1.getIdColumna().getId(), idTarea, c2.getIdColumna().getId());
    }

    @Test
    void asignarEtiquetaATareaPersisteYRetorna() {
        String tableroId = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tableroId), "nombre", "u", "a@um.es");
        tablero.addColumna("C1", 0, 10);
        ColumnaTareas c = tablero.getColumnas().getFirst();

        Etiqueta etiqueta = tablero.addEtiqueta("Bug", "#F00");
        Tarea tarea = tablero.addTareaSimple(c.getIdColumna(), new CrearTareaSimpleCommand("t", "d", ""));

        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tablero));

        Tarea res = tableroService.asignarEtiquetaATarea(tableroId, c.getIdColumna().getId(), tarea.getIdTarea().getId(), etiqueta.getIdEtiqueta().getId());

        assertTrue(res.getEtiquetas().stream().anyMatch(e -> e.getNombre().equals("Bug")));
        verify(tableroRepository).asignarEtiquetaATarea(tableroId, c.getIdColumna().getId(), tarea.getIdTarea().getId(), etiqueta.getIdEtiqueta().getId());
    }

    @Test
    void quitarEtiquetaDeTareaPersisteYRetorna() {
        String tableroId = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tableroId), "nombre", "u", "a@um.es");
        tablero.addColumna("C1", 0, 10);
        ColumnaTareas c = tablero.getColumnas().getFirst();

        Etiqueta etiqueta = tablero.addEtiqueta("Bug", "#F00");
        Tarea tarea = tablero.addTareaSimple(c.getIdColumna(), new CrearTareaSimpleCommand("t", "d", ""));
        // asignamos etiqueta en memoria para simular estado inicial
        tarea.addEtiqueta(etiqueta);

        when(tableroRepository.obtenerTableroPorId(tableroId)).thenReturn(Optional.of(tablero));

        Tarea res = tableroService.quitarEtiquetaDeTarea(tableroId, c.getIdColumna().getId(), tarea.getIdTarea().getId(), etiqueta.getIdEtiqueta().getId());

        assertTrue(res.getEtiquetas().stream().noneMatch(e -> e.getNombre().equals("Bug")));
        verify(tableroRepository).quitarEtiquetaDeTarea(tableroId, c.getIdColumna().getId(), tarea.getIdTarea().getId(), etiqueta.getIdEtiqueta().getId());
    }

    @Test
    void obtenerTablerosPorUsuarioDelegarEnRepo() {
        String email = "u@um.es";
        when(tableroRepository.obtenerTablerosPorEmailCreador(email)).thenReturn(List.of(mock(Tablero.class)));

        List<Tablero> res = tableroService.obtenerTablerosPorUsuario(email);

        assertEquals(1, res.size());
        verify(tableroRepository).obtenerTablerosPorEmailCreador(email);
    }

    @Test
    void obtenerColumnasDeTableroDelegarEnRepo() {
        String tid = "T-COLS";
        when(tableroRepository.obtenerColumnasDeTablero(tid)).thenReturn(List.of(mock(ColumnaTareas.class)));

        List<ColumnaTareas> cols = tableroService.obtenerColumnasDeTablero(tid);
        assertEquals(1, cols.size());
        verify(tableroRepository).obtenerColumnasDeTablero(tid);
    }

    @Test
    void editarColumnaEnTableroPersisteYRetorna() {
        String tid = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tid), "nombre", "u", "a@a.es");
        tablero.addColumna("C1", 0, 10);
        ColumnaTareas c = tablero.getColumnas().getFirst();

        when(tableroRepository.obtenerTableroPorId(tid)).thenReturn(Optional.of(tablero));
        when(tableroRepository.editarColumna(eq(tid), any())).thenAnswer(i -> i.getArgument(1));

        EditarColumnaTareasCommand cmd = new EditarColumnaTareasCommand(c.getIdColumna().getId(), "Renamed", 0, 5, null);

        ColumnaTareas res = tableroService.editarColumnaEnTablero(tid, cmd);
        assertEquals("Renamed", res.getNombre());
        verify(tableroRepository).editarColumna(eq(tid), any());
    }

    @Test
    void eliminarColumnaEnTableroDebeBorrar() {
        String tid = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tid), "nombre", "u", "a@a.es");
        tablero.addColumna("C1", 0, 10);
        ColumnaTareas c = tablero.getColumnas().getFirst();

        when(tableroRepository.obtenerTableroPorId(tid)).thenReturn(Optional.of(tablero));
        doNothing().when(tableroRepository).eliminarColumna(tid, c.getIdColumna().getId());

        tableroService.eliminarColumnaEnTablero(tid, new EliminarColumnaTareasCommand(c.getIdColumna().getId()));

        verify(tableroRepository).eliminarColumna(tid, c.getIdColumna().getId());
    }

    @Test
    void obtenerTareasDeColumnaDelegarEnRepo() {
        String tid = "T1";
        String cid = "C1";
        when(tableroRepository.obtenerTareasDeColumna(tid, cid)).thenReturn(List.of(mock(Tarea.class)));

        List<Tarea> tareas = tableroService.obtenerTareasDeColumna(tid, cid);
        assertEquals(1, tareas.size());
        verify(tableroRepository).obtenerTareasDeColumna(tid, cid);
    }

    @Test
    void crearTareaChecklistPersisteYRetorna() {
        String tid = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tid), "nombre", "u", "a@a.es");
        tablero.addColumna("C1", 0, 10);
        ColumnaTareas c = tablero.getColumnas().getFirst();

        when(tableroRepository.obtenerTableroPorId(tid)).thenReturn(Optional.of(tablero));
        when(tableroRepository.guardarTarea(eq(tid), eq(c.getIdColumna().getId()), any())).thenAnswer(i -> i.getArgument(2));

        CrearTareaChecklistCommand cmd = new CrearTareaChecklistCommand("check", "#FFF", List.of());
        Tarea res = tableroService.crearTareaChecklist(tid, c.getIdColumna().getId(), cmd);

        assertNotNull(res);
        assertEquals("check", res.getTitulo());
        verify(tableroRepository).guardarTarea(eq(tid), eq(c.getIdColumna().getId()), any());
    }

    @Test
    void editarTareaSimplePersisteYRetorna() {
        String tid = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tid), "nombre", "u", "a@a.es");
        tablero.addColumna("C1", 0, 10);
        ColumnaTareas c = tablero.getColumnas().getFirst();
        Tarea tarea = tablero.addTareaSimple(c.getIdColumna(), new CrearTareaSimpleCommand("t", "d", ""));

        when(tableroRepository.obtenerTableroPorId(tid)).thenReturn(Optional.of(tablero));
        when(tableroRepository.editarTarea(eq(tid), eq(c.getIdColumna().getId()), any())).thenAnswer(i -> i.getArgument(2));

        EditarTareaSimpleCommand cmd = new EditarTareaSimpleCommand(tarea.getIdTarea().getId(), "new", "dd", true, "#000");
        Tarea res = tableroService.editarTareaSimple(tid, c.getIdColumna().getId(), cmd);

        assertEquals("new", res.getTitulo());
        verify(tableroRepository).editarTarea(eq(tid), eq(c.getIdColumna().getId()), any());
    }

    @Test
    void editarTareaChecklistPersisteYRetorna() {
        String tid = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tid), "nombre", "u", "a@a.es");
        tablero.addColumna("C1", 0, 10);
        ColumnaTareas c = tablero.getColumnas().getFirst();
        Tarea tarea = tablero.addTareaCheckList(c.getIdColumna(), new CrearTareaChecklistCommand("t", "", List.of()));

        when(tableroRepository.obtenerTableroPorId(tid)).thenReturn(Optional.of(tablero));
        when(tableroRepository.editarTarea(eq(tid), eq(c.getIdColumna().getId()), any())).thenAnswer(i -> i.getArgument(2));

        EditarTareaChecklistCommand cmd = new EditarTareaChecklistCommand(tarea.getIdTarea().getId(), "nt", "#000", List.of());
        Tarea res = tableroService.editarTareaChecklist(tid, c.getIdColumna().getId(), cmd);

        assertEquals("nt", res.getTitulo());
        verify(tableroRepository).editarTarea(eq(tid), eq(c.getIdColumna().getId()), any());
    }

    @Test
    void eliminarTareaEnColumnaDebeBorrar() {
        String tid = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tid), "nombre", "u", "a@a.es");
        tablero.addColumna("C1", 0, 10);
        ColumnaTareas c = tablero.getColumnas().getFirst();
        Tarea tarea = tablero.addTareaSimple(c.getIdColumna(), new CrearTareaSimpleCommand("t", "d", ""));

        when(tableroRepository.obtenerTableroPorId(tid)).thenReturn(Optional.of(tablero));
        doNothing().when(tableroRepository).eliminarTarea(tid, c.getIdColumna().getId(), tarea.getIdTarea().getId());

        tableroService.eliminarTareaEnColumna(tid, c.getIdColumna().getId(), tarea.getIdTarea().getId(), new EliminarTareaCommand(tarea.getIdTarea().getId()));

        verify(tableroRepository).eliminarTarea(tid, c.getIdColumna().getId(), tarea.getIdTarea().getId());
    }

    @Test
    void cambiarEstadoTareaPersisteEdicion() {
        String tid = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tid), "nombre", "u", "a@a.es");
        tablero.addColumna("C1", 0, 10);
        ColumnaTareas c = tablero.getColumnas().getFirst();
        Tarea tarea = tablero.addTareaSimple(c.getIdColumna(), new CrearTareaSimpleCommand("t", "d", ""));

        when(tableroRepository.obtenerTableroPorId(tid)).thenReturn(Optional.of(tablero));
        when(tableroRepository.editarTarea(eq(tid), eq(c.getIdColumna().getId()), any())).thenAnswer(i -> i.getArgument(2));

        tableroService.cambiarEstadoTarea(tid, c.getIdColumna().getId(), tarea.getIdTarea().getId(), Boolean.TRUE);

        verify(tableroRepository).editarTarea(eq(tid), eq(c.getIdColumna().getId()), any());
    }

    @Test
    void obtenerEtiquetasDeTableroRetornaEtiquetas() {
        String tid = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tid), "nombre", "u", "a@a.es");
        tablero.addEtiqueta("Bug", "#F00");

        when(tableroRepository.obtenerTableroPorId(tid)).thenReturn(Optional.of(tablero));

        List<Etiqueta> ets = tableroService.obtenerEtiquetasDeTablero(tid);
        assertEquals(1, ets.size());
    }

    @Test
    void crearEtiquetaEnTableroPersisteYRetorna() {
        String tid = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tid), "nombre", "u", "a@a.es");
        when(tableroRepository.obtenerTableroPorId(tid)).thenReturn(Optional.of(tablero));
        when(tableroRepository.crearEtiquetaEnTablero(eq(tid), any())).thenAnswer(i -> i.getArgument(1));

        CrearEtiquetaCommand cmd = new CrearEtiquetaCommand("Label", "#ABC");
        Etiqueta res = tableroService.crearEtiquetaEnTablero(tid, cmd);

        assertEquals("Label", res.getNombre());
        verify(tableroRepository).crearEtiquetaEnTablero(eq(tid), any());
    }

    @Test
    void editarEtiquetaEnTableroPersisteYRetorna() {
        String tid = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tid), "nombre", "u", "a@a.es");
        Etiqueta e = tablero.addEtiqueta("Old", "#000");

        when(tableroRepository.obtenerTableroPorId(tid)).thenReturn(Optional.of(tablero));
        when(tableroRepository.editarEtiquetaEnTablero(eq(tid), any())).thenAnswer(i -> i.getArgument(1));

        EditarEtiquetaCommand cmd = new EditarEtiquetaCommand(e.getIdEtiqueta().getId(), "New", "#111");
        Etiqueta res = tableroService.editarEtiquetaEnTablero(tid, cmd);

        assertEquals("New", res.getNombre());
        verify(tableroRepository).editarEtiquetaEnTablero(eq(tid), any());
    }

    @Test
    void obtenerEtiquetasDeTareaRetornaEtiquetas() {
        String tid = "T1";
        Tablero tablero = Tablero.crearNuevo(new TableroId(tid), "nombre", "u", "a@a.es");
        tablero.addColumna("C1", 0, 10);
        ColumnaTareas c = tablero.getColumnas().getFirst();
        Etiqueta et = tablero.addEtiqueta("X", "#F0F");
        Tarea tarea = tablero.addTareaSimple(c.getIdColumna(), new CrearTareaSimpleCommand("t", "d", ""));
        tarea.addEtiqueta(et);

        when(tableroRepository.obtenerTableroPorId(tid)).thenReturn(Optional.of(tablero));

        List<Etiqueta> res = tableroService.obtenerEtiquetasDeTarea(tid, c.getIdColumna().getId(), tarea.getIdTarea().getId());
        assertEquals(1, res.size());
    }

}
