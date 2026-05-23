package pds.loop.adapters.jpa;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pds.loop.adapters.jpa.entity.CodigoLoginEntity;
import pds.loop.adapters.jpa.repository.CodigoLoginJpaRepository;
import pds.loop.domain.model.usuario.CodigoLogin;

@ExtendWith(MockitoExtension.class)
class CodigoLoginRepositoryImplTest {

    @Mock
    private CodigoLoginJpaRepository jpaRepository; // Simulamos la base de datos de Spring

    @InjectMocks
    private CodigoLoginRepositoryImpl repositoryImpl; // Instanciamos tu adaptador inyectando el mock

    @Test
    @DisplayName("guardarCodigo - Debe crear la Entity correctamente y enviarla a guardar")
    void guardarCodigoMapeaYGuardaCorrectamente() {
        // Preparación
        String email = "test@um.es";
        String codigo = "123456";
        LocalDateTime expiracion = LocalDateTime.now().plusMinutes(5);

        // Acción
        repositoryImpl.guardarCodigo(email, codigo, expiracion);

        // Verificación
        // Capturamos la entidad que el adaptador intentó guardar en la base de datos
        ArgumentCaptor<CodigoLoginEntity> captor = ArgumentCaptor.forClass(CodigoLoginEntity.class);
        verify(jpaRepository).save(captor.capture());

        CodigoLoginEntity entidadGuardada = captor.getValue();

        // Verificamos que los datos se han pasado bien a la entidad JPA
        assertEquals(codigo, entidadGuardada.getCodigo());
        assertEquals(expiracion, entidadGuardada.getFechaExpiracion());
        assertEquals(email, entidadGuardada.getEmail());
    }

    @Test
    @DisplayName("obtenerCodigoPorEmail - Si existe en BD, lo mapea al objeto de Dominio")
    void obtenerCodigoPorEmailRetornaObjetoDeDominioSiExiste() {
        // Preparación
        String email = "test@um.es";
        String codigo = "123456";
        LocalDateTime expiracion = LocalDateTime.now().plusMinutes(5);

        // Simulamos lo que devolvería la base de datos (una Entity)
        CodigoLoginEntity entityDeBaseDeDatos = new CodigoLoginEntity(email, codigo, expiracion);
        when(jpaRepository.findById(email)).thenReturn(Optional.of(entityDeBaseDeDatos));

        // Acción
        Optional<CodigoLogin> resultado = repositoryImpl.obtenerCodigoPorEmail(email);

        // Verificación
        assertTrue(resultado.isPresent(), "Debe devolver un Optional con contenido");
        assertEquals(codigo, resultado.get().codigo(), "El código debe mapearse correctamente");
        assertEquals(expiracion, resultado.get().fechaExpiracion(), "La fecha debe mapearse correctamente");
    }

    @Test
    @DisplayName("obtenerCodigoPorEmail - Si no existe en BD, retorna Optional vacío")
    void obtenerCodigoPorEmailRetornaVacioSiNoExiste() {
        // Preparación
        String email = "no-existe@um.es";
        when(jpaRepository.findById(email)).thenReturn(Optional.empty()); // La BD dice que no hay nada

        // Acción
        Optional<CodigoLogin> resultado = repositoryImpl.obtenerCodigoPorEmail(email);

        // Verificación
        assertTrue(resultado.isEmpty(), "Debe devolver un Optional vacío");
    }

    @Test
    @DisplayName("eliminarCodigo - Delega la eliminación al repositorio JPA por ID (email)")
    void eliminarCodigoLlamaAlBorradoJPA() {
        // Preparación
        String email = "test@um.es";

        // Acción
        repositoryImpl.eliminarCodigo(email);

        // Verificación
        // Comprobamos que el adaptador simplemente pasa la orden de borrado al JPA usando el email
        verify(jpaRepository).deleteById(email);
    }
}