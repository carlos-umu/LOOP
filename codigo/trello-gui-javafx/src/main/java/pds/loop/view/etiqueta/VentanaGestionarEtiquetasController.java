package pds.loop.view.etiqueta;

import java.util.List;
import java.util.function.Consumer;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pds.loop.view.client.TableroApiClient;
import pds.loop.view.client.dto.EtiquetaDtoResponse;
import pds.loop.view.client.dto.TareaDtoResponse;

public class VentanaGestionarEtiquetasController {
	private static final Logger log = LoggerFactory.getLogger(VentanaGestionarEtiquetasController.class);

	/*
	 * PROPIEDADES
	 */

	@FXML
	private Label lblTituloTarea;
	@FXML
	private VBox boxAsignadas;
	@FXML
	private ComboBox<EtiquetaDtoResponse> cmbNoAsignadas;
	@FXML
	private Button btnAnadir;
	@FXML
	private Button btnCerrar;

	private final TableroApiClient api = new TableroApiClient();
	private String tableroId;
	private String columnaId;
	private TareaDtoResponse tarea;
	private Consumer<String> onActualizado;

	@FXML
	public void initialize() {
		btnCerrar.setOnAction(e -> cerrarVentana());
		btnAnadir.setOnAction(e -> onAnadirEtiqueta());

		cmbNoAsignadas.setConverter(new StringConverter<>() {
			@Override
			public String toString(EtiquetaDtoResponse object) {
				return object == null ? "" : object.getNombre();
			}

			@Override
			public EtiquetaDtoResponse fromString(String string) {
				return null;
			}
		});
	}
	/*
	 * METODOS
	 */

	public void setDatos(String tableroId, String columnaId, TareaDtoResponse tarea, Consumer<String> onActualizado) {
		this.tableroId = tableroId;
		this.columnaId = columnaId;
		this.tarea = tarea;
		this.onActualizado = onActualizado;

		lblTituloTarea.setText("Etiquetas - " + tarea.getTitulo());
		cargarEtiquetas();
	}

	private void cargarEtiquetas() {
		enHilo(() -> {
			try {
				List<EtiquetaDtoResponse> todas = api.obtenerEtiquetas(tableroId);
				List<EtiquetaDtoResponse> asignadas = api.obtenerEtiquetasDeTarea(tableroId, columnaId, tarea.getIdTarea());

				Platform.runLater(() -> {
					boxAsignadas.getChildren().clear();
					cmbNoAsignadas.getItems().clear();

					if (asignadas == null || asignadas.isEmpty()) {
						Label lblVacio = new Label("No hay etiquetas asignadas.");
						lblVacio.setStyle("-fx-text-fill: #94a3b8; -fx-font-style: italic; -fx-font-size: 13px;");
						boxAsignadas.getChildren().add(lblVacio);
					} else {
						for (EtiquetaDtoResponse et : asignadas) {
							HBox row = new HBox(10);
							row.setAlignment(Pos.CENTER_LEFT);

							Circle circle = new Circle(6);
							circle.setStyle("-fx-fill: " + (et.getColor() != null ? et.getColor() : "#ffffff") + ";");

							Label lblNombre = new Label(et.getNombre());
							lblNombre.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");
							HBox.setHgrow(lblNombre, Priority.ALWAYS);
							lblNombre.setMaxWidth(Double.MAX_VALUE);

							Button btnQuitar = new Button("❌");
							btnQuitar.setStyle(
									"-fx-background-color: transparent; -fx-text-fill: #ef4444; -fx-cursor: hand;");
							btnQuitar.setOnAction(e -> onQuitarEtiqueta(et.getIdEtiqueta(), et.getNombre()));

							row.getChildren().addAll(circle, lblNombre, btnQuitar);
							boxAsignadas.getChildren().add(row);
						}
					}

					List<EtiquetaDtoResponse> disponibles = todas.stream().filter(t -> asignadas == null
							|| asignadas.stream().noneMatch(a -> a.getIdEtiqueta().equals(t.getIdEtiqueta()))).toList();

					cmbNoAsignadas.getItems().addAll(disponibles);
				});
			} catch (InterruptedException ex) {
				manejarInterrupcion(ex);
			} catch (Exception ex) {
				log.error(ex.getMessage());
			}
		});
	}

	private void onAnadirEtiqueta() {
		EtiquetaDtoResponse seleccionada = cmbNoAsignadas.getValue();
		if (seleccionada != null) {
			enHilo(() -> {
				try {
					api.asignarEtiquetaATarea(tableroId, columnaId, tarea.getIdTarea(), seleccionada.getIdEtiqueta());
					Platform.runLater(() -> {
						if (onActualizado != null)
							onActualizado.accept("[OK] Etiqueta '" + seleccionada.getNombre() + "' asignada a la tarea.");
						cargarEtiquetas();
					});
				} catch (InterruptedException ex) {
					manejarInterrupcion(ex);
				} catch (Exception ex) {
					log.error(ex.getMessage());
				}
			});
		}
	}

	private void onQuitarEtiqueta(String idEtiqueta, String nombreEtiqueta) {
		enHilo(() -> {
			try {
				api.quitarEtiquetaDeTarea(tableroId, columnaId, tarea.getIdTarea(), idEtiqueta);
				Platform.runLater(() -> {
					if (onActualizado != null)
						onActualizado.accept("[OK] Etiqueta '" + nombreEtiqueta + "' quitada de la tarea.");
					cargarEtiquetas();
				});
			} catch (InterruptedException ex) {
				manejarInterrupcion(ex);
			} catch (Exception ex) {
				log.error(ex.getMessage());
			}
		});
	}

	private void cerrarVentana() {
		Stage stage = (Stage) btnCerrar.getScene().getWindow();
		stage.close();
	}

	private void enHilo(Runnable task) {
		Thread t = new Thread(task);
		t.setDaemon(true);
		t.start();
	}

	private void manejarInterrupcion(InterruptedException ex) {
		log.error("El hilo fue interrumpido: {}", ex.getMessage());
		Thread.currentThread().interrupt();
	}
}
