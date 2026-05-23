package pds.loop.view.etiqueta;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pds.loop.view.client.dto.EtiquetaDtoResponse;

public class VentanaEditarEtiquetaController {

	/*
	 * PROPIEDADES
	 */

	@FXML
	private Label lblTitulo;
	@FXML
	private TextField txtNombre;
	@FXML
	private ColorPicker cpColor;
	@FXML
	private Button btnGuardar;
	@FXML
	private Button btnCancelar;
	@FXML
	private Button btnBorrar;

	private Runnable onGuardarAction;
	private Runnable onBorrarAction;

	@FXML
	public void initialize() {
		btnGuardar.setOnAction(e -> handleGuardar());
		btnCancelar.setOnAction(e -> cerrar());
		btnBorrar.setOnAction(e -> handleBorrar());
	}

	/*
	 * METODOS
	 */
	public void setEtiqueta(EtiquetaDtoResponse etiqueta) {
		lblTitulo.setText(etiqueta.getNombre());
		txtNombre.setText(etiqueta.getNombre());
		if (etiqueta.getColor() != null && !etiqueta.getColor().isBlank()) {
			cpColor.setValue(javafx.scene.paint.Color.web(etiqueta.getColor()));
		}
	}

	public String getNombreFinal() {
		return txtNombre.getText();
	}

	public String getColorFinal() {
		if (cpColor.getValue() != null) {
			javafx.scene.paint.Color fxColor = cpColor.getValue();
			return String.format("#%02X%02X%02X", (int) (fxColor.getRed() * 255), (int) (fxColor.getGreen() * 255),
					(int) (fxColor.getBlue() * 255));
		}
		return null;
	}

	public void setOnGuardar(Runnable onGuardarAction) {
		this.onGuardarAction = onGuardarAction;
	}

	public void setOnBorrar(Runnable onBorrarAction) {
		this.onBorrarAction = onBorrarAction;
	}

	private void handleGuardar() {
		if (onGuardarAction != null)
			onGuardarAction.run();
		cerrar();
	}

	private void handleBorrar() {
		if (onBorrarAction != null)
			onBorrarAction.run();
		cerrar();
	}

	private void cerrar() {
		((Stage) txtNombre.getScene().getWindow()).close();
	}
}