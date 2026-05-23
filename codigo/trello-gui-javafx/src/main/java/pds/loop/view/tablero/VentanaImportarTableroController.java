package pds.loop.view.tablero;

import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class VentanaImportarTableroController {

	public static final String ROJO = "#ef4444";
	@FXML
	private TextField txtUrlTablero;
	@FXML
	private Button btnImportar;
	@FXML
	private Label lblMensaje;

	// Usamos un Consumer para pasarle el ID limpio al controlador principal
	private Consumer<String> onImportarCallback;

	public void setOnImportar(Consumer<String> onImportarCallback) {
		this.onImportarCallback = onImportarCallback;
	}

	@FXML
	public void initialize() {
		// Para que el textfield no salga seleccionado al abrir
		javafx.application.Platform.runLater(() -> txtUrlTablero.getParent().requestFocus());
	}

	@FXML
	private void onImportarTablero() {
		String urlPegada = txtUrlTablero.getText().trim();

		if (urlPegada.isEmpty()) {
			mostrarMensaje("Pega un enlace antes de importar.", ROJO);
			return;
		}

		if (!urlPegada.startsWith("loop-app://tablero/")) {
			mostrarMensaje("El enlace no tiene un formato válido.", ROJO);
			return;
		}

		String idTablero = urlPegada.replace("loop-app://tablero/", "");

		if (onImportarCallback != null) {
			btnImportar.setDisable(true);
			mostrarMensaje("Importando...", "#3b82f6");
			onImportarCallback.accept(idTablero);
		}
	}

	// Metodo que llamaremos desde fuera si la importación falla
	public void mostrarError(String mensaje) {
		mostrarMensaje(mensaje, ROJO);
		btnImportar.setDisable(false);
	}

	private void mostrarMensaje(String texto, String colorHex) {
		lblMensaje.setText(texto);
		lblMensaje.setStyle("-fx-text-fill: " + colorHex + ";");
		lblMensaje.setVisible(true);
	}

	@FXML
	private void onCerrar() {
		cerrarVentana();
	}

	public void cerrarVentana() {
		Stage stage = (Stage) btnImportar.getScene().getWindow();
		stage.close();
	}
}