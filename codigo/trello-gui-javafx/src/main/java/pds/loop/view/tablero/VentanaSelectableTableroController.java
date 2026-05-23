package pds.loop.view.tablero;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import pds.loop.view.SceneManager;
import pds.loop.view.client.TableroApiClient;
import pds.loop.view.client.dto.TableroDtoResponse;
import pds.loop.view.client.dto.UsuarioDtoResponse;
import pds.loop.view.exceptions.CrearTableroException;
import pds.loop.view.tablero.menu.MenuSuperiorBuilder;

public class VentanaSelectableTableroController {

	/*
	 * PROPIEDADES
	 */

	@FXML
	private BorderPane rootPane;
	@FXML
	private Button btnAjustes;
	@FXML
	private StackPane avatarContainer;
	@FXML
	private Label lblNavbarName;
	@FXML
	private Label lblAvatarInicial;
	@FXML
	private Label lblWelcome;
	@FXML
	private Label lblStatusName;
	@FXML
	private FlowPane gridTableros;
	@FXML
	private VBox btnNuevoTablero;

	private final TableroApiClient api = new TableroApiClient();
	private UsuarioDtoResponse usuario;
	private static Logger log = LoggerFactory.getLogger(VentanaSelectableTableroController.class);

	@FXML
	public void initialize() {
		// Obtener usuario de la sesión
		this.usuario = SceneManager.getInstance().getUsuarioActual();

		// Si no hay sesión válida, lo echamos al Login al instante
		if (this.usuario == null) {
			log.info("Intento de acceso sin sesión. Redirigiendo al Login...");
			SceneManager.getInstance().showVentanaLogin();
			return; // Cortamos la ejecución aquí
		}

		configurarUIUsuario();
		cargarTablerosReales();

		MenuSuperiorBuilder menuBuilder = new MenuSuperiorBuilder(btnAjustes, avatarContainer, rootPane, null);
		menuBuilder.inicializar();

		// Configurar eventos
		btnNuevoTablero.setOnMouseClicked(event -> handleCrearNuevoTablero());
	}

	/*
	 * METODOS
	 */

	private void configurarUIUsuario() {
		String nombre = usuario.nombre();
		lblWelcome.setText("Bienvenido, " + nombre);
		lblNavbarName.setText(nombre);
		lblStatusName.setText(nombre);

		if (nombre != null && !nombre.isEmpty()) {
			lblAvatarInicial.setText(nombre.substring(0, 1).toUpperCase());
		}
	}

	private void cargarTablerosReales() {
		new Thread(() -> {
			try {
				List<TableroDtoResponse> lista = api.obtenerTablerosPorUsuario(usuario.email());

				Platform.runLater(() -> {
					// LIMPIEZA: Borramos los tableros estáticos del FXML pero dejamos el botón de
					// "+"
					gridTableros.getChildren().removeIf(nodo -> nodo != btnNuevoTablero);

					// LLENADO: Creamos las tarjetas dinámicas
					for (TableroDtoResponse t : lista) {
						// Insertamos al principio para que el botón "+" se desplace al final
						gridTableros.getChildren().add(gridTableros.getChildren().size() - 1, crearTarjetaTablero(t));
					}
				});
			} catch (InterruptedException e) {
				manejarInterrupcion(e);
			} catch (Exception e) {
				String mensaje = extraerMensajeDeError(e.getMessage());
				Platform.runLater(() -> {
					Alert alert = new Alert(Alert.AlertType.ERROR);
					alert.setTitle("Error de carga");
					alert.setHeaderText("No se pudieron cargar tus tableros");
					alert.setContentText(mensaje);
					alert.showAndWait();
				});
				log.error(mensaje);
			}
		}).start();
	}

