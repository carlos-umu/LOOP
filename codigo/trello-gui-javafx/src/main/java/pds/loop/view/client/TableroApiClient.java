package pds.loop.view.client;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import pds.loop.view.client.dto.ColumnaDtoResponse;
import pds.loop.view.client.dto.EtiquetaDtoResponse;
import pds.loop.view.client.dto.TableroDtoResponse;
import pds.loop.view.client.dto.TareaDtoResponse;
import pds.loop.view.exceptions.CrearColumnaException;
import pds.loop.view.exceptions.CrearEtiquetaException;
import pds.loop.view.exceptions.CrearTableroException;
import pds.loop.view.exceptions.CrearTareaException;
import pds.loop.view.exceptions.EditarColumnaException;
import pds.loop.view.exceptions.EditarEtiquetaException;
import pds.loop.view.exceptions.EditarTableroException;
import pds.loop.view.exceptions.EditarTareaException;
import pds.loop.view.exceptions.EliminarColumnaException;
import pds.loop.view.exceptions.EliminarEtiquetaException;
import pds.loop.view.exceptions.EliminarTableroException;
import pds.loop.view.exceptions.EliminarTareaException;
import pds.loop.view.exceptions.ObtenerTableroException;

public class TableroApiClient {

	/*
	 * PROPIEDADES
	 */

	private static final String BASE_URL = "http://localhost:8080";
	public static final String TABLERO = "/tablero";
	public static final String CONTENT_TYPE = "Content-Type";
	public static final String APPLICATION_JSON = "application/json";
	public static final String COLUMNA = "/columna";
	public static final String ETIQUETA = "/etiqueta";
	public static final String USUARIO = "/usuario";
	public static final String BARRA = "/";
	public static final String TAREA = "/tarea";
	public static final String COLUMNA_DEST = "/columnaDest";
	public static final String ESTADO = "/estado";
	public static final String NOMBRE = "nombre";
	private final HttpClient http = HttpClient.newHttpClient();
	private final ObjectMapper json = new ObjectMapper();
	private static final Logger log = LoggerFactory.getLogger(TableroApiClient.class);

	/*
	 * METODOS TABLEROS
	 */

