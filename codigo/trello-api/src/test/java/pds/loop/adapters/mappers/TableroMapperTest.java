package pds.loop.adapters.mappers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pds.loop.adapters.jpa.entity.*;
import pds.loop.domain.model.tablero.*;
import pds.loop.domain.ports.input.dto.TableroDTO;
import pds.loop.domain.ports.input.dto.TareaDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TableroMapperTest {

    private TableroMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TableroMapper();
    }

    @Test
    @DisplayName("toModel - Debe reconstruir un Tablero completo con sus columnas y etiquetas")
    void toModelDebeMapearTableroCompleto() {
        // Arrange
        TableroEntity entity = new TableroEntity("T1", "Mi Tablero", "url-1", "user@um.es", false);
        
        ColumnaTareasEntity colEntity = new ColumnaTareasEntity("C1", "To Do", 0, 10, entity);
        TareaSimpleEntity tareaEntity = new TareaSimpleEntity();
        tareaEntity.setIdTarea("TA1");
        tareaEntity.setTitulo("Tarea Test");
        tareaEntity.setColumna(colEntity);
        colEntity.getTareas().add(tareaEntity);
        
        entity.setColumnas(List.of(colEntity));
        entity.setEtiquetas(List.of(new EtiquetaEntity("E1", "Urgente", "#FF0000", entity)));

        // Act
        Tablero model = mapper.toModel(entity);

        // Assert
        assertNotNull(model);
        assertEquals("T1", model.getIdTablero().getId());
        assertEquals(1, model.getColumnas().size());
        assertEquals(1, model.getEtiquetas().size());
        assertEquals("To Do", model.getColumnas().get(0).getNombre());
    }

    @Test
    @DisplayName("toEntity - Debe convertir el modelo Tablero a entidad JPA")
    void toEntityDebeConvertirAModeloJPA() {
        // Arrange
        Tablero model = Tablero.reconstruir(new TableroId("T1"), "Test", "url", "u@u.es", true, List.of(), List.of());

        // Act
        TableroEntity entity = mapper.toEntity(model);

        // Assert
        assertEquals("T1", entity.getIdTablero());
        assertEquals("Test", entity.getNombreTablero());
        assertTrue(entity.getBloqueadoTablero());
    }

    @Test
    @DisplayName("tareaToDto - Debe mapear correctamente una TareaSimple a DTO")
    void tareaToDtoDebeMapearTareaSimple() {
        // Arrange
        TareaSimple tarea = new TareaSimple(new TareaId("S1"), "Simple", "Desc", false, "C1", "#000");

        // Act
        TareaDTO dto = mapper.tareaToDto(tarea);

        // Assert
        assertEquals("S1", dto.idTarea());
        assertEquals("SIMPLE", dto.tipo());
        assertEquals("Desc", dto.descripcion());
        assertNull(dto.checklist());
    }

    @Test
    @DisplayName("tareaToDto - Debe mapear correctamente una TareaChecklist a DTO")
    void tareaToDtoDebeMapearTareaChecklist() {
        // Arrange
        TareaChecklist tarea = new TareaChecklist(new TareaId("CH1"), "Check", false, "C1", "#FFF");
        tarea.addItem(new ItemChecklist("I1", "Item 1", true));

        // Act
        TareaDTO dto = mapper.tareaToDto(tarea);

        // Assert
        assertEquals("CH1", dto.idTarea());
        assertEquals("CHECKLIST", dto.tipo());
        assertNotNull(dto.checklist());
        assertEquals(1, dto.checklist().size());
        assertTrue(dto.checklist().get(0).completado());
    }

    @Test
    @DisplayName("columnaToDto - Debe incluir la lista de tareas en el DTO de columna")
    void columnaToDtoDebeIncluirTareas() {
        // Arrange
        ColumnaTareas col = new ColumnaTareas(new ColumnaTareasId("C1"), "Col", 0, "T1", 5);
        col.addTarea(new TareaSimple(new TareaId("T1"), "T", "D", false, "C1", "#000"));

        // Act
        var dto = mapper.columnaToDto(col);

        // Assert
        assertEquals(1, dto.getTareas().size());
        assertEquals("T", dto.getTareas().get(0).titulo());
    }

    @Test
    @DisplayName("toDto - Debe mapear el Tablero a su DTO de transporte")
    void toDtoDebeMapearTableroADto() {
        // Arrange
        Tablero model = Tablero.reconstruir(new TableroId("T1"), "Tab", "url", "e@e.es", false, List.of(), List.of());

        // Act
        TableroDTO dto = mapper.toDto(model);

        // Assert
        assertEquals("T1", dto.idTablero());
        assertEquals("Tab", dto.nombreTablero());
    }
}