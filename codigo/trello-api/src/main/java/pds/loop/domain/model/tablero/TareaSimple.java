package pds.loop.domain.model.tablero;

public class TareaSimple extends Tarea {
    private String descripcion;
    public TareaSimple(TareaId idTarea, String titulo, String descripcion, Boolean completada, String columnaId, String colorFondo) {
        super(idTarea, titulo, completada, columnaId, colorFondo);
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public boolean equals(Object obj) {
        return  super.equals(obj);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

}