	/**
	 * Crea un nodo VBox que imita exactamente el diseño de tu FXML
	 */
	private VBox crearTarjetaTablero(TableroDtoResponse t) {
		VBox tile = new VBox();
		tile.setPrefSize(256, 154);
		tile.getStyleClass().add("board-tile");
		tile.setCursor(Cursor.HAND);

		// Barra de color superior (puedes alternar clases: blue, orange, green)
		Region colorBar = new Region();
		colorBar.setPrefHeight(6);
		colorBar.getStyleClass().add("board-tile-bar-blue");

		VBox body = new VBox(6);
		VBox.setVgrow(body, Priority.ALWAYS);
		body.setPadding(new Insets(14));

		Label title = new Label(t.getNombreTablero());
		title.getStyleClass().add("board-tile-title");

		Separator sep = new Separator();
		sep.getStyleClass().add("sidebar-separator");

		Region spacer = new Region();
		VBox.setVgrow(spacer, Priority.ALWAYS);

		Button btnOpen = new Button("Abrir tablero  →");
		btnOpen.setMaxWidth(Double.MAX_VALUE);
		btnOpen.getStyleClass().add("board-tile-btn");

		body.getChildren().addAll(title, sep, spacer, btnOpen);
		tile.getChildren().addAll(colorBar, body);

		// Evento para abrir el tablero seleccionado
		tile.setOnMouseClicked(e -> SceneManager.getInstance().showVentanaPrincipal(t.getIdTablero(), usuario.email()));

		return tile;
	}

	private void handleCrearNuevoTablero() {
		SceneManager.getInstance().abrirPopup("/pds/loop/view/tablero/VentanaCrearTablero.fxml", "Nuevo Tablero",
				(VentanaCrearTableroController ctrl) -> {

					ctrl.setOnGuardar(() -> {
						String nombreTablero = ctrl.getNombreFinal();
						String plantillaSeleccionada = ctrl.getPlantillaFinal();

						// Llamada a la API en segundo plano
						new Thread(() -> {
							try {
								TableroDtoResponse nuevo = api.crearTablero(nombreTablero, usuario.email(),
										plantillaSeleccionada);

								Platform.runLater(() -> {
									// A. Cerramos la ventana modal actual
									ctrl.cerrar();
									// B. Navegamos al nuevo tablero
									SceneManager.getInstance().showVentanaPrincipal(nuevo.getIdTablero(), usuario.email());
								});
							} catch (CrearTableroException ex) {
								// Capturamos el mensaje que viene del @ExceptionHandler del backend
								Platform.runLater(() -> {
									Alert alertError = new Alert(Alert.AlertType.WARNING);
									alertError.setTitle("Validación de Negocio");
									alertError.setHeaderText("No se pudo crear el tablero");
									// Mostramos el mensaje real: "El nombre es demasiado largo", etc.
									alertError.setContentText(ex.getMessage());

									if (rootPane != null && rootPane.getScene() != null) {
										alertError.getDialogPane().getStylesheets()
												.addAll(rootPane.getScene().getStylesheets());
									}
									alertError.showAndWait();
								});
							} catch (InterruptedException ex) {
								manejarInterrupcion(ex);
							} catch (Exception ex) {
								log.error("Error al crear tablero", ex);
								Platform.runLater(() -> {
									Alert alertError = new Alert(Alert.AlertType.ERROR);
									alertError.setTitle("Error técnico");
									alertError.setHeaderText("Fallo de comunicación");
									alertError.setContentText("Revisa tu conexión o inténtalo más tarde.");

									if (rootPane != null && rootPane.getScene() != null) {
										alertError.getDialogPane().getStylesheets()
												.addAll(rootPane.getScene().getStylesheets());
									}
									alertError.showAndWait();
								});
							}
						}).start();
					});
				});
	}

	private String extraerMensajeDeError(String rawMessage) {
		try {
			if (rawMessage.contains("{")) {
				// Buscamos el texto entre "message":" y la siguiente "
				int inicio = rawMessage.indexOf("\"message\":\"") + 11;
				int fin = rawMessage.indexOf("\"", inicio);
				if (inicio > 10 && fin > inicio) {
					return rawMessage.substring(inicio, fin);
				}
			}
		} catch (Exception ex) {
			log.error("Error al extraer mensaje de error", ex);
		}
		return rawMessage; // Si falla la limpieza, devolvemos lo que haya
	}

	private void manejarInterrupcion(InterruptedException ex) {
		log.error("El hilo fue interrumpido: {}", ex.getMessage());
		Thread.currentThread().interrupt();
	}

}