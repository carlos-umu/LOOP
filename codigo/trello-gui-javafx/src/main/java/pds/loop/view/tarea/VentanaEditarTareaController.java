package pds.loop.view.tarea;

import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import pds.loop.view.client.TableroApiClient;
import pds.loop.view.client.dto.ItemChecklistDtoResponse;
import pds.loop.view.client.dto.TareaDtoResponse;
import pds.loop.view.exceptions.EditarTareaException;
import pds.loop.view.exceptions.EliminarTareaException;

public class VentanaEditarTareaController {
	private static final Logger log = LoggerFactory.getLogger(VentanaEditarTareaController.class);

	/*
	 * PROPIEDADES
	 */

	// Componentes comunes
	@FXML
	private TextField editTitulo;
	@FXML
	private ColorPicker editColorCard;
	@FXML
	private DatePicker editFecha; // Lo preparamos por si lo usas a futuro

	// Solo Tarea Simple
	@FXML
	private TextArea editDesc;
	@FXML
	private CheckBox checkCompletada;

	// Solo Checklist
	@FXML
	private ProgressBar progressBar;
	@FXML
	private Label lblProgreso; // Necesitas añadir fx:id="lblProgreso" en tu FXML de Checklist en el Label del
								// 66%
	@FXML
	private VBox itemsContainer; // Necesitas añadir fx:id="itemsContainer" en tu FXML al VBox que contiene los
									// CheckBox
	@FXML
	private TextField txtNuevoItem; // Añade fx:id="txtNuevoItem" en tu FXML
	@FXML
	private Button btnAnadirItem; // Añade fx:id="btnAnadirItem" en tu FXML

	private String tableroId;
	private String columnaId;
	private TareaDtoResponse tareaActual;
	private Consumer<String> onRefrescarTablero;
	private final TableroApiClient api = new TableroApiClient();

	/*
	 * METODOS
	 */

	public void setDatos(String tableroId, String columnaId, TareaDtoResponse tarea, Consumer<String> onRefrescarTablero) {
		this.tableroId = tableroId;
		this.columnaId = columnaId;
		this.tareaActual = tarea;
		this.onRefrescarTablero = onRefrescarTablero;

		// 1. Cargar datos comunes
		if (editTitulo != null)
			editTitulo.setText(tarea.getTitulo());

		if (editColorCard != null && tarea.getColorFondo() != null && !tarea.getColorFondo().equals("null")
				&& !tarea.getColorFondo().isBlank()) {
			try {
				editColorCard.setValue(Color.web(tarea.getColorFondo()));
			} catch (Exception ex) {
				log.error(ex.getMessage());
			}
		}

		// 2. Cargar datos específicos si es Tarea Simple
		if (editDesc != null)
			editDesc.setText(tarea.getDescripcion() != null ? tarea.getDescripcion() : "");
		if (checkCompletada != null)
			checkCompletada.setSelected(tarea.isCompletada());

		// 3. Cargar datos específicos si es Checklist
		if ("CHECKLIST".equalsIgnoreCase(tarea.getTipo()) && itemsContainer != null) {
			configurarBotonAnadir();
			renderizarListaChecklist();
		}
	}

	/*
	 * LÓGICA ESPECÍFICA DE CHECKLIST
	 */
	private void renderizarListaChecklist() {
		if (itemsContainer == null)
			return;

		itemsContainer.getChildren().clear();

		int totalItems = tareaActual.getChecklist() != null ? tareaActual.getChecklist().size() : 0;
		long completados = tareaActual.getChecklist() != null
				? tareaActual.getChecklist().stream().filter(i -> i.isCompletado()).count()
				: 0;
		double progreso = totalItems == 0 ? 0 : (double) completados / totalItems;

		if (progressBar != null)
			progressBar.setProgress(progreso);
		if (lblProgreso != null)
			lblProgreso.setText(String.format("%d%%", (int) (progreso * 100)));

		if (tareaActual.getChecklist() != null) {
			for (ItemChecklistDtoResponse item : tareaActual.getChecklist()) {
				HBox row = crearFilaChecklist(item);
				itemsContainer.getChildren().add(row);
			}
		}
	}

	private HBox crearFilaChecklist(ItemChecklistDtoResponse item) {
		HBox row = new HBox(10);
		row.setAlignment(Pos.CENTER_LEFT);

		CheckBox chk = new CheckBox();
		chk.setSelected(item.isCompletado());
		chk.getStyleClass().add("tarjeta-check-item");

		Label lblFila = new Label(item.getContenido());
		lblFila.setWrapText(true);
		lblFila.setMaxWidth(Double.MAX_VALUE);
		HBox.setHgrow(lblFila, Priority.ALWAYS);

		if (item.isCompletado()) {
			lblFila.setStyle("-fx-text-fill: #64748b; -fx-strikethrough: true;");
		} else {
			lblFila.setStyle("-fx-text-fill: #e2e8f0;");
		}

		chk.setOnAction(e -> {
			item.setCompletado(chk.isSelected());
			renderizarListaChecklist();
		});

		Button btnBorrar = new Button();
		btnBorrar.getStyleClass().add("btn-tarjeta-icon-danger");
		SVGPath svg = new SVGPath();
		svg.setContent(
				"M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z");
		svg.setFill(Color.web("#94a3b8"));
		svg.setScaleX(0.6);
		svg.setScaleY(0.6);
		btnBorrar.setGraphic(svg);

		btnBorrar.setOnAction(e -> {
			tareaActual.getChecklist().remove(item);
			renderizarListaChecklist();
		});

		row.getChildren().addAll(chk, lblFila, btnBorrar);
		return row;
	}

