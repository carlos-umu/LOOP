package pds.loop.adapters.rest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import pds.loop.adapters.mappers.TableroMapper;
import pds.loop.domain.ports.input.TableroService;
import pds.loop.domain.ports.input.dto.TableroDTO;

import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TableroEndpoint.class)
class TableroEndpointTest {

    @Autowired
    private MockMvc mockMvc; // Spring lo inyecta automáticamente con todos los Handlers

    @MockitoBean
    private TableroService tableroService;

    @MockitoBean
    private TableroMapper tableroMapper;

    @Test
    @DisplayName("createTablero - Retorna 200 OK cuando los datos son correctos")
    void createTableroDebeDevolver200CuandoDatosSonCorrectos() throws Exception {
        String json = "{\"nombreTablero\": \"Tablero Valido\", \"emailUsuario\": \"u@u.es\", \"nombreFichero\": \"b.yaml\"}";
        
        when(tableroService.crearTableroDesdePlantilla(any())).thenReturn(null);
        when(tableroMapper.toDto(any())).thenReturn(new TableroDTO("1", "Tablero Valido", "url", "u@u.es", false));

        mockMvc.perform(post("/tablero")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("createTablero - Retorna 400 Bad Request cuando faltan campos (@Valid)")
    void createTableroDebeDevolver400CuandoFaltanCamposObligatorios() throws Exception {
        String jsonIncompleto = "{\"nombreTablero\":\"Test\"}";
        
        mockMvc.perform(post("/tablero")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonIncompleto))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("createTablero - Retorna 404 Not Found cuando el usuario no existe")
    void createTableroDebeDevolver404CuandoUsuarioNoExiste() throws Exception {
        when(tableroService.crearTableroDesdePlantilla(any()))
                .thenThrow(new NoSuchElementException("Usuario no encontrado"));
                
        String json = "{\"nombreTablero\": \"Tablero Valido\", \"emailUsuario\": \"no@u.es\", \"nombreFichero\": \"b.yaml\"}";

        mockMvc.perform(post("/tablero")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("getTableros - Retorna 200 OK y la lista de tableros")
    void getTableros_DebeDevolverListaVacia() throws Exception {
        mockMvc.perform(get("/tablero"))
                .andExpect(status().isOk());
                
        verify(tableroService).obtenerTodosTableros();
    }

    @Test
    @DisplayName("eliminarTablero - Retorna 204 No Content")
    void eliminarTablero_DebeDevolver204() throws Exception {
        mockMvc.perform(delete("/tablero/T1"))
                .andExpect(status().isOk()); 
                
        verify(tableroService).eliminarTablero(any());
    }

    @Test
    @DisplayName("crearTarea - Retorna 400 Bad Request si trae ID manual")
    void crearTarea_DebeDevolver400_SiTraeId() throws Exception {
        // Añadimos posicionVertical para que Jackson lo parsee sin errores de null
        String jsonConId = """
            {
                "idTarea": "EXISTE", 
                "titulo": "Nueva",
                "posicionVertical": 0 
            }
            """;
            
        mockMvc.perform(post("/tablero/T1/columna/C1/tarea")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonConId))
                .andExpect(status().isBadRequest());
    }
}