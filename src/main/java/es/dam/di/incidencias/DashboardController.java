package es.dam.di.incidencias;   // paquete principal del proyecto

import java.time.LocalDate;                      // fecha (año, mes, día)
import java.time.format.DateTimeFormatter;       // para dar formato a las fechas (dd/MM/yyyy)

import es.dam.di.incidencias.model.DatosEjemplo; // clase que crea los datos de prueba
import es.dam.di.incidencias.model.Estado;       // enum de estados
import es.dam.di.incidencias.model.Incidencia;   // clase que representa una incidencia
import es.dam.di.incidencias.model.Prioridad;    // enum de prioridades

import javafx.beans.property.ReadOnlyObjectWrapper;      // envuelve un valor normal para que la tabla lo pueda mostrar
import javafx.collections.ListChangeListener;            // listener especial para listas observables
import javafx.collections.ObservableList;                // lista que avisa de cambios
import javafx.collections.transformation.FilteredList;   // vista filtrada de otra lista
import javafx.collections.transformation.SortedList;     // vista ordenada de otra lista
import javafx.event.ActionEvent;                         // evento "se ha pulsado un botón"
import javafx.fxml.FXML;                                 // anotación para enlazar FXML y controlador
import javafx.geometry.Insets;                           // márgenes internos (padding)
import javafx.geometry.VPos;                             // alineación vertical (arriba/centro/abajo)
import javafx.scene.control.Button;                      // botón
import javafx.scene.control.ButtonBar;                   // barra de botones de un diálogo
import javafx.scene.control.ButtonType;                  // tipo de botón de un diálogo (Aceptar, Cancelar...)
import javafx.scene.control.ComboBox;                    // desplegable
import javafx.scene.control.Dialog;                      // ventana de diálogo
import javafx.scene.control.Label;                       // etiqueta de texto
import javafx.scene.control.TableColumn;                 // columna de tabla
import javafx.scene.control.TableView;                   // tabla
import javafx.scene.control.TextArea;                    // caja de texto multilínea
import javafx.scene.control.TextField;                   // caja de texto de una línea
import javafx.scene.layout.ColumnConstraints;            // restricciones de ancho de una columna de rejilla
import javafx.scene.layout.GridPane;                     // rejilla (filas y columnas)
import javafx.scene.layout.Priority;                     // prioridad de crecimiento (ALWAYS, NEVER...)

/**
 * Controlador de dashboard.fxml.
 *
 * El FXML describe cómo es la ventana y este controlador programa lo que
 * pasa cuando el usuario interactúa con ella. Los atributos con @FXML se
 * rellenan solos al cargar el FXML: cada uno corresponde a un control con
 * el mismo fx:id.
 */
public class DashboardController {   // el nombre coincide con fx:controller del FXML

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    // Constante de clase: un formateador que convierte una fecha en texto "dd/MM/yyyy".
    // static = hay uno solo para toda la clase; final = no se puede reasignar.

    private ObservableList<Incidencia> incidencias;   // la lista COMPLETA de incidencias (los 12 datos)
    private FilteredList<Incidencia> filtradas;       // la MISMA lista, pero filtrada según los filtros activos
    // Se declaran sin valor: se rellenan en initialize().

    // Controles del FXML (mismo nombre que su fx:id)
    @FXML private Label lblTotal;          // etiqueta del KPI TOTAL
    @FXML private Label lblAbiertas;       // etiqueta del KPI ABIERTAS
    @FXML private Label lblEnProceso;      // etiqueta del KPI EN PROCESO
    @FXML private Label lblResueltas;      // etiqueta del KPI RESUELTAS

    @FXML private TextField txtBuscar;             // caja de búsqueda de la barra de filtros
    @FXML private ComboBox<String> cmbFiltroEstado; // desplegable para filtrar por estado
    @FXML private Button btnLimpiar;               // botón "Limpiar filtros"
    @FXML private Button btnNueva;                 // botón "+ Nueva incidencia"

