package pds.loop.adapters.mappers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pds.loop.adapters.jpa.entity.UsuarioEntity;
import pds.loop.domain.model.usuario.Email;
import pds.loop.domain.model.usuario.Usuario;
import pds.loop.domain.model.usuario.UsuarioId;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioMapperTest {

    private UsuarioMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new UsuarioMapper();
    }

    @Test
    @DisplayName("toEntity - Debe convertir el modelo de dominio a la entidad JPA")
    void toEntityDebeMapearCamposCorrectamente() {
        // Arrange
        UsuarioId id = new UsuarioId("U-123");
        Email email = new Email("test@um.es");
        Usuario usuario = new Usuario(id, email, "Pablo");

        // Act
        UsuarioEntity entity = mapper.toEntity(usuario);

        // Assert
        assertNotNull(entity);
        assertEquals("U-123", entity.getIdUsuario());
        assertEquals("test@um.es", entity.getEmail());
        assertEquals("Pablo", entity.getNombre());
    }

    @Test
    @DisplayName("toModel - Debe reconstruir el objeto de dominio desde la entidad JPA")
    void toModelDebeReconstruirUsuarioCorrectamente() {
        // Arrange
        UsuarioEntity entity = new UsuarioEntity("U-999", "admin@um.es", "Admin");

        // Act
        Usuario model = mapper.toModel(entity);

        // Assert
        assertNotNull(model);
        assertEquals("U-999", model.getId().getId());
        assertEquals("admin@um.es", model.getEmail());
        assertEquals("Admin", model.getNombre());
    }
}