	private void configurarBotonAnadir() {
		Runnable accionAnadir = () -> {
			String texto = txtNuevoItem.getText();
			if (texto != null && !texto.isBlank()) {
				ItemChecklistDtoResponse nuevoItem = new ItemChecklistDtoResponse();
				nuevoItem.setContenido(texto);
				nuevoItem.setCompletado(false);

				if (tareaActual.getChecklist() == null) {
					tareaActual.setChecklist(new java.util.ArrayList<>());
				}

				tareaActual.getChecklist().add(nuevoItem);

				txtNuevoItem.clear();
				renderizarListaChecklist();
			}
		};

		if (btnAnadirItem != null)
			btnAnadirItem.setOnAction(e -> accionAnadir.run());
		if (txtNuevoItem != null)
			txtNuevoItem.setOnAction(e -> accionAnadir.run());
	}

	/*
	 * ACCIONES DE GUARDAR / BORRAR LA TAREA ENTERA
	 */
	@FXML
	private void onGuardarCambios() {
		actualizarDatosTareaDesdeUI();

		enHilo(() -> {
			try {
				api.editarTarea(tableroId, columnaId, tareaActual.getIdTarea(), tareaActual);

				Platform.runLater(() -> {
					if (onRefrescarTablero != null)
						onRefrescarTablero.accept("[OK] Tarea '" + tareaActual.getTitulo() + "' actualizada.");
					cerrarVentana();
				});
			} catch (EditarTareaException ex) {
				Platform.runLater(() -> mostrarAlertaDinamica(
						"Error al guardar la tarea",
						"No se ha podido guardar la tarea",
						ex.getMessage(),
						Alert.AlertType.WARNING
				));
			} catch (InterruptedException ex) {
				manejarInterrupcion(ex);
			} catch (Exception ex) {
				log.error(ex.getMessage());
			}
		});
	}

	@FXML
	private void onEliminarTarea() {
		Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
		confirm.setTitle("Eliminar Tarea");
		confirm.setHeaderText(null);
		confirm.setContentText("¿Estás seguro de que quieres eliminar esta tarea?");

		confirm.showAndWait()
				.filter(response -> response == ButtonType.OK)
				.ifPresent(response -> procesarEliminacionTarea());
	}

	@FXML
	private void onCancelar() {
		cerrarVentana();
	}

	private void cerrarVentana() {
		Stage stage = (Stage) editTitulo.getScene().getWindow();
		stage.close();
	}

	private void enHilo(Runnable run) {
		Thread t = new Thread(run);
		t.setDaemon(true);
		t.start();
	}

	private void manejarInterrupcion(InterruptedException ex) {
		log.error("El hilo fue interrumpido: {}", ex.getMessage());
		Thread.currentThread().interrupt();
	}

	// --- MÉTODOS AUXILIARES PARA REDUCIR COMPLEJIDAD ---

	private void actualizarDatosTareaDesdeUI() {
		tareaActual.setTitulo(editTitulo.getText());

		if (editColorCard != null && editColorCard.getValue() != null) {
			tareaActual.setColorFondo("#" + editColorCard.getValue().toString().substring(2, 8));
		}
		if (checkCompletada != null) {
			tareaActual.setCompletada(checkCompletada.isSelected());
		}
		if (editDesc != null) {
			tareaActual.setDescripcion(editDesc.getText());
		}
	}

	private void mostrarAlertaDinamica(String titulo, String cabecera, String contenido, Alert.AlertType tipo) {
		Alert alert = new Alert(tipo);
		alert.setTitle(titulo);
		alert.setHeaderText(cabecera);
		alert.setContentText(contenido);
		alert.showAndWait();
	}

	private void procesarEliminacionTarea() {
		enHilo(() -> {
			try {
				api.eliminarTarea(tableroId, columnaId, tareaActual.getIdTarea());

				Platform.runLater(this::finalizarEdicionConExito);

			} catch (EliminarTareaException ex) {
				Platform.runLater(() -> mostrarAlertaDinamica("Acción denegada", "No se pudo eliminar la tarea", ex.getMessage(), Alert.AlertType.WARNING));
			} catch (InterruptedException ex) {
				manejarInterrupcion(ex);
			} catch (Exception ex) {
				Platform.runLater(() -> mostrarAlertaDinamica("Error desconocido", "No se pudo eliminar la tarea", ex.getMessage(), Alert.AlertType.ERROR));
			}
		});
	}

	private void finalizarEdicionConExito() {
		if (onRefrescarTablero != null) {
        onRefrescarTablero.accept("[OK] Tarea '" + tareaActual.getTitulo() + "' eliminada.");
    }
    cerrarVentana();
	}
}