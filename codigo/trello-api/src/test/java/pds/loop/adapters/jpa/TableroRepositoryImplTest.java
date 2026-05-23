package pds.loop.adapters.jpa;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pds.loop.adapters.jpa.entity.ColumnaTareasEntity;
import pds.loop.adapters.jpa.entity.EtiquetaEntity;
import pds.loop.adapters.jpa.entity.TableroEntity;
import pds.loop.adapters.jpa.entity.TareaEntity;
import pds.loop.adapters.jpa.repository.TableroJpaRepository;
import pds.loop.adapters.mappers.TableroMapper;
import pds.loop.domain.exceptions.EntidadNoEncontradaException;
import pds.loop.domain.model.tablero.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@Transactional
class TableroRepositoryImplTest {

    @Mock
    private TableroJpaRepository jpa;

    @Mock
    private TableroMapper mapper;

    @InjectMocks
    private TableroRepositoryImpl repository;

    @Test
    void crearNuevoTableroDebeLlamarAJpaYMapper() {
        Tablero tableroDominio = Tablero.crearNuevo(null, "Test", "url", "user@um.es");
        TableroEntity entityGuardada = new TableroEntity("id-123", "Test", "url", "user@um.es", false);

        when(jpa.save(any(TableroEntity.class))).thenReturn(entityGuardada);
        when(mapper.toModel(entityGuardada)).thenReturn(Tablero.crearNuevo(new TableroId("id-123"), "Test", "url", "user@um.es"));

        Tablero resultado = repository.crearNuevoTablero(tableroDominio);

        assertNotNull(resultado);
        assertEquals("id-123", resultado.getIdTablero().getId());
        verify(jpa, times(1)).save(any(TableroEntity.class));
    }

    @Test
    void editarTableroDebeActualizarCamposCuandoExiste() {
        String idStr = "id-existente";
        Tablero domain = Tablero.crearNuevo(new TableroId(idStr), "Nuevo Nombre", "url", "email");
        domain.setBloqueadoTablero(true);
        TableroEntity entityEnBaseDatos = new TableroEntity(idStr, "Viejo Nombre", "url", "email", false);

        when(jpa.findById(idStr)).thenReturn(Optional.of(entityEnBaseDatos));
        when(jpa.save(entityEnBaseDatos)).thenReturn(entityEnBaseDatos);
        when(mapper.toModel(any())).thenReturn(domain);

        repository.editarTablero(domain);

        assertEquals("Nuevo Nombre", entityEnBaseDatos.getNombreTablero());
        assertTrue(entityEnBaseDatos.getBloqueadoTablero());
        verify(jpa).save(entityEnBaseDatos);
    }

    @Test
    void editarTableroDebeLanzarExcepcionCuandoNoExiste() {
        Tablero domain = Tablero.crearNuevo(new TableroId("no-existe"), "Nombre", "url", "email");
        when(jpa.findById("no-existe")).thenReturn(Optional.empty());

        assertThrows(EntidadNoEncontradaException.class, () -> repository.editarTablero(domain));
        verify(jpa, never()).save(any());
    }

    @Test
    void eliminarTableroDebeLlamarADeleteCuandoExiste() {
        String id = "id-borrar";
        when(jpa.existsById(id)).thenReturn(true);

        repository.eliminarTablero(id);

        verify(jpa).deleteById(id);
    }

    @Test
    void eliminarTableroDebeLanzarExcepcionCuandoNoExiste() {
        String id = "id-fantasma";
        when(jpa.existsById(id)).thenReturn(false);

        assertThrows(EntidadNoEncontradaException.class, () -> repository.eliminarTablero(id));
        verify(jpa, never()).deleteById(anyString());
    }

    @Test
    void crearColumnaNoDebeLanzarError500() {
        String tableroId = "T-100";
        String idColumnaComun = "C-TEST-500";

        TableroEntity tableroEntity = new TableroEntity(tableroId, "Test", "url", "a@um.es", false);

        when(jpa.findById(tableroId)).thenReturn(Optional.of(tableroEntity));
        when(jpa.save(any(TableroEntity.class))).thenReturn(tableroEntity);

        // El Mapper debe devolver una entidad con el MISMO ID que enviamos
        ColumnaTareasEntity colEntityJPA = new ColumnaTareasEntity(idColumnaComun, "Lista Nueva", 1, 0, tableroEntity);
        ColumnaTareas colModel = new ColumnaTareas(new ColumnaTareasId(idColumnaComun), "Lista Nueva", 1, tableroId, 0);

        when(mapper.columnaToEntity(colModel, tableroEntity)).thenReturn(colEntityJPA);

        when(mapper.columnaToModel(colEntityJPA)).thenReturn(colModel);

        // Creamos la columna con el ID coincidente
        ColumnaTareas nuevaCol = new ColumnaTareas(new ColumnaTareasId(idColumnaComun), "Lista Nueva", 1, tableroId, 0);

        assertDoesNotThrow(() -> {
            ColumnaTareas guardada = repository.guardarColumna(tableroId, nuevaCol);
            assertEquals("Lista Nueva", guardada.getNombre());
        });

        verify(jpa).save(tableroEntity);
    }

