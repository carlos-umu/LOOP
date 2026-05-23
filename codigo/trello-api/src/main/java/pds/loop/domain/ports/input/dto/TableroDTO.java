package pds.loop.domain.ports.input.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TableroDTO(
		String idTablero,

		@NotBlank(message = "El nombre del tablero no puede estar vacío")
		@Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
		String nombreTablero,

		String urlTablero,

		@NotNull(message = "El email es obligatorio")
		@Email(message = "Debe ser un formato de email válido")
		String emailCreador,

		@NotNull(message = "El estado de bloqueo debe estar definido")
		Boolean bloqueadoTablero

) {
	public TableroDTO() {
		this(null, null, null, null, null);
	}

	/*
	 * GETTERS && SETTERS
	 */
	public String getIdTablero() {
		return idTablero;
	}

	public String getNombreTablero() {
		return nombreTablero;
	}

	public String getUrlTablero() {
		return urlTablero;
	}

	public String getEmailCreador() {
		return emailCreador;
	}

	public Boolean isBloqueadoTablero() {
		return bloqueadoTablero;
	}

	/*
	 * HASHCODE && EQUALS SE GENERAN AUTOMATICAMENTE AL SER RECORDS
	 */
}