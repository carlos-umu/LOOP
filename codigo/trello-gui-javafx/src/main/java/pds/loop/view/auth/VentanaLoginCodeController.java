package pds.loop.view.auth;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pds.loop.view.SceneManager;
import pds.loop.view.client.dto.UsuarioDtoResponse;

public class VentanaLoginCodeController {
	private static final Logger log = LoggerFactory.getLogger(VentanaLoginCodeController.class);
	public static final String MSJ_REENVIAR_CODIGO = "¿No recibiste el código? Reenviar";

	/*
	 * PROPIEDADES
	 */

	@FXML
	private Label lblInfoEmail;

	@FXML
	private PasswordField txtCodigo;

	@FXML
	private Button btnVerificar;

	@FXML
	private Hyperlink linkReenviar;

	@FXML
	private Label lblError;

	private final HttpClient httpClient = HttpClient.newHttpClient();

	private String emailUsuario;

	@FXML
	public void initialize() {
		if (lblError != null) {
			lblError.setText("");
		}
	}

	/*
	 * METODOS
	 */
	public void setEmailInfo(String email) {
		this.emailUsuario = email;
		lblInfoEmail.setText("Introduce el código enviado a: " + email);
	}

	@FXML
	private void handleVerificar() {
		String codigo = txtCodigo.getText();
		limpiarError();

		if (codigo == null || codigo.length() != 6) {
			mostrarError("El código debe tener exactamente 6 dígitos.");
			return;
		}

		btnVerificar.setDisable(true);
		txtCodigo.setDisable(true);

		String jsonBody = String.format("{\"email\": \"%s\", \"codigo\": \"%s\"}", emailUsuario, codigo);

		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("http://localhost:8080/usuarios/verificar-codigo"))
				.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build();

		httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
			Platform.runLater(() -> procesarRespuestaVerificacion(response));
		}).exceptionally(ex -> {
			Platform.runLater(() -> {
				mostrarError("Error de conexión con el servidor");
				desbloquearInterfaz();
			});
			return null;
		});
	}

	private void procesarRespuestaVerificacion(HttpResponse<String> response) {
		int statusCode = response.statusCode();

		switch (statusCode) {
			case 200 -> {
				VentanaLoginCodeController.log.info("✅ Código correcto. Iniciando sesión...");

				String jsonRespuesta = response.body();

				UsuarioDtoResponse usuario = parsearUsuarioDesdeJson(jsonRespuesta);

				SceneManager.getInstance().setUsuarioActual(usuario);

				SceneManager.getInstance().showVentanaSelectableTablero();

			}
			case 401 -> {
				mostrarError("Código incorrecto o caducado.");
				desbloquearInterfaz();
			}
			default -> {
				mostrarError("Error inesperado en el servidor (" + statusCode + ")");
				desbloquearInterfaz();
			}
		}
	}

	private UsuarioDtoResponse parsearUsuarioDesdeJson(String json) {
		String j = json.replace(" ", "");

		String id = extraerValor(j, "idUsuario");
		String nombre = extraerValor(j, "nombre");
		String email = extraerValor(j, "email");

		return new UsuarioDtoResponse(id, email, nombre);
	}

	private String extraerValor(String json, String campo) {
		String clave = "\"" + campo + "\":\"";
		int inicio = json.indexOf(clave);
		if (inicio == -1)
			return "Desconocido";

		inicio += clave.length();
		int fin = json.indexOf("\"", inicio);
		return json.substring(inicio, fin);
	}

	@FXML
	private void handleReenviar() {
		linkReenviar.setDisable(true);
		linkReenviar.setText("Enviando nuevo código...");

		String jsonBody = String.format("{\"email\": \"%s\"}", emailUsuario);
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("http://localhost:8080/usuarios/solicitar-codigo"))
				.header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build();

		httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
			Platform.runLater(() -> {
				if (response.statusCode() == 200) {
					mostrarInfo();
					iniciarCuentaAtrasReenvio();
				} else {
					mostrarError("Error al reenviar el código.");
					linkReenviar.setDisable(false);
					linkReenviar.setText(MSJ_REENVIAR_CODIGO);
				}
			});
		}).exceptionally(ex -> {
			Platform.runLater(() -> {
				mostrarError("Error de red al reenviar.");
				linkReenviar.setDisable(false);
				linkReenviar.setText(MSJ_REENVIAR_CODIGO);
			});
			return null;
		});
	}

	private void iniciarCuentaAtrasReenvio() {
		PauseTransition pausa = new PauseTransition(Duration.seconds(6));
		pausa.setOnFinished(event -> {
			linkReenviar.setDisable(false);
			linkReenviar.setText(MSJ_REENVIAR_CODIGO);
			if (lblError.getText().contains("reenviado")) {
				limpiarError();
			}
		});
		pausa.play();
	}

	private void desbloquearInterfaz() {
		btnVerificar.setDisable(false);
		txtCodigo.setDisable(false);
	}

	private void mostrarInfo() {
		lblError.setText("Se ha reenviado el código a tu correo.");
		lblError.getStyleClass().remove("check-danger");
		lblError.getStyleClass().add("check-success"); // Clase para mensajes positivos
	}

	private void mostrarError(String mensaje) {
		lblError.setText(mensaje);
		lblError.getStyleClass().remove("check-success");
		lblError.getStyleClass().add("check-danger");
	}

	private void limpiarError() {
		lblError.setText("");
		txtCodigo.getStyleClass().remove("text-field-error");
	}
}