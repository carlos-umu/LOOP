package pds.loop.view.auth;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import pds.loop.view.SceneManager;

public class VentanaLoginEmailController {

	/*
	 * PROPIEDADES
	 */

	@FXML
	private TextField txtEmail;

	@FXML
	private Button btnEnviar;

	@FXML
	private Label lblError;

	private final HttpClient httpClient = HttpClient.newHttpClient();
	private static final Logger log = LoggerFactory.getLogger(VentanaLoginEmailController.class);
	private static final String TEXT_FIELD_ERROR = "text-field-error";

	@FXML
	public void initialize() {
		if (lblError != null) {
			lblError.setText("");
		}
	}

	/*
	 * METODOS
	 */
	@FXML
	private void handleBotonObtenerCode() {
		String email = txtEmail.getText().trim().toLowerCase();

		limpiarError();

		if (esEmailValido(email)) {
			btnEnviar.setDisable(true);

			String jsonBody = String.format("{\"email\": \"%s\"}", email);

			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create("http://localhost:8080/usuarios/solicitar-codigo")) // Tu endpoint
					.header("Content-Type", "application/json") // Le decimos a Spring que es JSON
					.POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build();

			httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
				Platform.runLater(() -> procesarRespuestaBackend(response, email));
			}).exceptionally(ex -> {
				Platform.runLater(() -> {
					mostrarError("Error de conexión con el servidor");
					btnEnviar.setDisable(false);
				});
				return null;
			});
		} else {
			mostrarError("Por favor, introduce un correo válido (@um.es)");
		}
	}

	private void procesarRespuestaBackend(HttpResponse<String> response, String email) {
		int statusCode = response.statusCode();

		switch (statusCode) {
		case 200, 201 -> {
			String respuesta = "Éxito. Respuesta del servidor: " + response.body();
			log.info(respuesta);
			SceneManager.getInstance().showVentanaVerificacion(email);

		}
		case 400 -> {
			mostrarError("El formato del correo es rechazado por el servidor.");
			btnEnviar.setDisable(false);

		}
		case 404, 401 -> {
			mostrarError("Usuario no encontrado o no autorizado.");
			btnEnviar.setDisable(false);

		}
		default -> {
			mostrarError("Error interno del servidor. Inténtalo más tarde.");
			btnEnviar.setDisable(false);
		}
		}
	}

	private boolean esEmailValido(String email) {
		if (email == null || email.trim().isEmpty()) {
			return false;
		}
		String emailLower = email.trim().toLowerCase();
		return emailLower.endsWith("@um.es");
	}

	private void mostrarError(String mensaje) {
		lblError.setText(mensaje);
		if (!txtEmail.getStyleClass().contains(TEXT_FIELD_ERROR)) {
			txtEmail.getStyleClass().add(TEXT_FIELD_ERROR);
		}
	}

	private void limpiarError() {
		lblError.setText("");
		txtEmail.getStyleClass().remove(TEXT_FIELD_ERROR);
		btnEnviar.setDisable(false);
	}
}