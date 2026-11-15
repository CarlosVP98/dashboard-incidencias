package es.dam.di.incidencias.model;   // paquete del modelo (datos)

import java.time.LocalDate;                        // tipo de fecha sin hora (año, mes, día)

import javafx.beans.property.ObjectProperty;       // tipo "propiedad observable" genérica
import javafx.beans.property.SimpleObjectProperty; // implementación concreta de esa propiedad

/**
 * Una incidencia de la empresa.
 *
 * Casi todos los datos son atributos normales de Java porque no cambian
 * después de crear la incidencia. El estado es distinto: es una
 * "propiedad JavaFX" (ObjectProperty). Una propiedad avisa automáticamente
 * cuando su valor cambia, y así la tabla y los indicadores se podrán
 * actualizar solos cuando cambiemos el estado.
 */
public class Incidencia {   // clase normal: representa UNA incidencia

    private final int id;                        // identificador único; "final" = no cambia nunca
    private final String titulo;                 // título corto de la incidencia
    private final String descripcion;            // descripción larga del problema
    private final String categoria;              // categoría (Hardware, Software, Red...)
    private final Prioridad prioridad;           // prioridad: BAJA, MEDIA o ALTA
    private final LocalDate fechaAlta;           // fecha en la que se dio de alta
    private final ObjectProperty<Estado> estado; // el estado SÍ cambia: por eso es una propiedad observable

    public Incidencia(int id, String titulo, String descripcion, String categoria,
                      Prioridad prioridad, Estado estado, LocalDate fechaAlta) {
        // Constructor: recibe TODOS los datos en este orden:
        // id, título, descripción, categoría, prioridad, estado y fecha.

        this.id = id;                             // guarda el id recibido en el campo
        this.titulo = titulo;                     // guarda el título
        this.descripcion = descripcion;           // guarda la descripción
        this.categoria = categoria;               // guarda la categoría
        this.prioridad = prioridad;               // guarda la prioridad
        this.fechaAlta = fechaAlta;               // guarda la fecha
        this.estado = new SimpleObjectProperty<>(estado);
        // Envuelve el estado recibido en una propiedad observable.
        // SimpleObjectProperty es la versión "normal" (se puede leer y escribir) de ObjectProperty.
    }

    public int getId() {                          // getter del id
        return id;                                // devuelve el valor guardado
    }

    public String getTitulo() {                   // getter del título
        return titulo;                            // devuelve el valor guardado
    }

    public String getDescripcion() {              // getter de la descripción
        return descripcion;                       // devuelve el valor guardado
    }

    public String getCategoria() {                // getter de la categoría
        return categoria;                         // devuelve el valor guardado
    }

    public Prioridad getPrioridad() {             // getter de la prioridad
        return prioridad;                         // devuelve el valor guardado
    }

    public LocalDate getFechaAlta() {             // getter de la fecha de alta
        return fechaAlta;                         // devuelve el valor guardado
    }

    // --- Estado: getter, setter y la propiedad en sí ---

    public Estado getEstado() {                   // getter del estado: lo que usa el resto del código
        return estado.get();                      // .get() saca el valor que hay dentro de la propiedad
    }

    public void setEstado(Estado nuevoEstado) {   // setter: cambia el estado
        estado.set(nuevoEstado);                  // .set(...) cambia el valor Y AVISA a quien escuche
        // Ese aviso es lo que hace que la tabla y los KPIs se actualicen solos.
    }

    public ObjectProperty<Estado> estadoProperty() {   // devuelve la propiedad completa, no el valor
        return estado;                                  // la usa la tabla para "vigilar" la celda de estado
    }
}
