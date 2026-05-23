package pds.loop.adapters.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import pds.loop.domain.ports.input.UsuarioService;
import pds.loop.domain.ports.input.dto.TableroDTO;
import pds.loop.domain.ports.input.dto.UsuarioDTO;
import pds.loop.domain.ports.input.requests.usuario.EditarUsuarioCommand;
import pds.loop.domain.ports.input.requests.usuario.LoginCommand;
import pds.loop.domain.ports.input.requests.usuario.RegistrarUsuarioCommand;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioEndpoint.class)
class UsuarioEndpointTest {

    @Autowired
    private MockMvc mockMvc; // Simula las peticiones HTTP

    private final ObjectMapper objectMapper = new ObjectMapper(); // Para convertir objetos a JSON y viceversa

    @MockitoBean
    private UsuarioService usuarioService; // Mock del servicio de dominio

    // ==============================================================================================
    // 1. TESTS DE SOLICITAR CÓDIGO (POST /usuarios/solicitar-codigo)
    // ==============================================================================================

    @Test
    @DisplayName("solicitarCodigo - Retorna 200 OK si todo va bien")
    void solicitarCodigoRetorna200Ok() throws Exception {
        LoginCommand request = new LoginCommand("test@um.es");
        doNothing().when(usuarioService).solicitarCodigoLogin(request.email());

        mockMvc.perform(post("/usuarios/solicitar-codigo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(usuarioService).solicitarCodigoLogin(request.email());
    }

    @Test
    @DisplayName("solicitarCodigo - Retorna 400 Bad Request si el email es inválido")
    void solicitarCodigoRetorna400BadRequest() throws Exception {
        LoginCommand request = new LoginCommand("correo-invalido");
        doThrow(new IllegalArgumentException("Email inválido")).when(usuarioService).solicitarCodigoLogin(request.email());

        mockMvc.perform(post("/usuarios/solicitar-codigo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // ==============================================================================================
    // 2. TESTS DE VERIFICAR CÓDIGO (POST /usuarios/verificar-codigo)
    // ==============================================================================================

    @Test
    @DisplayName("verificarCodigo - Retorna 200 OK y el DTO si el código es correcto")
    void verificarCodigoRetorna200Ok() throws Exception {
        RegistrarUsuarioCommand request = new RegistrarUsuarioCommand("test@um.es", "123456");
        UsuarioDTO mockDto = new UsuarioDTO("u-1", "test@um.es", "test");

        when(usuarioService.verificarCodigoYAcceder(request.email(), request.codigo())).thenReturn(mockDto);

        mockMvc.perform(post("/usuarios/verificar-codigo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("u-1"))
                .andExpect(jsonPath("$.email").value("test@um.es"))
                .andExpect(jsonPath("$.nombre").value("test"));
    }

    @Test
    @DisplayName("verificarCodigo - Retorna 401 Unauthorized si el código es incorrecto/caducado")
    void verificarCodigoRetorna401Unauthorized() throws Exception {
        RegistrarUsuarioCommand request = new RegistrarUsuarioCommand("test@um.es", "000000");

        doThrow(new IllegalArgumentException("Código incorrecto")).when(usuarioService)
                .verificarCodigoYAcceder(request.email(), request.codigo());

        mockMvc.perform(post("/usuarios/verificar-codigo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // ==============================================================================================
    // 3. TESTS DE OBTENER USUARIOS (GET)
    // ==============================================================================================

    @Test
    @DisplayName("obtenerTodos - Retorna 200 OK y la lista de usuarios")
    void obtenerTodosRetorna200Ok() throws Exception {
        List<UsuarioDTO> lista = List.of(
                new UsuarioDTO("u-1", "a@um.es", "Usuario A"),
                new UsuarioDTO("u-2", "b@um.es", "Usuario B")
        );
        when(usuarioService.obtenerTodosLosUsuarios()).thenReturn(lista);

        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Usuario A"));
    }

    @Test
    @DisplayName("obtenerPorId - Retorna 200 OK si existe")
    void obtenerPorIdRetorna200Ok() throws Exception {
        UsuarioDTO mockDto = new UsuarioDTO("u-1", "test@um.es", "test");
        when(usuarioService.obtenerUsuario("u-1")).thenReturn(Optional.of(mockDto));

        mockMvc.perform(get("/usuarios/u-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("u-1"));
    }

    @Test
    @DisplayName("obtenerPorId - Retorna 404 Not Found si no existe")
    void obtenerPorIdRetorna404NotFound() throws Exception {
        when(usuarioService.obtenerUsuario("u-999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/usuarios/u-999"))
                .andExpect(status().isNotFound());
    }

    // ==============================================================================================
    // 4. TESTS DE EDITAR Y ELIMINAR (PUT / DELETE)
    // ==============================================================================================

    @Test
    @DisplayName("editarUsuario - Retorna 200 OK si se edita correctamente")
    void editarUsuarioRetorna200Ok() throws Exception {
        EditarUsuarioCommand request = new EditarUsuarioCommand("u-1", "Nuevo Nombre");
        UsuarioDTO mockDto = new UsuarioDTO("u-1", "test@um.es", "Nuevo Nombre");

        when(usuarioService.editarUsuario("u-1", "Nuevo Nombre")).thenReturn(mockDto);

        mockMvc.perform(put("/usuarios/u-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Nuevo Nombre"));
    }

    @Test
    @DisplayName("editarUsuario - Retorna 404 Not Found si el usuario a editar no existe")
    void editarUsuarioRetorna404NotFound() throws Exception {
        EditarUsuarioCommand request = new EditarUsuarioCommand("Nuevo Nombre", "usuario");
        doThrow(new NoSuchElementException("Usuario no encontrado"))
                .when(usuarioService).editarUsuario(anyString(), anyString());

        mockMvc.perform(put("/usuarios/u-999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("eliminarUsuario - Retorna 204 No Content si se borra bien")
    void eliminarUsuarioRetorna204NoContent() throws Exception {
        doNothing().when(usuarioService).eliminarUsuario("u-1");

        mockMvc.perform(delete("/usuarios/u-1"))
                .andExpect(status().isNoContent()); // 204
    }

    @Test
    @DisplayName("eliminarUsuario - Retorna 404 Not Found si no existe el usuario a borrar")
    void eliminarUsuarioRetorna404NotFound() throws Exception {
        doThrow(new NoSuchElementException("Usuario no encontrado"))
                .when(usuarioService).eliminarUsuario("u-999");

        mockMvc.perform(delete("/usuarios/u-999"))
                .andExpect(status().isNotFound()); // 404
    }

    // ==============================================================================================
    // 5. TESTS DE OBTENER TABLEROS DE USUARIO
    // ==============================================================================================

    @Test
    @DisplayName("obtenerTablerosDeUsuario - Retorna 200 OK y la lista de tableros")
    void obtenerTablerosDeUsuarioRetorna200Ok() throws Exception {
        List<TableroDTO> mockTableros = List.of(
                new TableroDTO("t-1", "Tablero 1", "url", "a@um.es", false)
        );
        when(usuarioService.obtenerTablerosDeUsuario("u-1")).thenReturn(mockTableros);

        mockMvc.perform(get("/usuarios/u-1/tableros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].idTablero").value("t-1"));
    }

    @Test
    @DisplayName("obtenerTablerosDeUsuario - Retorna 404 si el usuario no existe")
    void obtenerTablerosDeUsuarioRetorna404NotFound() throws Exception {
        doThrow(new NoSuchElementException("Usuario no encontrado"))
                .when(usuarioService).obtenerTablerosDeUsuario("u-999");

        mockMvc.perform(get("/usuarios/u-999/tableros"))
                .andExpect(status().isNotFound());
    }
}