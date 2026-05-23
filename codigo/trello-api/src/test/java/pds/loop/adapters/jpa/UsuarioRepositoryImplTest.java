package pds.loop.adapters.jpa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pds.loop.adapters.jpa.entity.UsuarioEntity;
import pds.loop.adapters.jpa.repository.UsuarioJpaRepository;
import pds.loop.adapters.mappers.UsuarioMapper;
import pds.loop.domain.model.usuario.Email;
import pds.loop.domain.model.usuario.Usuario;
import pds.loop.domain.model.usuario.UsuarioId;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioRepositoryImplTest {

    @Mock
    private UsuarioJpaRepository jpa;

    @Mock
    private UsuarioMapper mapper;

    @InjectMocks
    private UsuarioRepositoryImpl repository;

    @Test
    @DisplayName("save - Debe llamar al mapper y al repositorio JPA")
    void saveDebeLlamarAJpaYMapper() {
        // Arrange
        Usuario usuario = new Usuario(new UsuarioId("U1"), new Email("test@um.es"), "Test");
        UsuarioEntity entity = new UsuarioEntity("U1", "test@um.es", "Test");
        
        when(mapper.toEntity(usuario)).thenReturn(entity);

        // Act
        repository.save(usuario);

        // Assert
        verify(mapper).toEntity(usuario);
        verify(jpa).save(entity);
    }

    @Test
    @DisplayName("findById - Debe retornar usuario cuando existe")
    void findByIdDebeRetornarUsuarioCuandoExiste() {
        // Arrange
        UsuarioId id = new UsuarioId("U1");
        UsuarioEntity entity = new UsuarioEntity("U1", "test@um.es", "Test");
        Usuario model = new Usuario(id, new Email("test@um.es"), "Test");

        when(jpa.findById("U1")).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        Optional<Usuario> resultado = repository.findById(id);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("U1", resultado.get().getId().getId());
        verify(jpa).findById("U1");
    }

    @Test
    @DisplayName("buscarPorEmail - Debe retornar usuario cuando existe el email")
    void buscarPorEmailDebeRetornarUsuarioCuandoExiste() {
        // Arrange
        Email email = new Email("test@um.es");
        UsuarioEntity entity = new UsuarioEntity("U1", "test@um.es", "Test");
        Usuario model = new Usuario(new UsuarioId("U1"), email, "Test");

        when(jpa.findByEmail(email.value())).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        Optional<Usuario> resultado = repository.buscarPorEmail(email);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals("test@um.es", resultado.get().getEmail());
    }

    @Test
    @DisplayName("buscarTodos - Debe retornar la lista completa de usuarios")
    void buscarTodosDebeRetornarLista() {
        // Arrange
        UsuarioEntity e1 = new UsuarioEntity("U1", "a@um.es", "A");
        UsuarioEntity e2 = new UsuarioEntity("U2", "b@um.es", "B");
        
        when(jpa.findAll()).thenReturn(List.of(e1, e2));
        when(mapper.toModel(any())).thenReturn(mock(Usuario.class));

        // Act
        List<Usuario> resultado = repository.buscarTodos();

        // Assert
        assertEquals(2, resultado.size());
        verify(jpa).findAll();
        verify(mapper, times(2)).toModel(any());
    }

    @Test
    @DisplayName("actualizar - Debe modificar campos y guardar cuando el usuario existe")
    void actualizarDebeModificarYGuardarCuandoExiste() {
        // Arrange
        UsuarioId id = new UsuarioId("U1");
        Usuario usuarioEditado = new Usuario(id, new Email("test@um.es"), "Nuevo Nombre");
        UsuarioEntity entityEnBD = new UsuarioEntity("U1", "test@um.es", "Viejo Nombre");

        when(jpa.findById("U1")).thenReturn(Optional.of(entityEnBD));
        when(jpa.save(entityEnBD)).thenReturn(entityEnBD);
        when(mapper.toModel(entityEnBD)).thenReturn(usuarioEditado);

        // Act
        Usuario resultado = repository.actualizar(usuarioEditado);

        // Assert
        assertEquals("Nuevo Nombre", entityEnBD.getNombre());
        assertNotNull(resultado);
        verify(jpa).save(entityEnBD);
    }

    @Test
    @DisplayName("actualizar - Debe lanzar NoSuchElementException cuando el usuario no existe")
    void actualizarDebeLanzarExcepcionCuandoNoExiste() {
        // Arrange
        Usuario usuario = new Usuario(new UsuarioId("no-existe"), new Email("e@um.es"), "N");
        when(jpa.findById("no-existe")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> repository.actualizar(usuario));
        verify(jpa, never()).save(any());
    }

    @Test
    @DisplayName("eliminar - Debe llamar a delete cuando el usuario existe")
    void eliminarDebeLlamarADeleteCuandoExiste() {
        // Arrange
        UsuarioId id = new UsuarioId("U1");
        when(jpa.existsById("U1")).thenReturn(true);

        // Act
        repository.eliminar(id);

        // Assert
        verify(jpa).deleteById("U1");
    }

    @Test
    @DisplayName("eliminar - Debe lanzar NoSuchElementException cuando el ID no existe")
    void eliminarDebeLanzarExcepcionCuandoNoExiste() {
        // Arrange
        UsuarioId id = new UsuarioId("U-FANTASMA");
        when(jpa.existsById("U-FANTASMA")).thenReturn(false);

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> repository.eliminar(id));
        verify(jpa, never()).deleteById(anyString());
    }
}