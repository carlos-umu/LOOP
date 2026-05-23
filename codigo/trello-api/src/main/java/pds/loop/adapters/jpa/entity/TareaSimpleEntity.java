package pds.loop.adapters.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * ENTIDAD JPA (Persistencia) - Capa de Infraestructura / Adaptadores
 * 
 * Esta clase representa la tabla "TAREAS_SIMPLES" en la base de datos y se
 * utiliza por los repositorios JPA y mappers para persistir.
 */
@Entity
@DiscriminatorValue("SIMPLE")
public class TareaSimpleEntity extends TareaEntity {

    @Column(name = "DESCRIPCION_TAREA", nullable = true)
    private String descripcion;

    /*
     * CONSTRUCTORES
     */
    public TareaSimpleEntity(String idTarea, String titulo, boolean completada, int posicion, ColumnaTareasEntity columna, String descripcion) {
        super(idTarea, titulo, completada, posicion, columna);
        this.descripcion = descripcion;
    }

    public TareaSimpleEntity() {
    }

    /*
     * GETTERS && SETTERS
     */

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }



    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }
}
