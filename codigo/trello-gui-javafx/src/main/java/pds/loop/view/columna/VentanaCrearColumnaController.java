package pds.loop.view.columna;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class VentanaCrearColumnaController {

	/*
	 * PROPIEDADES
	 */

	@FXML
	private TextField txtNombre;
	@FXML
	private Button btnGuardar;
	@FXML
	private Button btnCancelar;

	private Runnable onGuardar;
	private String nombreFinal;

	@FXML
	public void initialize() {
		btnGuardar.setOnAction(e -> onGuardar());
		btnCancelar.setOnAction(e -> cerrar());
	}

	/*
	 * METODOS
	 */

	public void setOnGuardar(Runnable callback) {
		this.onGuardar = callback;
	}

	private void onGuardar() {
		String nombre = txtNombre.getText();
		if (nombre == null || nombre.isBlank()) {
			return;
		}

		this.nombreFinal = nombre;

		if (onGuardar != null) {
			onGuardar.run();
		}
		cerrar();
	}

	private void cerrar() {
		Stage stage = (Stage) btnCancelar.getScene().getWindow();
		stage.close();
	}

	public String getNombreFinal() {
		return nombreFinal;
	}
}