    @FXML private TableView<Incidencia> tabla;                  // la tabla; cada fila es una Incidencia
    @FXML private TableColumn<Incidencia, Integer> colId;       // columna ID (muestra un Integer)
    @FXML private TableColumn<Incidencia, String> colTitulo;    // columna Título (muestra un String)
    @FXML private TableColumn<Incidencia, String> colCategoria; // columna Categoría (String)
    @FXML private TableColumn<Incidencia, Prioridad> colPrioridad; // columna Prioridad (enum)
    @FXML private TableColumn<Incidencia, Estado> colEstado;    // columna Estado (enum)

    @FXML private Label lblDetalleTitulo;       // detalle: título seleccionado
    @FXML private Label lblDetalleCategoria;    // detalle: categoría · prioridad
    @FXML private Label lblDetalleFecha;        // detalle: fecha de alta formateada
    @FXML private Label lblDetalleDescripcion;  // detalle: descripción
    @FXML private ComboBox<Estado> cmbNuevoEstado; // desplegable para elegir el nuevo estado
    @FXML private Button btnAplicarEstado;         // botón "Aplicar cambio"

    @FXML private Label lblMensaje;    // mensaje informativo de la barra de estado (izquierda)
    @FXML private Label lblContador;   // "Mostrando X de Y incidencias" (derecha)

    /**
     * JavaFX llama a initialize() automáticamente después de cargar el FXML,
     * cuando todos los controles @FXML ya existen. Aquí va lo que el FXML
     * no puede hacer: cargar los datos, decir qué muestra cada columna y
     * poner los listeners.
     */
    @FXML
    private void initialize() {   // se ejecuta UNA vez, después de la inyección y antes de mostrar la ventana
        incidencias = DatosEjemplo.crearIncidencias();   // 1) carga las 12 incidencias de prueba

        // Opciones de los desplegables
        cmbFiltroEstado.getItems().add("Todos");         // añade la opción "Todos" al combo de estado
        for (Estado e : Estado.values()) {               // recorre los 3 estados del enum
            cmbFiltroEstado.getItems().add(e.toString()); // añade su texto: "● Abierta", "◐ En proceso"...
        }
        cmbFiltroEstado.getSelectionModel().selectFirst(); // deja seleccionada la primera opción ("Todos")
        cmbNuevoEstado.getItems().addAll(Estado.values()); // el combo del detalle se llena con los 3 estados

        configurarTabla();     // 2) prepara la lista filtrada/ordenada y las columnas
        configurarEventos();   // 3) engancha los listeners

        actualizarIndicadores();  // 4) pinta los KPIs con los datos iniciales
        actualizarContador();     //    pinta el contador inicial
    }

