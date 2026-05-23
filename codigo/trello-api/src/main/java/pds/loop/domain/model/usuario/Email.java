package pds.loop.domain.model.usuario;

import pds.loop.domain.exceptions.DatoInvalidoException;
import pds.loop.domain.exceptions.ReglaNegocioViolacionException;

public record Email(String value) {

	public Email {
		if (value == null || value.isBlank()) {
			throw new DatoInvalidoException("El email no puede estar vacío");
		}
		
		value = value.trim().toLowerCase();
		
		if (!value.endsWith("@um.es")) {
			throw new ReglaNegocioViolacionException("El email debe pertenecer al dominio @um.es");
		}
	}

	public static Email of(String value) {
		return new Email(value);
	}

}
