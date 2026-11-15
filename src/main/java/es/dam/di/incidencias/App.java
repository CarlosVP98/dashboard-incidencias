package es.dam.di.incidencias;            // paquete (carpeta) donde vive esta clase

import javafx.application.Application;    // clase base: heredar de ella convierte la clase en una app JavaFX
import javafx.fxml.FXMLLoader;            // objeto que lee el FXML y construye los controles
import javafx.scene.Parent;               // tipo del nodo raíz que devuelve el FXML (aquí, un BorderPane)
import javafx.scene.Scene;                // la escena: el "lienzo" que contiene toda la interfaz
import javafx.stage.Stage;                // la ventana del sistema operativo

/**
 * Clase principal (versión FXML).
 *
 * Ya no construye la interfaz: la carga desde dashboard.fxml con FXMLLoader.
 * La estructura está en el FXML, el aspecto en styles.css y el comportamiento
 * en DashboardController.
 */
public class App extends Application {    // "extends Application" = JavaFX sabe que esta es la clase de arranque

    @Override
    public void start(Stage stage) throws Exception {   // JavaFX llama a start() al arrancar; 'stage' es la ventana

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/dashboard.fxml"));
        // getResource("/dashboard.fxml"): busca el archivo en el classpath (carpeta resources).
        // La barra "/" delante significa "desde la raíz de resources", no una ruta del disco.
        // new FXMLLoader(...): prepara el cargador apuntando a ese archivo.

        Parent raiz = loader.load();
        // load() hace 4 cosas de golpe:
        //   1) lee el XML y crea todos los controles,
        //   2) crea el controlador indicado en fx:controller,
        //   3) inyecta los campos @FXML (busca el fx:id de cada uno),
        //   4) llama al método initialize() del controlador.
        // Devuelve el nodo raíz del árbol (el BorderPane del FXML).

        Scene scene = new Scene(raiz, 1100, 750);   // mete ese árbol en una escena de 1100 x 750 píxeles

        stage.setTitle("Gestión de incidencias");   // texto que se ve en la barra de título de la ventana
        stage.setMinWidth(900);                     // ancho mínimo: no se puede encoger más de 900 px
        stage.setMinHeight(600);                    // alto mínimo: no se puede encoger más de 600 px
        stage.setScene(scene);                      // asigna la escena a la ventana
        stage.show();                               // muestra la ventana en pantalla
    }

    public static void main(String[] args) {        // punto de entrada normal de cualquier programa Java
        launch(args);                               // arranca el motor de JavaFX, que a su vez llamará a start()
    }
}
