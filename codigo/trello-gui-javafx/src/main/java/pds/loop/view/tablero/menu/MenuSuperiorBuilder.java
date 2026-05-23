package pds.loop.view.tablero.menu;

import java.util.Optional;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Side;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import pds.loop.view.SceneManager;
import pds.loop.view.client.TableroApiClient;
import pds.loop.view.client.dto.UsuarioDtoResponse;

public class MenuSuperiorBuilder {
	private static final Logger log = LoggerFactory.getLogger(MenuSuperiorBuilder.class);
	public static final String ESTADISTICAS_MSG = """
			• Tableros Activos: %d
			• Tareas Completadas: %d
			• Tareas Pendientes: %d
			• Nivel de Productividad: %s
			""";

	/*
	 * PROPIEDADES
	 */

	private final Button btnAjustes;
	private final StackPane avatarContainer;
	private final Pane rootPane;

	private ContextMenu menuAjustes;
	private ContextMenu menuPerfil;
	private final Consumer<String> logger;

	public MenuSuperiorBuilder(Button btnAjustes, StackPane avatarContainer, Pane rootPane, Consumer<String> logger) {
		this.btnAjustes = btnAjustes;
		this.avatarContainer = avatarContainer;
		this.rootPane = rootPane;
		this.logger = logger;
	}
	/*
	 * METODOS
	 */

	public void inicializar() {
		crearMenuAjustes();
		crearMenuPerfil();

		btnAjustes.setOnAction(e -> menuAjustes.show(btnAjustes, Side.BOTTOM, 0, 5));
		avatarContainer.setOnMouseClicked(e -> menuPerfil.show(avatarContainer, Side.BOTTOM, 0, 5));
	}

	private void crearMenuAjustes() {
		menuAjustes = new ContextMenu();
		menuAjustes.getStyleClass().add("glass-context-menu");

		Menu menuTemas = new Menu("Cambiar Tema");
		ToggleGroup grupoTemas = new ToggleGroup();

		RadioMenuItem temaGlass = new RadioMenuItem("Glass Dark");
		temaGlass.setToggleGroup(grupoTemas);
		temaGlass.setSelected(true);
		temaGlass.setOnAction(e -> {
		    SceneManager.getInstance().cambiarTema(SceneManager.TEMA_GLASS);
		    if (logger != null) logger.accept("[INFO] Tema cambiado a Glass Dark");
		});

		RadioMenuItem temaFrost = new RadioMenuItem("Frost Light");
		temaFrost.setToggleGroup(grupoTemas);
		temaFrost.setOnAction(e -> {
		    SceneManager.getInstance().cambiarTema(SceneManager.TEMA_FROST);
		    if (logger != null) logger.accept("[INFO] Tema cambiado a Frost Light");
		});

		RadioMenuItem temaObsidian = new RadioMenuItem("Obsidian Gold");
		temaObsidian.setToggleGroup(grupoTemas);
		temaObsidian.setOnAction(e -> {
		    SceneManager.getInstance().cambiarTema(SceneManager.TEMA_OBSIDIAN);
		    if (logger != null) logger.accept("[INFO] Tema cambiado a Obsidian Gold");
		});

		menuTemas.getItems().addAll(temaGlass, temaFrost, temaObsidian);

		MenuItem itemTutorial = new MenuItem("Guía Rápida");
		itemTutorial.setOnAction(e -> mostrarGuiaRapida());
		MenuItem itemAcercaDe = new MenuItem("Acerca de Loop");
		itemAcercaDe.setOnAction(e -> mostrarAcercaDe());

		menuAjustes.getItems().addAll(menuTemas, itemTutorial, new SeparatorMenuItem(), itemAcercaDe);
	}

	private void mostrarGuiaRapida() {
		Alert alerta = new Alert(AlertType.INFORMATION);
		alerta.setTitle("Guía Rápida de Loop");
		alerta.setHeaderText("📖 Cómo organizar tu trabajo");

		String tutorial = """
				1. Crea un Tablero: Usa los tableros para separar proyectos.

				2. Añade Columnas: Define tu flujo de trabajo (ej: Pendiente, En Progreso, Terminado).

				3. Crea Tareas: Haz clic en 'Nueva Tarea', escribe los detalles y arrástrala a una columna.

				4. Tareas Checklist: Usa este tipo de tarea si necesitas dividir un trabajo en varios pasos pequeños.

				5. Drag & Drop: ¡Simplemente arrastra las tareas de una columna a otra para actualizar su progreso!
				""";

		alerta.setContentText(tutorial);

		// Heredar el tema actual
		alerta.getDialogPane().getStylesheets().addAll(rootPane.getScene().getStylesheets());

		alerta.showAndWait();
	}

	private void mostrarAcercaDe() {
		Alert alerta = new Alert(AlertType.INFORMATION);
		alerta.setTitle("Acerca de Loop");
		alerta.setHeaderText("Loop Task Manager v1.0");
		alerta.setContentText(
				"Desarrollado con JavaFX, Spring Boot y Arquitectura Hexagonal.\n\nDiseñado para maximizar la productividad a través de flujos de trabajo visuales.");

		// Heredar el tema actual
		alerta.getDialogPane().getStylesheets().addAll(rootPane.getScene().getStylesheets());

		alerta.showAndWait();
	}

	private void crearMenuPerfil() {
		menuPerfil = new ContextMenu();

		MenuItem itemMiCuenta = new MenuItem("👤 Mi Cuenta");
		MenuItem itemEstadisticas = new MenuItem("📊 Mis Estadísticas");
		MenuItem itemCerrarSesion = new MenuItem("🚪 Cerrar Sesión");

		// Le damos color rojo al botón de cerrar sesión para que destaque
		itemCerrarSesion.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");

		// Conectamos con los métodos funcionales
		itemMiCuenta.setOnAction(e -> mostrarMiCuenta());
		itemEstadisticas.setOnAction(e -> mostrarEstadisticas());
		itemCerrarSesion.setOnAction(e -> confirmarCerrarSesion());

		menuPerfil.getItems().addAll(itemMiCuenta, itemEstadisticas, new SeparatorMenuItem(), itemCerrarSesion);
	}

