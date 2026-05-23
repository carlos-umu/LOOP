package pds.loop.view;

import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pds.loop.UILoop;
import pds.loop.view.auth.VentanaLoginCodeController;
import pds.loop.view.client.dto.UsuarioDtoResponse;
import pds.loop.view.tablero.VentanaPrincipalController;

public class SceneManager {
    
    private static final Logger log = LoggerFactory.getLogger(SceneManager.class);

    private Stage stage;
    private Scene scene;
    
    // Aquí guardamos quién está usando la app
    private UsuarioDtoResponse usuarioActual;
    
    // Temas de la aplicación
    public static final String TEMA_FROST = "/pds/loop/styles/theme-frost-light.css";
    public static final String TEMA_GLASS = "/pds/loop/styles/theme-glass-dark.css";
    public static final String TEMA_OBSIDIAN = "/pds/loop/styles/theme-obsidian-gold.css";

    // Tema activo
    private String temaActual = TEMA_GLASS;

    // PATRON SINGLETON
    private static SceneManager instance = null;

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    private SceneManager() {}


    public void inicializar(Stage stage) {
        this.stage = stage;
    }

    public void cambiarTema(String nuevoTemaPath) {
        this.temaActual = nuevoTemaPath; 
        if (scene != null) {
            try {
                String css = UILoop.class.getResource(temaActual).toExternalForm();
                scene.getStylesheets().clear(); 
                scene.getStylesheets().add(css);
            } catch (Exception e) {
                SceneManager.log.info("❌ No se ha encontrado el CSS: {}", temaActual);
            }
        }
    }
    // --- GESTIÓN DE SESIÓN ---
    
    public UsuarioDtoResponse getUsuarioActual() {
        return usuarioActual;
    }

    public void setUsuarioActual(UsuarioDtoResponse usuarioActual) {
        this.usuarioActual = usuarioActual;
    }

    // --- MÉTODOS DE NAVEGACIÓN LIMPIOS ---

    public void showVentanaLogin() {
        cargarEscena("/pds/loop/view/auth/VentanaLoginEmail.fxml");
    }

    public void showVentanaVerificacion(String email) {
        VentanaLoginCodeController controller = cargarEscena("/pds/loop/view/auth/VentanaLoginCode.fxml");
        if (controller != null) {
            controller.setEmailInfo(email);
        }
    }
    
    public void showVentanaSelectableTablero() {
        cargarEscena("/pds/loop/view/tablero/VentanaSelectableTablero.fxml");
    }

    // El nuevo metodo de tus compañeros, adaptado a nuestro motor DRY (sin repetir código)
    public void showVentanaPrincipal(String tableroId, String emailUsuario) {
        VentanaPrincipalController controller = cargarEscena("/pds/loop/view/tablero/VentanaPrincipal.fxml");
        if (controller != null) {
            controller.setTableroActual(tableroId);
            controller.setUsuario(emailUsuario);
        }
    }
    
    

    // --- EL MOTOR CENTRAL (NO REPETIR CÓDIGO) ---
    
    /**
     * Carga un FXML, aplica el CSS, cambia la escena y devuelve el controlador.
     */
    private <T> T cargarEscena(String fxmlPath) {
        try {
            // Actualizado para usar UILoop en lugar de App
            FXMLLoader loader = new FXMLLoader(UILoop.class.getResource(fxmlPath));
            Parent root = loader.load();
            
            javafx.geometry.Rectangle2D screenBounds =
            javafx.stage.Screen.getPrimary().getVisualBounds();
            if (scene == null) {
                scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            // Aplicamos el tema dinámico
            String css = UILoop.class.getResource(temaActual).toExternalForm();
            if (!scene.getStylesheets().contains(css)) {
                scene.getStylesheets().clear(); // Evitamos que se acumulen varios CSS
                scene.getStylesheets().add(css);
            }
            
            stage.show();
            // Para que la app ocupe toda la pantalla desde el inicio (sin barra de tareas ni bordes)
            //stage.setFullScreen(true);
            // Para que la ventana se ajuste al tamaño del monitor pero siga mostrando barra de tareas y bordes (más cómodo para desarrollo)
            stage.setMaximized(true);
            
            return loader.getController();
            
        } catch (Exception e) {
            log.error("❌ Error crítico cargando FXML: {}", fxmlPath, e);
            return null;
        }
    }
    
    /**
     * Abre un popup modal, aplica el tema y permite inyectar datos al controlador ANTES de mostrarse.
     */
    public <T> void abrirPopup(String fxmlPath, String titulo, Consumer<T> configurador) {
        try {
            FXMLLoader loader = new FXMLLoader(UILoop.class.getResource(fxmlPath));
            Parent root = loader.load();

            Stage popupStage = new Stage();
            popupStage.setTitle(titulo);
            popupStage.initModality(Modality.APPLICATION_MODAL); // Bloquea la ventana de fondo
            if (this.stage != null) popupStage.initOwner(this.stage);

            Scene popupScene = new Scene(root);
            String css = UILoop.class.getResource(temaActual).toExternalForm();
            if (css != null) popupScene.getStylesheets().add(css);

            popupStage.setScene(popupScene);

            // Obtenemos el controlador y ejecutamos el bloque de configuración
            T controller = loader.getController();
            if (controller != null && configurador != null) {
                configurador.accept(controller);
            }

            // Mostramos la ventana
            popupStage.show();
          

        } catch (Exception e) {
            log.info("❌ Error abriendo popup: {}", fxmlPath);
            log.info(e.getMessage());
        }
    }
}
