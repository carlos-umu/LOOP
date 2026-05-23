package pds.loop.domain.ports.input.requests.usuario;

public record EditarUsuarioCommand(String idUsuario, String nombre) {
	// El email no se edita
}