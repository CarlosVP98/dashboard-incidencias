package es.dam.di.incidencias.model;   // paquete del modelo (datos)

import javafx.beans.Observable;      // interfaz que implementa todo lo "observable" (las propiedades)
import java.time.LocalDate;          // tipo de fecha (año, mes, día)

import javafx.collections.FXCollections;   // fábrica de listas observables
import javafx.collections.ObservableList;  // lista que avisa cuando cambia

/**
 * Datos iniciales en memoria. El enunciado dice que no se usa base de
 * datos: la aplicación arranca siempre con esta lista.
 */
public class DatosEjemplo {   // clase "cajón" con métodos estáticos: no se crean objetos de ella

    /** Categorías disponibles (se usarán también en el formulario de alta). */
    public static final String[] CATEGORIAS = {   // array de textos: una sola fuente de verdad
        "Hardware", "Software", "Red", "Material", "Otros"   // las 5 categorías permitidas
    };

    /**
     * Crea la lista de incidencias de ejemplo.
     *
     * Devuelve una ObservableList: una lista que avisa cuando se añaden o
     * quitan elementos. La TableView la escucha y se redibuja sola.
     */
    public static ObservableList<Incidencia> crearIncidencias() {   // static = se llama sin crear objeto
        ObservableList<Incidencia> lista = FXCollections.observableArrayList(
        // FXCollections.observableArrayList(...) crea una lista observable (avisa de cambios).
        // El lambda de la línea siguiente es el EXTRACTOR: dice qué propiedades vigilar.
        incidencia -> new Observable[] { incidencia.estadoProperty() }
        // Por cada Incidencia, la lista vigilará su estadoProperty().
        // Gracias a esto, cuando se hace inc.setEstado(...) la lista también avisa
        // y la TablaView repinta esa fila sin que tengamos que hacer nada.
        );

        LocalDate hoy = LocalDate.now();   // fecha de hoy, usada como referencia para calcular las demás

        lista.addAll(   // añade de golpe las 12 incidencias iniciales
            new Incidencia(1, "No funciona la impresora de recepción",            // id, título
                "La impresora de recepción muestra un error de atasco aunque no hay papel dentro.",   // descripción
                "Hardware", Prioridad.ALTA, Estado.ABIERTA, hoy.minusDays(1)),    // categoría, prioridad, estado, fecha (ayer)
            new Incidencia(2, "Sin acceso al correo",
                "Desde esta mañana Outlook pide la contraseña continuamente y no deja entrar.",
                "Software", Prioridad.MEDIA, Estado.EN_PROCESO, hoy.minusDays(2)),   // hace 2 días
            new Incidencia(3, "Pedir ratones nuevos",
                "Se necesitan 5 ratones para el departamento de administración.",
                "Material", Prioridad.BAJA, Estado.RESUELTA, hoy.minusDays(10)),     // hace 10 días
            new Incidencia(4, "Wifi lenta en la sala de reuniones",
                "La conexión inalámbrica se corta durante las videollamadas.",
                "Red", Prioridad.MEDIA, Estado.ABIERTA, hoy.minusDays(3)),           // hace 3 días
            new Incidencia(5, "Pantalla parpadea",
                "El monitor del puesto 12 parpadea cada pocos minutos.",
                "Hardware", Prioridad.MEDIA, Estado.EN_PROCESO, hoy.minusDays(4)),   // hace 4 días
            new Incidencia(6, "Instalar programa de facturación",
                "Instalar la nueva versión del programa de facturación en el equipo de contabilidad.",
                "Software", Prioridad.ALTA, Estado.ABIERTA, hoy),                    // hoy mismo
            new Incidencia(7, "Cambiar tóner",
                "La fotocopiadora de la planta 2 avisa de tóner bajo.",
                "Material", Prioridad.BAJA, Estado.RESUELTA, hoy.minusDays(7)),      // hace 7 días
            new Incidencia(8, "Equipo muy lento al arrancar",
                "El portátil de dirección tarda más de 5 minutos en encender.",
                "Hardware", Prioridad.MEDIA, Estado.ABIERTA, hoy.minusDays(5)),      // hace 5 días
            new Incidencia(9, "Crear usuario para nuevo empleado",
                "Dar de alta usuario de dominio y correo para la nueva incorporación del lunes.",
                "Software", Prioridad.ALTA, Estado.EN_PROCESO, hoy.minusDays(1)),    // ayer
            new Incidencia(10, "Cable de red roto",
                "El cable de red del puesto 4 tiene la pestaña rota y se suelta.",
                "Red", Prioridad.BAJA, Estado.RESUELTA, hoy.minusDays(12)),          // hace 12 días
            new Incidencia(11, "Silla rota",
                "La silla del puesto 8 no se mantiene a la altura.",
                "Otros", Prioridad.BAJA, Estado.ABIERTA, hoy.minusDays(6)),          // hace 6 días
            new Incidencia(12, "Copias de seguridad fallan",
                "La copia de seguridad nocturna del servidor termina con error desde hace dos días.",
                "Software", Prioridad.ALTA, Estado.EN_PROCESO, hoy.minusDays(2))     // hace 2 días
        );   // fin de addAll

        return lista;   // devuelve la lista ya rellena
        // Reparto: 4 ALTA, 4 MEDIA, 4 BAJA · 4 ABIERTA, 4 EN_PROCESO, 4 RESUELTA.
    }
}
