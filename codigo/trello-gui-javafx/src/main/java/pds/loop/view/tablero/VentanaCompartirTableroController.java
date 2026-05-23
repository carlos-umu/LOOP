package pds.loop.view.tablero;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.Stage;

public class VentanaCompartirTableroController {
	/*
	 * PROPIEDADES
	 */

	@FXML
	private TextField txtUrlTablero;
	@FXML
	private Button btnCopiar;
	@FXML
	private Label lblMensaje;

	private Runnable onCopiarCallback;

	/*
	 * METODOS
	 */

	public void setUrlTablero(String idTablero) {
		String urlGenerada = "loop-app://tablero/" + idTablero;
		txtUrlTablero.setText(urlGenerada);

		javafx.application.Platform.runLater(() -> {
			btnCopiar.requestFocus();
		});
	}

	public void setOnCopiar(Runnable onCopiarCallback) {
		this.onCopiarCallback = onCopiarCallback;
	}

	@FXML
	private void onCopiarUrl() {
		// Copiar al portapapeles
		final Clipboard clipboard = Clipboard.getSystemClipboard();
		final ClipboardContent content = new ClipboardContent();
		content.putString(txtUrlTablero.getText());
		clipboard.setContent(content);

		lblMensaje.setText("¡Enlace copiado al portapapeles!");
		lblMensaje.setVisible(true);

		if (onCopiarCallback != null) {
			onCopiarCallback.run();
		}
	}

	@FXML
	private void onCerrar() {
		Stage stage = (Stage) btnCopiar.getScene().getWindow();
		stage.close();
	}
}