	public TableroDtoResponse obtenerTableroPorId(String tableroId) throws IOException, InterruptedException, ObtenerTableroException {
		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId)).GET()
				.build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al obtener el tablero. " + resp.body();
			log.info(error);
			throw new ObtenerTableroException(error);
		}
		return json.readValue(resp.body(), TableroDtoResponse.class);
	}

	public List<TableroDtoResponse> obtenerTablerosPorUsuario(String email) throws IOException, InterruptedException, ObtenerTableroException {
		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO + USUARIO + BARRA + email)).GET()
				.build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al obtener los tableros del usuario. " + resp.body();
			log.info(error);
			throw new ObtenerTableroException(error);
		}
		return json.readValue(resp.body(), new TypeReference<>() {
		});
	}

	public TableroDtoResponse crearTablero(String nombre, String email, String plantillaYaml) throws IOException, InterruptedException, CrearTableroException {
		Map<String, Object> payload = new HashMap<>();
		payload.put("nombreTablero", nombre);
		payload.put("emailUsuario", email);
		payload.put("nombreFichero", plantillaYaml);

		String body = getString(payload);

		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO))
				.header(CONTENT_TYPE, APPLICATION_JSON).POST(HttpRequest.BodyPublishers.ofString(body)).build();

		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200 && resp.statusCode() != 201) {
			String mensajeError = resp.body();

			if (mensajeError == null || mensajeError.isBlank()) {
				log.info(mensajeError + "es null o vacio");
				mensajeError = "Error desconocido en el servidor";
			}

			log.error("Error del servidor ({}): {}", resp.statusCode(), mensajeError);
			throw new CrearTableroException(mensajeError); // Lanzamos SOLO el mensaje del dominio
		}
		return json.readValue(resp.body(), TableroDtoResponse.class);
	}

	public TableroDtoResponse editarTablero(String tableroId, String nuevoNombre, boolean bloqueado, String email)
			throws IOException, InterruptedException, EditarTableroException {
		Map<String, Object> payload = Map.of("nombreTablero", nuevoNombre, "bloqueadoTablero", bloqueado,
				"emailCreador", email);
		String body = getString(payload);

		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId))
				.header(CONTENT_TYPE, APPLICATION_JSON).PUT(HttpRequest.BodyPublishers.ofString(body)).build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al editar tablero. " + resp.body();
			log.info(error);
			throw new EditarTableroException(error);
		}
		return json.readValue(resp.body(), TableroDtoResponse.class);
	}

	public void eliminarTablero(String tableroId) throws IOException, InterruptedException, EliminarTableroException {
		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId)).DELETE()
				.build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200 && resp.statusCode() != 204) {
			String error = "Error al eliminar tablero. " + resp.body();
			log.info(error);
			throw new EliminarTableroException(error);
		}
	}

	/*
	 * METODOS COLUMNAS
	 */

	public List<ColumnaDtoResponse> obtenerColumnas(String tableroId) throws IOException, InterruptedException, ObtenerTableroException{
		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA))
				.GET().build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al obtener columnas. " + resp.body();
			log.info(error);
			throw new ObtenerTableroException(error);
		}
		return json.readValue(resp.body(), new TypeReference<>() {
		});
	}

	public ColumnaDtoResponse crearColumna(String tableroId, String nombreColumna, int posicion) throws IOException, InterruptedException, CrearColumnaException {
		Map<String, Object> payload = Map.of(NOMBRE, nombreColumna, "posicionHorizontal", posicion, "limiteTareas",
				0);
		String body = getString(payload);

		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA))
				.header(CONTENT_TYPE, APPLICATION_JSON).POST(HttpRequest.BodyPublishers.ofString(body)).build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al crear columna. " + resp.body();
			log.info(error);
			throw new CrearColumnaException(error);
		}
		return json.readValue(resp.body(), ColumnaDtoResponse.class);
	}

	public ColumnaDtoResponse editarColumna(String tableroId, String columnaId, String nuevoNombre,
			int posicionHorizontal, int limiteTareas, String columnaOrigenPermitida) throws IOException, InterruptedException, EditarColumnaException{

		// Usamos HashMap porque columnaOrigenPermitida podría ser null (Map.of no
		// admite nulos)
		Map<String, Object> payload = new HashMap<>();
		payload.put(NOMBRE, nuevoNombre);
		payload.put("posicionHorizontal", posicionHorizontal);
		payload.put("limiteTareas", limiteTareas);
		payload.put("columnaOrigenPermitida", columnaOrigenPermitida);

		String body = getString(payload);

		HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA + BARRA + columnaId))
				.header(CONTENT_TYPE, APPLICATION_JSON).PUT(HttpRequest.BodyPublishers.ofString(body)).build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al editar columna. " + resp.body();
			log.info(error);
			throw new EditarColumnaException(error);
		}
		return json.readValue(resp.body(), ColumnaDtoResponse.class);
	}

	public void eliminarColumna(String tableroId, String columnaId) throws IOException, InterruptedException, EliminarColumnaException{
		HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA + BARRA + columnaId)).DELETE().build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200 && resp.statusCode() != 204) {
			String error = "Error al eliminar columna. " + resp.body();
			log.info(error);
			throw new EliminarColumnaException(error);
		}
	}

	public void moverColumna(String tableroId, String columnaId, int nuevaPosicion) throws IOException, InterruptedException, EditarColumnaException{
		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA
				+ BARRA + columnaId + COLUMNA_DEST + BARRA + nuevaPosicion)).PUT(HttpRequest.BodyPublishers.noBody())
				.build();

		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al mover columna. " + resp.body();
			log.info(error);
			throw new EditarColumnaException(error);
		}
	}

	/*
	 * METODOS TAREAS
	 */
	public List<TareaDtoResponse> obtenerTareas(String tableroId, String columnaId) throws IOException, InterruptedException, ObtenerTableroException{
		HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA + BARRA + columnaId + TAREA)).GET()
				.build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al obtener tareas. " + resp.body();
			log.info(error);
			throw new ObtenerTableroException(error);
		}
		return json.readValue(resp.body(), new TypeReference<>() {
		});
	}

	public TareaDtoResponse crearTarea(String tableroId, String columnaId, String titulo, String descripcion,
			String tipo, String colorFondo) throws IOException, InterruptedException, CrearTareaException {
		TareaDtoResponse nuevaTarea = new TareaDtoResponse();
		nuevaTarea.setTitulo(titulo);
		nuevaTarea.setDescripcion(descripcion);
		nuevaTarea.setPosicionVertical(0);
		nuevaTarea.setTipo((tipo != null && tipo.equalsIgnoreCase("CHECKLIST")) ? "CHECKLIST" : "SIMPLE");
		nuevaTarea.setColorFondo(colorFondo);

		String body = json.writeValueAsString(nuevaTarea);

		HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA + BARRA + columnaId + TAREA))
				.header(CONTENT_TYPE, APPLICATION_JSON).POST(HttpRequest.BodyPublishers.ofString(body)).build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200 && resp.statusCode() != 201) {
			String error = "Error al crear tarea. " + resp.body();
			log.info(error);
			throw new CrearTareaException(error);
		}
		return json.readValue(resp.body(), TareaDtoResponse.class);
	}

	public void editarTarea(String tableroId, String columnaId, String tareaId, TareaDtoResponse tareaActualizada)
			throws IOException, InterruptedException, EditarTareaException {
		String body = json.writeValueAsString(tareaActualizada);

		HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(
						BASE_URL + TABLERO + BARRA + tableroId + COLUMNA + BARRA + columnaId + TAREA + BARRA + tareaId))
				.header(CONTENT_TYPE, APPLICATION_JSON).PUT(HttpRequest.BodyPublishers.ofString(body)).build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al editar tarea. " + resp.body();
			log.info(error);
			throw new EditarTareaException(error);
		}
	}

	public void eliminarTarea(String tableroId, String columnaId, String tareaId) throws IOException, InterruptedException, EliminarTareaException{
		HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(
						BASE_URL + TABLERO + BARRA + tableroId + COLUMNA + BARRA + columnaId + TAREA + BARRA + tareaId))
				.DELETE().build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al eliminar tarea. " + resp.body();
			log.info(error);
			throw new EliminarTareaException(error);
		}
	}

	public void cambiarEstadoTarea(String tableroId, String columnaId, String tareaId, Boolean estado)
			throws IOException, InterruptedException, EditarTareaException {
		HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA + BARRA + columnaId + TAREA + BARRA
						+ tareaId + ESTADO + BARRA + estado))
				.header(CONTENT_TYPE, APPLICATION_JSON).PUT(HttpRequest.BodyPublishers.noBody()).build();

		HttpResponse<Void> resp = http.send(req, HttpResponse.BodyHandlers.discarding());
		if (resp.statusCode() != 200) {
			String error = "Error al cambiar estado. " + resp.body();
			log.info(error);
			throw new EditarTareaException(error);
		}
	}

	public void moverTarea(String tableroId, String idColOrigen, String idColDestino, String idTarea) throws IOException, InterruptedException, EditarTableroException {
		HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA + BARRA + idColOrigen + TAREA + BARRA
						+ idTarea + COLUMNA_DEST + BARRA + idColDestino))
				.PUT(HttpRequest.BodyPublishers.noBody()).build();

		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al mover tarea. " + resp.body();
			log.info(error);
			throw new EditarTableroException(error);
		}
	}

	/*
	 * METODOS ETIQUETAS
	 */
	public void crearEtiqueta(String tableroId, String nombre, String colorHex) throws IOException, InterruptedException, CrearEtiquetaException {
		Map<String, Object> payload = Map.of(NOMBRE, nombre, "color", colorHex);
		String body = getString(payload);

		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + ETIQUETA))
				.header(CONTENT_TYPE, APPLICATION_JSON).POST(HttpRequest.BodyPublishers.ofString(body)).build();

		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al crear etiqueta. " + resp.body();
			log.info(error);
			throw new CrearEtiquetaException(error);
		}
	}

	public List<EtiquetaDtoResponse> obtenerEtiquetas(String tableroId) throws IOException, InterruptedException, ObtenerTableroException {
		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + ETIQUETA))
				.GET().build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al obtener etiquetas. " + resp.body();
			log.info(error);
			throw new ObtenerTableroException(error);
		}
		return json.readValue(resp.body(), new TypeReference<>() {
		});
	}

	public void editarEtiqueta(String tableroId, String idEtiqueta, String nombre, String colorHex) throws IOException, InterruptedException, EditarEtiquetaException {
		Map<String, Object> payload = Map.of("idEtiqueta", idEtiqueta, NOMBRE, nombre, "color", colorHex);
		String body = getString(payload);

		HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + ETIQUETA + BARRA + idEtiqueta))
				.header(CONTENT_TYPE, APPLICATION_JSON).PUT(HttpRequest.BodyPublishers.ofString(body)).build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al editar etiqueta. " + resp.body();
			log.info(error);
			throw new EditarEtiquetaException(error);
		}
	}

	private String getString(Map<String, Object> payload) throws JsonProcessingException {
		return json.writeValueAsString(payload);
	}

	public void eliminarEtiqueta(String tableroId, String idEtiqueta) throws IOException, InterruptedException, EliminarEtiquetaException {
		HttpRequest req = HttpRequest.newBuilder()
				.uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + ETIQUETA + BARRA + idEtiqueta)).DELETE()
				.build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200 && resp.statusCode() != 204) {
			String error = "Error al eliminar etiqueta. " + resp.body();
			log.info(error);
			throw new EliminarEtiquetaException(error);
		}
	}

	/*
	 * MÉTODOS ETIQUETAS-TAREAS
	 */

	public List<EtiquetaDtoResponse> obtenerEtiquetasDeTarea(String tableroId, String columnaId, String tareaId)
			throws IOException, InterruptedException, ObtenerTableroException {
		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA
				+ BARRA + columnaId + TAREA + BARRA + tareaId + ETIQUETA)).GET().build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al obtener etiquetas de tarea. " + resp.body();
			log.info(error);
			throw new ObtenerTableroException(error);
		}
		return json.readValue(resp.body(), new TypeReference<>() {
		});
	}

	public void asignarEtiquetaATarea(String tableroId, String columnaId, String tareaId, String idEtiqueta)
			throws IOException, InterruptedException, EditarTareaException {
		HttpRequest req = HttpRequest
				.newBuilder().uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA + BARRA + columnaId
						+ TAREA + BARRA + tareaId + ETIQUETA + BARRA + idEtiqueta))
				.POST(HttpRequest.BodyPublishers.noBody()).build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200) {
			String error = "Error al asignar etiqueta. " + resp.body();
			log.info(error);
			throw new EditarTareaException(error);
		}
	}

	public void quitarEtiquetaDeTarea(String tableroId, String columnaId, String tareaId, String idEtiqueta)
			throws IOException, InterruptedException, EditarTareaException {
		HttpRequest req = HttpRequest.newBuilder().uri(URI.create(BASE_URL + TABLERO + BARRA + tableroId + COLUMNA
				+ BARRA + columnaId + TAREA + BARRA + tareaId + ETIQUETA + BARRA + idEtiqueta)).DELETE().build();
		HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());

		if (resp.statusCode() != 200 && resp.statusCode() != 204) {
			String error = "Error al quitar etiqueta de tarea. " + resp.body();
			log.info(error);
			throw new EditarTareaException(error);
		}
	}
}