    @Test
    void obtenerColumnasDeTableroDebeRetornarListaCuandoExiste() {
        String tableroId = "tab-1";

        // Creamos la entidad y le añadimos una columna mockeada
        TableroEntity entity = new TableroEntity(tableroId, "Test", "url", "user@um.es", false);

        ColumnaTareasEntity colEntity2 = new ColumnaTareasEntity("C2","Columna Test2",1, 10, entity);
        entity.getColumnas().add(colEntity2);

        when(jpa.findById(tableroId)).thenReturn(Optional.of(entity));
        ColumnaTareas colModel = new ColumnaTareas(new ColumnaTareasId("C2"), "Columna Test2", 1, "T-1", 10) ;

        when(mapper.columnaToModel(colEntity2)).thenReturn(colModel);

        List<ColumnaTareas> resultado = repository.obtenerColumnasDeTablero(tableroId);

        assertNotNull(resultado);
        assertEquals(1, resultado.size(), "La lista debería tener exactamente una columna");
        assertEquals(colModel, resultado.getFirst());

        verify(jpa).findById(tableroId);
        verify(mapper).columnaToModel(colEntity2);
    }

    @Test
    void obtenerColumnasDeTableroDebeLanzarExcepcionCuandoNoExiste() {
        String idInexistente = "id-no-existe";
        when(jpa.findById(idInexistente)).thenReturn(Optional.empty());

        assertThrows(EntidadNoEncontradaException.class,
                () -> repository.obtenerColumnasDeTablero(idInexistente));

        verify(jpa).findById(idInexistente);
        verifyNoInteractions(mapper);
    }

    // TEST: Editar columna (Mapeo de campos)
    @Test
    void editarColumnaDebeActualizarCamposMapeadosYGuardar() {
        String tId = "T1";
        TableroEntity tEntity = new TableroEntity(tId, "T", "u", "a@um.es", false);
        ColumnaTareasEntity cEntity = new ColumnaTareasEntity("C1", "Viejo", 0, 0, tEntity);
        tEntity.getColumnas().add(cEntity);

        when(jpa.findById(tId)).thenReturn(Optional.of(tEntity));
        ColumnaTareas modelEditado = new ColumnaTareas(new ColumnaTareasId("C1"), "Nuevo", 5, tId, 20);

        repository.editarColumna(tId, modelEditado);

        assertEquals("Nuevo", cEntity.getNombre());
        assertEquals(5, cEntity.getPosicionHorizontal());
        assertEquals(20, cEntity.getLimiteTareas());
        verify(jpa).save(tEntity);
    }

    // TEST: Eliminar tarea (Orphan removal)
    @Test
    void eliminarTareaDebeQuitarlaDeLaListaDeLaEntidad() {
        String tId = "T1";
        String cId = "C1";
        TableroEntity tEntity = new TableroEntity(tId, "T", "u", "a@a.es", false);
        ColumnaTareasEntity cEntity = new ColumnaTareasEntity(cId, "Col", 0, 0, tEntity);
        TareaEntity tarea = new pds.loop.adapters.jpa.entity.TareaSimpleEntity();
        tarea.setIdTarea("T-BORRAR");
        cEntity.getTareas().add(tarea);
        tEntity.getColumnas().add(cEntity);

        when(jpa.findById(tId)).thenReturn(Optional.of(tEntity));

        repository.eliminarTarea(tId, cId, "T-BORRAR");

        assertEquals(0, cEntity.getTareas().size());
        verify(jpa).save(tEntity);
    }

    @Test
    void eliminarColumnaDebeBorrarDeLaListaYGuardar() {
        String tableroId = "T1";
        String colId = "C-BORRAR";
        TableroEntity entity = new TableroEntity();
        ColumnaTareasEntity colEntity = new ColumnaTareasEntity(colId, "Borrar", 0, 10, entity);
        entity.getColumnas().add(colEntity);

        when(jpa.findById(tableroId)).thenReturn(Optional.of(entity));

        repository.eliminarColumna(tableroId, colId);

        assertEquals(0, entity.getColumnas().size());
        verify(jpa).save(entity); // Verificamos que se persiste el cambio en el agregado
    }

    @Test
    void guardarEtiquetaDebeMapearCorrectamenteAEntity() {
        String tableroId = "T1";
        TableroEntity entity = new TableroEntity();
        when(jpa.findById(tableroId)).thenReturn(Optional.of(entity));

        Etiqueta etiquetaDominio = new Etiqueta(new EtiquetaId("E1"), "Urgente", "#FF0000");
        EtiquetaEntity etiquetaEntity = new EtiquetaEntity("E1", "Urgente", "#FF0000", entity);

        when(mapper.etiquetaToEntity(any(), any())).thenReturn(etiquetaEntity);

        repository.crearEtiquetaEnTablero(tableroId, etiquetaDominio);

        assertThat(entity.getEtiquetas().size() == 1);
        verify(mapper).etiquetaToEntity(etiquetaDominio, entity);
        verify(jpa).save(entity);
    }
}