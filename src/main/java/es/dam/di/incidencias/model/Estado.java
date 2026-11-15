package es.dam.di.incidencias.model;   // paquete del modelo: aquí viven los datos, no la interfaz

/**
 * Estados posibles de una incidencia.
 *
 * Un enum es una lista cerrada de valores: no se pueden inventar otros
 * estados en tiempo de ejecución. Aquí cada estado lleva un texto para
 * mostrar y un símbolo, para no depender solo del color al transmitir la
 * información (requisito de accesibilidad).
 */
public enum Estado {   // "enum" = enumeración: ABIERTA, EN_PROCESO o RESUELTA, y nada más

    ABIERTA("Abierta", "●"),        // constante ABIERTA: texto "Abierta", símbolo "●"
    EN_PROCESO("En proceso", "◐"),  // constante EN_PROCESO: texto "En proceso", símbolo "◐"
    RESUELTA("Resuelta", "✔");      // constante RESUELTA: texto "Resuelta", símbolo "✔"
    // el ";" cierra la lista de constantes y da paso a los campos y métodos

    private final String texto;      // campo donde se guarda el texto de cada constante
    private final String simbolo;    // campo donde se guarda el símbolo de cada constante

    Estado(String texto, String simbolo) {   // constructor: recibe los dos datos de cada constante
        this.texto = texto;                  // guarda el texto recibido en el campo
        this.simbolo = simbolo;              // guarda el símbolo recibido en el campo
    }

    public String getTexto() {        // getter: devuelve solo el texto ("Abierta", "En proceso"...)
        return texto;                 // devuelve el campo
    }

    public String getSimbolo() {      // getter: devuelve solo el símbolo ("●", "◐", "✔")
        return simbolo;               // devuelve el campo
    }

    /** Lo que se ve en pantalla, por ejemplo: "● Abierta". */
    @Override
    public String toString() {        // toString(): cómo se muestra este enum cuando se convierte a texto
        return simbolo + " " + texto; // concatena símbolo + espacio + texto: "● Abierta"
        // JavaFX usa este método para rellenar los ComboBox y para pintar la celda de la tabla.
    }
}
