package pds.loop.domain.ports.input.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CrearTableroPlantillaDTO(
        
        @NotBlank(message = "El nombre del tablero no puede estar vacío")
        @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
        String nombreTablero,
        
        @NotBlank(message = "El email del usuario es obligatorio")
        String emailUsuario,
        
        @NotBlank(message = "El nombre del fichero YAML es obligatorio")
        String nombreFichero
        
) {}