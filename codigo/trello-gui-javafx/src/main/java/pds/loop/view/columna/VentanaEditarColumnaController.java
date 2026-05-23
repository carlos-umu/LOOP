package pds.loop.view.columna;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pds.loop.view.client.dto.ColumnaDtoResponse;

public class VentanaEditarColumnaController {

	public static final String RESTRICCION_DEFAULT = "Cualquiera (Sin restricción)";
	/*
	 * PROPIEDADES DEL FXML
	 */
	@FXML
	private Label lblTituloColumna;
	@FXML
	private TextField txtNombre;
	@FXML
	private TextField txtLimiteTareas;
	@FXML
	private Button btnGuardar;
	@FXML
	private Button btnCancelar;
	
	@FXML
	private Button btnBorrar;
	@FXML
	private ComboBox<String> cmbColumnaOrigen;
	/*
	 * PROPIEDADES
	 */
	private Runnable onGuardar;
	private Runnable onBorrar;

	private Map<String, String> mapNombresIds = new HashMap<>();
	private String columnaOrigenFinal;
	private String nombreFinal;
	private int limiteFinal;
	private int posicionFinal;

	/*
	 * METODOS
	 */

	@FXML
	public void initialize() {
		btnGuardar.setOnAction(e -> onGuardar());
		btnCancelar.setOnAction(e -> cerrar());
		btnBorrar.setOnAction(e -> onBorrarAccion());
	}

	public void setColumna(ColumnaDtoResponse columna, List<ColumnaDtoResponse> todasColumnas) {
		lblTituloColumna.setText(columna.getNombre());
		txtNombre.setText(columna.getNombre());
		txtLimiteTareas.setText(String.valueOf(columna.getLimiteTareas()));

		mapNombresIds.clear();
		cmbColumnaOrigen.getItems().clear();
		cmbColumnaOrigen.getItems().add(RESTRICCION_DEFAULT);
		mapNombresIds.put(RESTRICCION_DEFAULT, null);

		for (ColumnaDtoResponse c : todasColumnas) {
			if (!c.getIdColumna().equals(columna.getIdColumna()) && !c.getNombre().equalsIgnoreCase("Finalizadas")) {
				cmbColumnaOrigen.getItems().add(c.getNombre());
				mapNombresIds.put(c.getNombre(), c.getIdColumna());
			}
		}

		if (columna.getColumnaOrigenPermitida() != null) {
			String nombreSelec = todasColumnas.stream().filter(c -> c.getIdColumna().equals(columna.getColumnaOrigenPermitida()))
					.map(ColumnaDtoResponse::getNombre).findFirst().orElse(RESTRICCION_DEFAULT);
			cmbColumnaOrigen.setValue(nombreSelec);
		} else {
			cmbColumnaOrigen.setValue(RESTRICCION_DEFAULT);
		}
	}

	public void setOnGuardar(Runnable callback) {
		this.onGuardar = callback;
	}

	public void setOnBorrar(Runnable callback) {
		this.onBorrar = callback;
	}

	private void onGuardar() {
		String nombre = txtNombre.getText();
		if (nombre == null || nombre.isBlank())
			return;

		try {
			nombreFinal = nombre;
			limiteFinal = Integer.parseInt(txtLimiteTareas.getText().trim());

		} catch (NumberFormatException e) {
			limiteFinal = 0;
		}

		String seleccion = cmbColumnaOrigen.getValue();
		columnaOrigenFinal = mapNombresIds.get(seleccion);

		if (onGuardar != null)
			onGuardar.run();
		cerrar();
	}

	private void cerrar() {
		Stage stage = (Stage) btnCancelar.getScene().getWindow();
		stage.close();
	}

	private void onBorrarAccion() {
		if (onBorrar != null) {
			onBorrar.run();
		}
		cerrar();
	}

	/*
	 * GETTERS && SETTERS
	 */

	public String getNombreFinal() {
		return nombreFinal;
	}

	public int getLimiteFinal() {
		return limiteFinal;
	}

	public int getPosicionFinal() {
		return posicionFinal;
	}

	public String getColumnaOrigenFinal() {
		return columnaOrigenFinal;
	}

}
