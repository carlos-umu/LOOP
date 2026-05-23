package pds.loop.domain.exceptions;

@SuppressWarnings("serial")
public class EntidadNoEncontradaException extends DomainException {
    // Constantes definidas en esta clase
    public static final String TABLERO_NO_ENCONTRADO = "Tablero no encontrado: ";
    public static final String COLUMNA_NO_ENCONTRADA = "Columna de tareas no encontrada: ";
    public static final String TAREA_NO_ENCONTRADA = "Tarea no encontrada: ";
    public static final String ETIQ_NO_ENCONTRADA = "Etiqueta no encontrada: ";
    public static final String USUARIO_NO_ENCONTRADO = "Usuario no encontrado: "; 


    public EntidadNoEncontradaException(String message)
    {
        super(message);
    }
}
