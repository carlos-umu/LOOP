package pds.loop.view.tablero;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pds.loop.view.client.dto.TableroDtoResponse;

public class VentanaEditarTableroController {

	/*
	 * PROPIEDADES FXML
	 */
	@FXML
	private Label lblTituloTablero;
	@FXML
	private TextField txtNombre;
	@FXML
	private TextField txtEmailCreador;
	@FXML
	private CheckBox chkBloqueado;
	@FXML
	private Button btnGuardar;
	@FXML
	private Button btnCancelar;
	@FXML
	private Button btnEliminar;

	/*
	 * PROPIEDADES
	 */
	private Runnable onGuardar;
	private Runnable onEliminar;

	private String nombreFinal;
	private boolean bloqueadoFinal;

	/*
	 * METODOS
	 */

	@FXML
	public void initialize() {
		btnGuardar.setOnAction(e -> onGuardar());
		btnCancelar.setOnAction(e -> cerrar());
		btnEliminar.setOnAction(e -> onEliminarAccion());
	}

	public void setTablero(TableroDtoResponse tablero) {
		lblTituloTablero.setText(tablero.getNombreTablero());
		txtNombre.setText(tablero.getNombreTablero());
		txtEmailCreador.setText(tablero.getEmailCreador());
		chkBloqueado.setSelected(tablero.isBloqueadoTablero());
		txtEmailCreador.setEditable(false);
	}

	/*
	 * Inyectamos el comportamiento desde VentanaPrincipalController.
	 */
	public void setOnGuardar(Runnable callback) {
		this.onGuardar = callback;
	}

	public void setOnEliminar(Runnable callback) {
		this.onEliminar = callback;
	}

	private void onGuardar() {
		String nombre = txtNombre.getText();
		if (nombre == null || nombre.isBlank()) {
			Alert alerta = new Alert(Alert.AlertType.WARNING);
			alerta.setTitle("Nombre inválido");
			alerta.setHeaderText(null);
			alerta.setContentText("El nombre del tablero no puede estar vacío.");

			// Heredamos el tema CSS del botón para que no salga fea
			if (btnGuardar.getScene() != null) {
				alerta.getDialogPane().getStylesheets().addAll(btnGuardar.getScene().getStylesheets());
			}
			alerta.showAndWait();
			return;
		}

		nombreFinal = nombre;
		bloqueadoFinal = chkBloqueado.isSelected();

		if (onGuardar != null)
			onGuardar.run();
		cerrar();
	}

	private void onEliminarAccion() {
		Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
		alerta.setTitle("Eliminar Tablero");
		alerta.setHeaderText("¿Estás seguro de eliminar este tablero?");
		alerta.setContentText("Esta acción es irreversible. Se borrarán todas las columnas y tareas asociadas.");

		if (btnEliminar.getScene() != null) {
			alerta.getDialogPane().getStylesheets().addAll(btnEliminar.getScene().getStylesheets());
		}

		alerta.showAndWait().ifPresent(respuesta -> {
			if (respuesta == ButtonType.OK) {
				if (onEliminar != null)
					onEliminar.run();
				cerrar();
			}
		});
	}

	private void cerrar() {
		Stage stage = (Stage) btnCancelar.getScene().getWindow();
		stage.close();
	}

	/*
	 * GETTERS
	 */
	public String getNombreFinal() {
		return nombreFinal;
	}

	public boolean isBloqueadoFinal() {
		return bloqueadoFinal;
	}
}