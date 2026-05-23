package pds.loop.view.tablero;

import java.util.ArrayList;
import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class VentanaCrearTableroController {

	/*
	 * COMPONENTES FXML
	 */
	@FXML
	private TextField txtNombre;
	@FXML
	private Label lblMostrarPlantillas;
	@FXML
	private VBox boxPlantillas;
	@FXML
	private HBox containerPlantillas;
	@FXML
	private Button btnGuardar;
	@FXML
	private Button btnCancelar;

	private Runnable onGuardar;
	private String nombreFinal;
	private String plantillaSeleccionada = "kanban.yaml";
	private boolean usandoPlantilla = false;

	private record PlantillaOpcion(String id, String titulo, String desc, String color) {
	}

	/*
	 * INICIALIZACIÓN
	 */
	@FXML
	public void initialize() {
		btnGuardar.setOnAction(e -> onGuardar());
		btnCancelar.setOnAction(e -> cerrar());

		cargarOpcionesPlantillas();

		// Lógica del Label que actúa como botón "Mostrar/Ocultar"
		lblMostrarPlantillas.setOnMouseClicked(e -> {
			usandoPlantilla = !usandoPlantilla;

			boxPlantillas.setVisible(usandoPlantilla);
			boxPlantillas.setManaged(usandoPlantilla);

			if (usandoPlantilla) {
				lblMostrarPlantillas.setText("Ocultar plantillas");
			} else {
				lblMostrarPlantillas.setText("Mostrar plantillas");
			}

			if (btnGuardar.getScene() != null && btnGuardar.getScene().getWindow() != null) {
				(btnGuardar.getScene().getWindow()).sizeToScene();
			}
		});
	}

	/*
	 * LÓGICA VISUAL DE PLANTILLAS
	 */
	private void cargarOpcionesPlantillas() {
		List<PlantillaOpcion> opciones = new ArrayList<>();
		opciones.add(new PlantillaOpcion("kanban.yaml", "Kanban Básico", "To Do, In Progress, Done.", "#3b82f6"));
		opciones.add(new PlantillaOpcion("scrum.yaml", "Scrum Ágil", "Backlog, Sprint, Code Review.", "#8b5cf6"));
		opciones.add(new PlantillaOpcion("gtd.yaml", "GTD", "Inbox, Next Actions, Waiting.", "#10b981"));

		for (PlantillaOpcion op : opciones) {
			containerPlantillas.getChildren().add(crearTarjetaPlantilla(op));
		}
	}

	private VBox crearTarjetaPlantilla(PlantillaOpcion op) {
		VBox card = new VBox(8);
		card.setPrefSize(140, 150);
		card.setMinWidth(140);
		card.setStyle(
				"-fx-background-color: rgba(30,41,59,0.7); -fx-border-color: rgba(255,255,255,0.1); -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 0;");
		card.setCursor(Cursor.HAND);

		// Barra superior de color
		VBox colorBar = new VBox();
		colorBar.setPrefHeight(6);
		colorBar.setMinHeight(6);
		colorBar.setStyle("-fx-background-color: " + op.color() + "; -fx-background-radius: 8 8 0 0;");

		// Textos
		VBox contenido = new VBox(6);
		contenido.setStyle("-fx-padding: 12;");

		Label title = new Label(op.titulo());
		title.setStyle("-fx-font-weight: bold; -fx-text-fill: white; -fx-wrap-text: true; -fx-font-size: 13px;");

		Label desc = new Label(op.desc());
		desc.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8; -fx-wrap-text: true;");

		contenido.getChildren().addAll(title, desc);
		card.getChildren().addAll(colorBar, contenido);

		card.setOnMouseClicked(e -> {
			plantillaSeleccionada = op.id();

			containerPlantillas.getChildren().forEach(n -> n.setStyle(
					"-fx-background-color: rgba(30,41,59,0.7); -fx-border-color: rgba(255,255,255,0.1); -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 0;"));

			card.setStyle(
					"-fx-background-color: rgba(30,41,59,1.0); -fx-border-color: #3b82f6; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 0;");
		});

		if (op.id().equals(plantillaSeleccionada)) {
			card.setStyle(
					"-fx-background-color: rgba(30,41,59,1.0); -fx-border-color: #3b82f6; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 0;");
		}

		return card;
	}

	/*
	 * ACCIONES DE LA VENTANA
	 */
	public void setOnGuardar(Runnable callback) {
		this.onGuardar = callback;
	}

	private void onGuardar() {
		String nombre = txtNombre.getText();

		if (nombre == null || nombre.isBlank()) {
			Alert alerta = new Alert(Alert.AlertType.WARNING);
			alerta.setTitle("Nombre vacío");
			alerta.setHeaderText(null);
			alerta.setContentText("Por favor, introduce un nombre para tu tablero.");

			if (btnGuardar.getScene() != null) {
				alerta.getDialogPane().getStylesheets().addAll(btnGuardar.getScene().getStylesheets());
			}

			alerta.showAndWait();
			return;
		}

		this.nombreFinal = nombre;

		if (onGuardar != null) {
			onGuardar.run();
		}
	}

	public void cerrar() {
		Stage stage = (Stage) btnCancelar.getScene().getWindow();
		stage.close();
	}

	/*
	 * GETTERS DE RESULTADO
	 */
	public String getNombreFinal() {
		return nombreFinal;
	}

	public String getPlantillaFinal() {

		if (!usandoPlantilla) {
			return "blanco.yaml";
		}
		return plantillaSeleccionada;
	}
}