    private void configurarTabla() {   // deja la tabla lista para mostrar datos
        // Lista filtrada y ordenable, igual que en la versión programática
        filtradas = new FilteredList<>(incidencias, inc -> true);
        // Crea la vista filtrada envolviendo la lista completa.
        // inc -> true = al principio el predicado deja pasar TODAS las incidencias.

        SortedList<Incidencia> ordenadas = new SortedList<>(filtradas);
        // Crea una vista ordenada que envuelve a la filtrada (no copia nada).

        ordenadas.comparatorProperty().bind(tabla.comparatorProperty());
        // bind = enlace: cuando la tabla cambie su comparador (al pulsar una cabecera),
        // la lista ordenada usará ese mismo comparador automáticamente.

        tabla.setItems(ordenadas);   // la tabla muestra la lista ordenada (que a su vez filtra)

        // Qué dato muestra cada columna
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));
        // c.getValue() = la Incidencia de esa fila.
        // Se envuelve el valor normal (int) en ReadOnlyObjectWrapper para que la celda lo pueda pintar.

        colTitulo.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getTitulo()));
        // lo mismo con el título (String)

        colCategoria.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCategoria()));
        // lo mismo con la categoría

        colPrioridad.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPrioridad()));
        // lo mismo con la prioridad (se pinta su toString(): "Media")

        colEstado.setCellValueFactory(c -> c.getValue().estadoProperty());
        // aquí NO se envuelve nada: se devuelve la propiedad directamente.
        // Al ser observable, la celda se repinta sola cuando cambia el estado.

        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        // las columnas se reparten el ancho disponible y la última se estira
    }

    /**
     * Los botones ya tienen su acción en el FXML (onAction="#..."). Aquí solo
     * quedan los listeners, que no se pueden escribir en FXML.
     */
    private void configurarEventos() {   // engancha las reacciones a los cambios

        tabla.getSelectionModel().selectedItemProperty().addListener(
        // selectedItemProperty() = "la fila seleccionada"; addListener avisa cada vez que cambia.
            (observable, anterior, seleccionada) -> mostrarDetalle(seleccionada)
            // (propiedad, valor anterior, valor nuevo) -> cuando cambia la selección, se llama a mostrarDetalle.
        );

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        // cada vez que cambia el texto del buscador, se vuelven a aplicar los filtros

        cmbFiltroEstado.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        // cada vez que se elige otro estado en el combo, se vuelven a aplicar los filtros

        incidencias.addListener((ListChangeListener<Incidencia>) cambio -> actualizarIndicadores());
        // si cambia la lista COMPLETA (alta de incidencia), se recalculan los KPIs

        filtradas.addListener((ListChangeListener<Incidencia>) cambio -> actualizarContador());
        // si cambia la lista FILTRADA (por un filtro), se actualiza el contador

        incidencias.addListener((ListChangeListener<Incidencia>) cambio -> actualizarContador());
        // este segundo listener sobre la misma lista sirve para que el contador
        // también se actualice al añadir una incidencia.
        // (Es redundante: podría ir dentro del primer listener. Funciona igual.)
    }

    // ---------------------------------------------------------------------
    // Acciones de los botones (se enlazan desde el FXML con onAction)
    // ---------------------------------------------------------------------

    @FXML
    private void limpiarFiltros() {   // lo llama el botón "Limpiar filtros" (onAction="#limpiarFiltros")
        txtBuscar.clear();                                       // vacía la caja de búsqueda
        cmbFiltroEstado.getSelectionModel().selectFirst();       // vuelve a "Todos"
        // No hace falta llamar a aplicarFiltros(): cada cambio dispara su listener.
    }

    @FXML
    private void aplicarCambioEstado() {   // lo llama el botón "Aplicar cambio"
        Incidencia inc = tabla.getSelectionModel().getSelectedItem();   // incidencia seleccionada (o null)
        Estado nuevoEstado = cmbNuevoEstado.getValue();                 // estado elegido en el combo (o null)

        if (inc == null || nuevoEstado == null) {   // si falta algo...
            return;                                 // ...no hace nada y sale del método
        }

        if (inc.getEstado() == nuevoEstado) {   // si ya estaba en ese estado...
            lblMensaje.setText("La incidencia #" + inc.getId() + " ya estaba en \"" + nuevoEstado.getTexto() + "\"");
            // ...avisa en la barra de estado
            return;   // y sale sin cambiar nada
        }

        inc.setEstado(nuevoEstado);   // cambia el estado: la propiedad avisa y la tabla se repinta sola
        lblMensaje.setText("✔ Incidencia #" + inc.getId() + " cambiada a \"" + nuevoEstado.getTexto() + "\"");
        // muestra la confirmación en la barra de estado
        // Los KPIs se recalculan solos por el listener de 'incidencias'.
    }

    /** Abre el diálogo para crear una incidencia (se mantiene en Java). */
    @FXML
    private void abrirFormularioNueva() {   // lo llama el botón "+ Nueva incidencia"
        Dialog<Incidencia> dialogo = new Dialog<>();
        // Crea un diálogo que, al cerrarse, devolverá una Incidencia.

        dialogo.setTitle("Nueva incidencia");                          // título de la ventana del diálogo
        dialogo.setHeaderText("Rellena los datos de la nueva incidencia"); // texto de la cabecera
        dialogo.initOwner(btnNueva.getScene().getWindow());
        // Hace el diálogo modal respecto a la ventana principal:
        // btnNueva.getScene() = escena, .getWindow() = ventana que la contiene.

        ButtonType tipoCrear = new ButtonType("Crear incidencia", ButtonBar.ButtonData.OK_DONE);
        // Define un botón "Crear incidencia" con comportamiento de Aceptar.

        ButtonType tipoCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        // Define un botón "Cancelar" con comportamiento de cerrar.

        dialogo.getDialogPane().getButtonTypes().addAll(tipoCrear, tipoCancelar);
        // Añade los dos botones a la barra inferior del diálogo.

        TextField txtTitulo = new TextField();                        // caja de texto para el título
        txtTitulo.setPromptText("Ej.: No funciona la impresora");     // texto de ayuda gris dentro

        ComboBox<String> cmbCategoria = new ComboBox<>();             // desplegable de categorías
        cmbCategoria.getItems().addAll(DatosEjemplo.CATEGORIAS);      // se rellena con las 5 categorías
        cmbCategoria.setPromptText("Elige una categoría");            // texto de ayuda
        cmbCategoria.setMaxWidth(Double.MAX_VALUE);                   // ocupa todo el ancho de su celda

        ComboBox<Prioridad> cmbPrioridad = new ComboBox<>();          // desplegable de prioridades
        cmbPrioridad.getItems().addAll(Prioridad.values());           // BAJA, MEDIA, ALTA
        cmbPrioridad.setValue(Prioridad.MEDIA);                       // valor inicial: MEDIA
        cmbPrioridad.setMaxWidth(Double.MAX_VALUE);                   // ocupa todo el ancho

        TextArea txtDescripcion = new TextArea();                     // caja de texto multilínea
        txtDescripcion.setPromptText("Describe el problema con el mayor detalle posible");
        txtDescripcion.setWrapText(true);                             // el texto salta de línea solo
        txtDescripcion.setPrefRowCount(4);                            // altura de 4 líneas

        Label lblError = new Label();                        // etiqueta para mostrar el error
        lblError.getStyleClass().add("form-error");          // le pone la clase CSS .form-error (rojo)
        lblError.setWrapText(true);                          // puede ocupar varias líneas
        lblError.setVisible(false);                          // empieza oculta
        lblError.setManaged(false);                          // y no ocupa sitio mientras está oculta

        Label lblObligatorio = new Label("* Campo obligatorio");   // aviso de campos obligatorios
        lblObligatorio.getStyleClass().add("form-ayuda");          // clase CSS de texto pequeño

        GridPane rejilla = new GridPane();                   // rejilla para colocar etiquetas y campos
        rejilla.getStyleClass().add("form-rejilla");         // clase CSS con separaciones y ancho mínimo
        rejilla.setPadding(new Insets(10, 0, 0, 0));         // margen interior: arriba 10 px
        rejilla.addRow(0, new Label("Título *"), txtTitulo);         // fila 0: etiqueta + campo
        rejilla.addRow(1, new Label("Categoría *"), cmbCategoria);   // fila 1
        rejilla.addRow(2, new Label("Prioridad"), cmbPrioridad);     // fila 2
        Label lblDescripcion = new Label("Descripción *");           // etiqueta de la descripción
        GridPane.setValignment(lblDescripcion, VPos.TOP);            // la alinea arriba (el campo es alto)
        rejilla.addRow(3, lblDescripcion, txtDescripcion);           // fila 3
        rejilla.add(lblObligatorio, 1, 4);                           // columna 1, fila 4
        rejilla.add(lblError, 0, 5, 2, 1);                           // columna 0, fila 5, ocupa 2 columnas y 1 fila

        ColumnConstraints colEtiquetas = new ColumnConstraints();    // restricciones de la columna 0 (etiquetas)
        ColumnConstraints colCampos = new ColumnConstraints();       // restricciones de la columna 1 (campos)
        colCampos.setHgrow(Priority.ALWAYS);                         // la columna de campos se estira
        rejilla.getColumnConstraints().addAll(colEtiquetas, colCampos); // añade las dos a la rejilla

        dialogo.getDialogPane().setContent(rejilla);   // la rejilla pasa a ser el contenido del diálogo

        dialogo.getDialogPane().getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        // El diálogo es otra ventana/escena: hay que añadirle la hoja de estilos a mano
        // (toExternalForm() convierte la URL del recurso en el texto que espera getStylesheets).

        dialogo.getDialogPane().getStyleClass().add("dialogo-formulario");
        // le pone la clase CSS .dialogo-formulario para el fondo y los márgenes

        Button botonCrear = (Button) dialogo.getDialogPane().lookupButton(tipoCrear);
        // Recupera el botón real que JavaFX creó a partir de tipoCrear.

        botonCrear.addEventFilter(ActionEvent.ACTION, evento -> {
        // addEventFilter = se ejecuta ANTES de la acción normal del botón (que sería cerrar el diálogo).
            String error = validarFormulario(txtTitulo, cmbCategoria, txtDescripcion);
            // Valida los tres campos: devuelve un mensaje de error o null.

            if (error != null) {                       // si hay error...
                lblError.setText("⚠ " + error);        // ...pone el mensaje con el símbolo
                lblError.setVisible(true);             // lo hace visible
                lblError.setManaged(true);             // y hace que ocupe sitio
                evento.consume();                      // cancela el evento: el diálogo NO se cierra
            }
        });

        dialogo.setResultConverter(boton -> {
        // Función que se ejecuta al cerrar el diálogo: recibe el botón pulsado y devuelve el resultado.
            if (boton != tipoCrear) {   // si no se pulsó "Crear" (es decir, Cancelar o la X)...
                return null;            // ...no devuelve ninguna incidencia
            }
            return new Incidencia(      // si se pulsó "Crear", construye la incidencia con los datos
                siguienteId(),          // id calculado automáticamente
                txtTitulo.getText().trim(),       // título sin espacios sobrantes
                txtDescripcion.getText().trim(),  // descripción sin espacios sobrantes
                cmbCategoria.getValue(),          // categoría elegida
                cmbPrioridad.getValue(),          // prioridad elegida
                Estado.ABIERTA,                   // toda incidencia nueva nace ABIERTA
                LocalDate.now());                 // con la fecha de hoy
        });

        dialogo.showAndWait().ifPresent(this::anadirIncidencia);
        // showAndWait() = muestra el diálogo y espera a que se cierre.
        // Devuelve un Optional: si hay incidencia (no se canceló), llama a anadirIncidencia.
        // this::anadirIncidencia es una referencia al método: equivale a inc -> anadirIncidencia(inc).
    }

    // ---------------------------------------------------------------------
    // Métodos auxiliares
    // ---------------------------------------------------------------------

    private String validarFormulario(TextField txtTitulo, ComboBox<String> cmbCategoria, TextArea txtDescripcion) {
    // Recibe los tres campos y devuelve un mensaje de error, o null si todo está bien.
        if (txtTitulo.getText().isBlank()) {   // si el título está vacío o solo tiene espacios...
            txtTitulo.requestFocus();          // ...pone el cursor en ese campo
            return "El título es obligatorio."; // ...y devuelve el error (sale del método)
        }
        if (cmbCategoria.getValue() == null) {         // si no se eligió categoría...
            cmbCategoria.requestFocus();               // ...pone el foco en el combo
            return "Elige una categoría.";             // ...y devuelve el error
        }
        if (txtDescripcion.getText().isBlank()) {      // si la descripción está vacía...
            txtDescripcion.requestFocus();             // ...pone el foco ahí
            return "La descripción es obligatoria.";   // ...y devuelve el error
        }
        return null;   // si llegó hasta aquí, todo es correcto: no hay error
    }

    private int siguienteId() {   // calcula el id de la próxima incidencia
        return incidencias.stream().mapToInt(Incidencia::getId).max().orElse(0) + 1;
        // incidencias.stream()      = recorre la lista
        // .mapToInt(Incidencia::getId) = la convierte en una secuencia de ids
        // .max()                    = el id mayor
        // .orElse(0)                = si la lista está vacía, usa 0
        // + 1                       = el siguiente id
    }

    private void anadirIncidencia(Incidencia nueva) {   // añade la incidencia creada en el diálogo
        incidencias.add(nueva);   // la añade a la lista completa: la tabla, los KPIs y el contador se actualizan

        if (!filtradas.contains(nueva)) {   // si los filtros activos la dejan fuera (no se vería)...
            limpiarFiltros();               // ...limpia los filtros para que aparezca
        }

        tabla.getSelectionModel().select(nueva);   // la selecciona en la tabla
        tabla.scrollTo(nueva);                     // hace scroll hasta su fila

        lblMensaje.setText("✔ Incidencia #" + nueva.getId() + " creada: \"" + nueva.getTitulo() + "\"");
        // confirma en la barra de estado
    }

    private void mostrarDetalle(Incidencia inc) {   // rellena el panel de la derecha
        if (inc == null) {   // si no hay nada seleccionado...
            lblDetalleTitulo.setText("Selecciona una incidencia de la tabla");  // texto de ayuda
            lblDetalleCategoria.setText("—");    // guion como valor vacío
            lblDetalleFecha.setText("—");        // guion
            lblDetalleDescripcion.setText("—");  // guion
            cmbNuevoEstado.setValue(null);       // combo sin valor
            btnAplicarEstado.setDisable(true);   // botón deshabilitado
            return;                              // y sale
        }

        lblDetalleTitulo.setText(inc.getTitulo());   // título de la incidencia
        lblDetalleCategoria.setText(inc.getCategoria() + " · " + inc.getPrioridad());
        // categoría + separador + prioridad (usa el toString() del enum: "Media")
        lblDetalleFecha.setText(inc.getFechaAlta().format(FORMATO_FECHA));
        // la fecha se convierte a texto con el formato dd/MM/yyyy
        lblDetalleDescripcion.setText(inc.getDescripcion());   // descripción
        cmbNuevoEstado.setValue(inc.getEstado());              // el combo muestra su estado actual
        btnAplicarEstado.setDisable(false);                     // el botón se habilita
    }

    private void aplicarFiltros() {   // decide qué incidencias se ven
        String texto = txtBuscar.getText().trim().toLowerCase();
        // texto buscado: sin espacios en los extremos y en minúsculas (para comparar sin distinguir mayúsculas)

        String filtroEstado = cmbFiltroEstado.getValue();   // estado elegido ("Todos" o "● Abierta"...)

        filtradas.setPredicate(inc -> {   // el predicado se evalúa UNA vez por cada incidencia
            boolean cumpleEstado = filtroEstado == null          // sin filtro...
                || filtroEstado.equals("Todos")                  // ...o "Todos"...
                || inc.getEstado().toString().equals(filtroEstado);  // ...o coincide el estado
            // Los || cortan en cuanto uno es verdadero.

            boolean cumpleTexto = texto.isEmpty()                         // sin texto que buscar...
                || inc.getTitulo().toLowerCase().contains(texto)          // ...o el título lo contiene
                || inc.getDescripcion().toLowerCase().contains(texto)     // ...o la descripción
                || inc.getCategoria().toLowerCase().contains(texto);      // ...o la categoría

            return cumpleEstado && cumpleTexto;   // se ve solo si cumple las dos cosas
        });
        // setPredicate reemplaza el predicado y la FilteredList avisa;
        // la tabla y el contador se actualizan solos.
    }

    private void actualizarIndicadores() {   // recalcula los números de las tarjetas KPI
        lblTotal.setText(String.valueOf(incidencias.size()));
        // String.valueOf convierte el número en texto (setText necesita un String)

        lblAbiertas.setText(String.valueOf(contar(Estado.ABIERTA)));      // cuántas ABIERTA
        lblEnProceso.setText(String.valueOf(contar(Estado.EN_PROCESO)));  // cuántas EN_PROCESO
        lblResueltas.setText(String.valueOf(contar(Estado.RESUELTA)));    // cuántas RESUELTA
        // Se cuenta siempre sobre 'incidencias' (las 12), no sobre 'filtradas':
        // por eso los KPIs no cambian al filtrar.
    }

    private void actualizarContador() {   // actualiza el texto de la barra de estado
        lblContador.setText("Mostrando " + filtradas.size() + " de " + incidencias.size() + " incidencias");
        // filtradas.size() = filas visibles; incidencias.size() = total real
    }

    private long contar(Estado estado) {   // cuenta cuántas incidencias tienen un estado concreto
        return incidencias.stream().filter(i -> i.getEstado() == estado).count();
        // stream() = recorre la lista; filter(...) se queda con las que cumplen;
        // count() las cuenta. Se compara con == porque los enums son valores únicos.
    }
}