	private void mostrarMiCuenta() {
		UsuarioDtoResponse usuarioActual = SceneManager.getInstance().getUsuarioActual();

		// Extraemos los datos usando los métodos del record
		String emailReal = usuarioActual.email();
		String nombreReal = usuarioActual.nombre();

		Dialog<Void> dialog = new Dialog<>();
		dialog.setTitle("Perfil de Usuario");
		dialog.setHeaderText("Información de tu cuenta");
		dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

		GridPane grid = new GridPane();
		grid.setHgap(30);
		grid.setVgap(15);
		grid.setPadding(new Insets(20, 20, 20, 20));

		// Si el nombre es null, ponemos un texto por defecto
		grid.addRow(0, new Label("Nombre:"), new Label(nombreReal != null ? nombreReal : "Usuario"));
		grid.addRow(1, new Label("Email de acceso:"), new Label(emailReal));
		grid.addRow(2, new Label("Estado de cuenta:"), new Label("Activa y Verificada"));

		grid.getChildren().forEach(nodo -> {
			if (GridPane.getColumnIndex(nodo) == 1) {
				nodo.setStyle("-fx-font-weight: bold; -fx-text-fill: #3b82f6;");
			} else {
				nodo.setStyle("-fx-text-fill: gray;");
			}
		});

		dialog.getDialogPane().setContent(grid);

		if (rootPane != null && rootPane.getScene() != null) {
			dialog.getDialogPane().getStylesheets().addAll(rootPane.getScene().getStylesheets());
		}

		dialog.showAndWait();
	}

	private void mostrarEstadisticas() {
		var usuarioActual = SceneManager.getInstance().getUsuarioActual();
		if (usuarioActual == null)
			return;

		String nombreUser = usuarioActual.nombre();

		Alert loading = new Alert(AlertType.INFORMATION);
		loading.setTitle("Mis Estadísticas");
		loading.setHeaderText("Calculando estadísticas...");
		loading.setContentText("Por favor, espera un momento mientras recopilamos tus datos.");

		if (rootPane != null && rootPane.getScene() != null) {
			loading.getDialogPane().getStylesheets().addAll(rootPane.getScene().getStylesheets());
		}
		loading.show();

		new Thread(() -> {
			try {
				TableroApiClient api = new TableroApiClient();

				var tableros = api.obtenerTablerosPorUsuario(usuarioActual.email());
				int totalTableros = tableros.size();

				int completadas = 0;
				int pendientes = 0;

				for (var tablero : tableros) {
					var columnas = api.obtenerColumnas(tablero.getIdTablero());
					for (var columna : columnas) {
						var tareas = api.obtenerTareas(tablero.getIdTablero(), columna.getIdColumna());
						for (var tarea : tareas) {
							if (tarea.isCompletada()) {
								completadas++;
							} else {
								pendientes++;
							}
						}
					}
				}

				final int finalCompletadas = completadas;
				final int finalPendientes = pendientes;

				Platform.runLater(() -> {
					loading.close();

					Alert alerta = new Alert(AlertType.INFORMATION);
					alerta.setTitle("Mis Estadísticas");
					alerta.setHeaderText("🚀 ¡Buen trabajo, " + nombreUser + "!");

					String stats = String.format(ESTADISTICAS_MSG, totalTableros, finalCompletadas, finalPendientes,
							(finalCompletadas >= finalPendientes && finalCompletadas > 0) ? "¡Imparable! 🔥"
									: "En progreso 📈");

					alerta.setContentText(stats);

					// Aplicamos el tema a la alerta final
					if (rootPane != null && rootPane.getScene() != null) {
						alerta.getDialogPane().getStylesheets().addAll(rootPane.getScene().getStylesheets());
					}

					alerta.showAndWait();
				});
			} catch (InterruptedException ex) {
				manejarInterrupcion(ex);
			} catch (Exception ex) {
				log.error(ex.getMessage());
				Platform.runLater(() -> {
					loading.close();

					Alert error = new Alert(AlertType.ERROR);
					error.setTitle("Error de Conexión");
					error.setHeaderText("Fallo de comunicación");
					error.setContentText("No se pudieron cargar las estadísticas de la API.");

					if (rootPane != null && rootPane.getScene() != null) {
						error.getDialogPane().getStylesheets().addAll(rootPane.getScene().getStylesheets());
					}
					error.showAndWait();
				});
			}
		}).start();
	}

	private void confirmarCerrarSesion() {
		Alert alerta = new Alert(AlertType.CONFIRMATION);
		alerta.setTitle("Cerrar Sesión");
		alerta.setHeaderText("¿Estás seguro de que deseas salir?");
		alerta.setContentText("Tendrás que volver a introducir tus datos la próxima vez.");

		if (rootPane != null && rootPane.getScene() != null) {
			alerta.getDialogPane().getStylesheets().addAll(rootPane.getScene().getStylesheets());
		}

		Optional<ButtonType> resultado = alerta.showAndWait();

		if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
			MenuSuperiorBuilder.log.info("Cerrando sesión del usuario...");

			SceneManager.getInstance().setUsuarioActual(null);
			SceneManager.getInstance().showVentanaLogin();
		}
	}

	private void manejarInterrupcion(InterruptedException ex) {
		log.error("El hilo fue interrumpido: {}", ex.getMessage());
		Thread.currentThread().interrupt();
	}
}