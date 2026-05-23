package pds.loop.domain.model.usuario;

import java.time.LocalDateTime;

public record CodigoLogin(String codigo, LocalDateTime fechaExpiracion) {}