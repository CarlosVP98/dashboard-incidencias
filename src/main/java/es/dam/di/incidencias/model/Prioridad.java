package es.dam.di.incidencias.model;   // paquete del modelo (datos)

/** Prioridades posibles de una incidencia. */
public enum Prioridad {   // enum sencillo: solo tres valores posibles

    BAJA("Baja"),     // constante BAJA, con su texto "Baja"
    MEDIA("Media"),   // constante MEDIA, con su texto "Media"
    ALTA("Alta");     // constante ALTA, con su texto "Alta"; el ";" cierra la lista

    private final String texto;   // campo con el texto que se mostrará

    Prioridad(String texto) {     // constructor: recibe el texto de cada constante
        this.texto = texto;       // lo guarda en el campo
    }

    @Override
    public String toString() {    // cómo se muestra la prioridad como texto
        return texto;             // devuelve "Baja", "Media" o "Alta"
        // Por esto el ComboBox y la tabla muestran "Media" en vez de "MEDIA".
    }
}
