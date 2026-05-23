package pds.loop.domain.ports.output;

import java.time.LocalDateTime;
import java.util.Optional;

import pds.loop.domain.model.usuario.CodigoLogin;

public interface CodigoLoginRepository {

	void guardarCodigo(String email, String codigo, LocalDateTime expiracion);

	Optional<CodigoLogin> obtenerCodigoPorEmail(String email);

	void eliminarCodigo(String email);
}