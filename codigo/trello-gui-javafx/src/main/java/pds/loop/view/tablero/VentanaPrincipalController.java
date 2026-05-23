package pds.loop.view.tablero;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import pds.loop.view.SceneManager;
import pds.loop.view.client.TableroApiClient;
import pds.loop.view.client.dto.ColumnaDtoResponse;
import pds.loop.view.client.dto.EtiquetaDtoResponse;
import pds.loop.view.client.dto.ItemChecklistDtoResponse;
import pds.loop.view.client.dto.TableroDtoResponse;
import pds.loop.view.client.dto.TareaDtoResponse;
import pds.loop.view.columna.VentanaCrearColumnaController;
import pds.loop.view.columna.VentanaEditarColumnaController;
import pds.loop.view.etiqueta.VentanaEditarEtiquetaController;
import pds.loop.view.etiqueta.VentanaGestionarEtiquetasController;
import pds.loop.view.exceptions.CrearColumnaException;
import pds.loop.view.exceptions.CrearEtiquetaException;
import pds.loop.view.exceptions.CrearTareaException;
import pds.loop.view.exceptions.EditarColumnaException;
import pds.loop.view.exceptions.EditarEtiquetaException;
import pds.loop.view.exceptions.EditarTableroException;
import pds.loop.view.exceptions.EditarTareaException;
import pds.loop.view.exceptions.EliminarColumnaException;
import pds.loop.view.exceptions.EliminarEtiquetaException;
import pds.loop.view.exceptions.EliminarTableroException;
import pds.loop.view.exceptions.ObtenerTableroException;
import pds.loop.view.tablero.menu.MenuSuperiorBuilder;
import pds.loop.view.tarea.VentanaEditarTareaController;

/*
 * CONTROLADOR DE LA VENTANA PRINCIPAL
 * Muestra un tablero concreto con sus columnas y tareas.
 * La navegación entre tableros se hace desde VentanaSelectableTablero.
 */
public class VentanaPrincipalController {

	public static final String FX_BACKGROUND_COLOR_TRANSPARENT_FX_CURSOR_HAND = "-fx-background-color: transparent; -fx-cursor: hand;";
	public static final String ACCION_DENEGADA = "Acción denegada";
	private static final Logger log = LoggerFactory.getLogger(VentanaPrincipalController.class);
	public static final String CHECKLIST = "CHECKLIST";
	public static final String TAREA_SIMPLE = "TAREA_SIMPLE";
	public static final String FINALIZADAS = "Finalizadas";
	private final ExecutorService executor = Executors.newCachedThreadPool();
	/*
	 * CONFIGURACIÓN DE ICONOS
	 */
	private static final String ICONO_EDITAR_COLUMNA = "/pds/loop/images/boligrafo2.png";
	private static final String ICONO_EDITAR_TAREA = "/pds/loop/images/boligrafo2.png";
	private static final String ICONO_ETIQUETA = "/pds/loop/images/etiqueta2.png";
	private static final String ICONO_HOME = "/pds/loop/images/home3.png";
	private static final  String ICONO_EDITAR_TABLERO = "/pds/loop/images/boligrafo3.png";

	/*
	 * PROPIEDADES FXML
	 */
	@FXML
	private BorderPane rootPane;
	@FXML
	private Label lblAvatarInicial;
	@FXML
	private Button btnHome;
	@FXML
	private Label lblNombreTablero;
	@FXML
	private Label lblPropietario;
	@FXML
	private HBox boardContainer;
	@FXML
	private TextArea logArea;
	@FXML
	private Label lblStatusUsuario;

	@FXML
	private VBox dragCardNuevaTarea;
	@FXML
	private TextField txtNuevaTareaTitulo;
	@FXML
	private TextArea txtNuevaTareaDesc;
	@FXML
	private ComboBox<String> cmbNuevaTareaTipo;
	@FXML
	private ColorPicker cpNuevaTareaColor;
	@FXML
	private Button btnEditarTablero;
	@FXML
	private Button btnAjustes;
	@FXML
	private StackPane avatarContainer;
	@FXML
	private TextField txtNuevaEtiquetaNombre;
	@FXML
	private ColorPicker cpNuevaEtiquetaColor;
	@FXML
	private VBox filterContainer;

	/*
	 * PROPIEDADES
	 */
	private final TableroApiClient api = new TableroApiClient();
	private String tableroIdActual;
	private String tableroLogueadoId = null;
	private List<ColumnaDtoResponse> columnasActuales;
	private Set<String> filtrosActivos = new HashSet<>();

	// -------------------------------------------------------------------------
	// INICIALIZACIÓN
	// -------------------------------------------------------------------------

	@FXML
	public void initialize() {
		// JavaFX llama a esto al cargar el FXML
		btnHome.setOnAction(e -> SceneManager.getInstance().showVentanaSelectableTablero());
		btnEditarTablero.setOnAction(e -> onEditarTablero());

		MenuSuperiorBuilder menuBuilder = new MenuSuperiorBuilder(btnAjustes, avatarContainer, rootPane, this::log);
		menuBuilder.inicializar();

		// Asignar iconos de la barra superior dinámicamente
		asignarIcono(btnHome, ICONO_HOME, 22, 22);
		asignarIcono(btnEditarTablero, ICONO_EDITAR_TABLERO, 34, 29);

		// logica de arrastrar tarea

		dragCardNuevaTarea.setOnDragDetected(event -> {
			String titulo = txtNuevaTareaTitulo.getText();
			if (titulo == null || titulo.isBlank())
				return;

			Dragboard db = dragCardNuevaTarea.startDragAndDrop(TransferMode.COPY);
			ClipboardContent content = new ClipboardContent();

			String desc = txtNuevaTareaDesc.getText() != null ? txtNuevaTareaDesc.getText() : "";

			String tipoSeleccionado = cmbNuevaTareaTipo.getValue();
			String tipoParaApi;
			if ("Checklist".equalsIgnoreCase(tipoSeleccionado)) {
				tipoParaApi = CHECKLIST;
			} else {
				tipoParaApi = TAREA_SIMPLE;
			}

			String colorHex = "null";
			if (cpNuevaTareaColor.getValue() != null) {
				colorHex = "#" + cpNuevaTareaColor.getValue().toString().substring(2, 8);
			}

			content.putString("NUEVA_TAREA:::" + titulo + ":::" + desc + ":::" + tipoParaApi + ":::" + colorHex);
			db.setContent(content);

			event.consume();
		});
	}

	public void setTableroActual(String tableroId) {
		this.tableroIdActual = tableroId;
		if (tableroId != null)
			cargarTablero(tableroId);
	}

	public void setUsuario(String email) {
		if (email != null && !email.isBlank()) {
			lblAvatarInicial.setText(email.substring(0, 1).toUpperCase());
			lblStatusUsuario.setText(email);
		}
	}

	// -------------------------------------------------------------------------
	// ACCIONES DE BOTONES
	private void onEditarTablero() {
		if (tableroIdActual == null)
			return;

		enHilo(() -> {
			try {
				// 1. Buscamos los datos en segundo plano
				TableroDtoResponse tablero = api.obtenerTableroPorId(tableroIdActual);
				// 2. Volvemos al hilo de JavaFX para abrir la ventana
				Platform.runLater(() -> {

					SceneManager.getInstance().abrirPopup("/pds/loop/view/tablero/VentanaEditarTablero.fxml",
							"Editar tablero", (VentanaEditarTableroController ctrl) -> {

								// Le pasamos los datos del tablero
								ctrl.setTablero(tablero);

								// Acción al GUARDAR
								ctrl.setOnGuardar(() -> enHilo(() -> {
									try {
										api.editarTablero(tableroIdActual, ctrl.getNombreFinal(),
												ctrl.isBloqueadoFinal(), tablero.getEmailCreador());
										Platform.runLater(() -> {
											log("[OK] Tablero actualizado: " + ctrl.getNombreFinal() + (ctrl.isBloqueadoFinal() ? " (Bloqueado)" : " (Desbloqueado)"));
											cargarTablero(tableroIdActual);
										});
									} catch (EditarTableroException ex) {
										Platform.runLater(
												() -> log("[ERROR] No se pudo guardar el tablero: " + ex.getMessage()));
									} catch (InterruptedException ex) {
										manejarInterrupcion(ex);
									} catch (Exception ex) {
										Platform.runLater(
												() -> log("[ERROR] Error desconocido. No se pudo editar el tablero."));
									}
								}));

								// Acción al ELIMINAR
								ctrl.setOnEliminar(() -> enHilo(() -> {
									try {
										api.eliminarTablero(tableroIdActual);
										Platform.runLater(() -> {
											log("[OK] Tablero eliminado.");
											SceneManager.getInstance().showVentanaSelectableTablero();
										});
									} catch (EliminarTableroException ex) {
										Platform.runLater(() -> log(
												"[ERROR] No se pudo eliminar el tablero: " + ex.getMessage()));
									} catch (InterruptedException ex) {
										manejarInterrupcion(ex);
									} catch (Exception ex) {
										Platform.runLater(() -> log(
												"[ERROR] Error desconocido. No se pudo eliminar el tablero."));
									}
								}));
							});

				});
			} catch (ObtenerTableroException ex) {
				Platform.runLater(() -> log("[ERROR] No se pudo cargar el tablero: " + ex.getMessage()));
			} catch (InterruptedException ex) {
				manejarInterrupcion(ex);
			} catch (Exception ex) {
				Platform.runLater(() -> log("[ERROR] Error desconocido. No se pudo cargar el tablero."));
			}
		});
	}

	private void onEliminarColumna(String tableroId, String columnaId) {
		// Pedir confirmacion antes de borrar
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		alert.setTitle("Eliminar Columna");
		alert.setHeaderText(null);
		alert.setContentText("¿Estás seguro de que quieres eliminar esta columna y todas sus tareas?");

		alert.showAndWait().ifPresent(response -> {
			if (response == ButtonType.OK) {
				// Ejecutamos en hilo secundario para no congelar la UI
				enHilo(() -> {
					try {
						api.eliminarColumna(tableroId, columnaId);
						Platform.runLater(() -> {
							log("[OK] Columna eliminada.");
							// Recargamos el tablero
							cargarTablero(tableroId);
						});
					} catch (EliminarColumnaException ex) {
						Platform.runLater(() -> log("[ERROR] No se pudo eliminar la columna: " + ex.getMessage()));
					} catch (InterruptedException ex) {
						manejarInterrupcion(ex);
					} catch (Exception ex) {
						Platform.runLater(() -> log("[ERROR] Error desconocido. No se pudo eliminar la columna."));
					}
				});
			}
		});
	}

	private void onEditarColumna(String tableroId, ColumnaDtoResponse columna) {
		SceneManager.getInstance().abrirPopup("/pds/loop/view/columna/VentanaEditarColumna.fxml", "Editar lista",
				(VentanaEditarColumnaController ctrl) -> {

					// Le pasamos los datos iniciales al controlador
					ctrl.setColumna(columna, columnasActuales);

					// Acción al GUARDAR
					ctrl.setOnGuardar(() -> enHilo(() -> {
						try {
							api.editarColumna(tableroId, columna.getIdColumna(), ctrl.getNombreFinal(),
									ctrl.getPosicionFinal(), ctrl.getLimiteFinal(), ctrl.getColumnaOrigenFinal());

							Platform.runLater(() -> {
								log("[OK] Columna editada: " + ctrl.getNombreFinal());
								cargarTablero(tableroId);
							});
						} catch (EditarColumnaException ex) {
							Platform.runLater(() -> log("[ERROR] No se pudo editar la columna: " + ex.getMessage()));
						} catch (InterruptedException ex) {
							manejarInterrupcion(ex);
						} catch (Exception ex) {
							Platform.runLater(() -> log("[ERROR] Error desconocido. No se pudo editar la columna."));
						}
					}));

					// Acción al BORRAR
					// Como ya tienes un método onEliminarColumna que maneja el hilo y el log,
					// solo tenemos que llamarlo directamente.
					ctrl.setOnBorrar(() -> onEliminarColumna(tableroId, columna.getIdColumna()));
				});
	}

	private void onEditarTarea(String tableroId, String columnaId, TareaDtoResponse tarea) {
		// Decidimos qué FXML cargar en base al tipo (con un ternario queda más limpio)
		String rutaFxml = CHECKLIST.equalsIgnoreCase(tarea.getTipo()) ? "/pds/loop/view/tarea/VentanaEditarChecklist.fxml"
				: "/pds/loop/view/tarea/VentanaEditarTareaSimple.fxml";

		// Abrimos el popup inyectando los datos al controlador unificado
		SceneManager.getInstance().abrirPopup(rutaFxml, "Editar Tarea", (VentanaEditarTareaController ctrl) -> {
			// Pasamos los datos y el callback para refrescar el tablero al terminar
			ctrl.setDatos(tableroId, columnaId, tarea.clonar(),
					mensajeLog -> Platform.runLater(() -> {
					    if (mensajeLog != null && !mensajeLog.isBlank()) log(mensajeLog);
					    cargarTablero(tableroId);
					}));
		});
	}

	private void onGestionarEtiquetas(String tableroId, String columnaId, TareaDtoResponse tarea) {
		SceneManager.getInstance().abrirPopup("/pds/loop/view/etiqueta/VentanaGestionarEtiquetas.fxml",
				"Gestionar Etiquetas", (VentanaGestionarEtiquetasController ctrl) -> {
					// Le pasamos los datos y la acción de refresco al cerrar/modificar
					ctrl.setDatos(tableroId, columnaId, tarea, mensajeLog -> Platform.runLater(() -> {
					    if (mensajeLog != null && !mensajeLog.isBlank()) log(mensajeLog);
					    cargarTablero(tableroId);
					}));
				});
	}

	private void onMoverTarea(String tableroId, String idColOrigen, String idColDestino, String idTarea,
			String tituloTarea, String nombreColDestino) {
		enHilo(() -> {
			try {
				api.moverTarea(tableroId, idColOrigen, idColDestino, idTarea);

				Platform.runLater(() -> {
					log("[OK] La tarea '" + tituloTarea + "' se ha movido a '" + nombreColDestino + "'");
					cargarTablero(tableroId);
				});
			} catch (EditarTableroException ex) {
				Platform.runLater(() -> {
					log("[WARN] No se pudo mover la tarea: " + ex.getMessage());
					cargarTablero(tableroId);
				});
			} catch (InterruptedException ex) {
				manejarInterrupcion(ex);
			} catch (Exception ex) {
				Platform.runLater(() -> log("[ERROR] Error desconocido. No se pudo mover la tarea."));
			}
		});
	}

	private void onCrearTareaDrag(String tableroId, String columnaId, String titulo, String desc, String tipo,
			String color) {
		enHilo(() -> {
			try {
				api.crearTarea(tableroId, columnaId, titulo, desc, tipo, color);
				Platform.runLater(() -> {
					log("[OK] Nueva tarea añadida: " + titulo);
					// Para que no se qeuden los campos manchados
					txtNuevaTareaTitulo.clear();
					txtNuevaTareaDesc.clear();
					cargarTablero(tableroId);

				});
			} catch (CrearTareaException ex) {
				Platform.runLater(() -> log("[WARN] No se pudo añadir la tarea: " + ex.getMessage()));
			} catch (InterruptedException ex) {
				manejarInterrupcion(ex);
			} catch (Exception ex) {
				Platform.runLater(() -> log("[ERROR] Error desconocido. No se pudo añadir la tarea."));
			}
		});
	}

	@FXML
	private void onCrearEtiqueta() {
		if (tableroIdActual == null || tableroIdActual.isEmpty()) {
			log("[ERROR] No hay tablero seleccionado para crear la etiqueta.");
			return;
		}

		String nombre = txtNuevaEtiquetaNombre.getText();
		if (nombre == null || nombre.isBlank()) {
			log("[WARN] El nombre de la etiqueta no puede estar vacío.");
			return;
		}

		// Convertir Color de JavaFX a Hexadecimal String
		javafx.scene.paint.Color fxColor = cpNuevaEtiquetaColor.getValue();
		String hexColor = String.format("#%02X%02X%02X", (int) (fxColor.getRed() * 255),
				(int) (fxColor.getGreen() * 255), (int) (fxColor.getBlue() * 255));

		enHilo(() -> {
			try {
				api.crearEtiqueta(tableroIdActual, nombre, hexColor);
				Platform.runLater(() -> {
					log("[OK] Nueva etiqueta añadida: " + nombre);
					txtNuevaEtiquetaNombre.clear();
					cargarTablero(tableroIdActual);
				});
			} catch (CrearEtiquetaException ex) {
				Platform.runLater(() -> {
					// Escribimos en el log el error real del backend
					log("[ERROR] No se pudo crear la etiqueta: " + ex.getMessage());
				});
			} catch (InterruptedException ex) {
				manejarInterrupcion(ex);
			} catch (Exception ex) {
				Platform.runLater(() ->
					log("[ERROR] Error desconocido al crear etiqueta.")
				);
			}
		});
	}

	private void onEditarEtiqueta(String tableroId, EtiquetaDtoResponse etiqueta) {
		SceneManager.getInstance().abrirPopup("/pds/loop/view/etiqueta/VentanaEditarEtiqueta.fxml", "Editar Etiqueta",
				(VentanaEditarEtiquetaController ctrl) -> {

					// Inyectamos los datos iniciales de la etiqueta
					ctrl.setEtiqueta(etiqueta);

					// Acción al GUARDAR
					ctrl.setOnGuardar(() -> enHilo(() -> {
						try {
							api.editarEtiqueta(tableroId, etiqueta.getIdEtiqueta(), ctrl.getNombreFinal(),
									ctrl.getColorFinal());
							Platform.runLater(() -> {
								log("[OK] Etiqueta editada: " + ctrl.getNombreFinal());
								cargarTablero(tableroId);
							});
						} catch (EditarEtiquetaException ex) {
							Platform.runLater(() -> log("[ERROR] No se pudo editar la etiqueta: " + ex.getMessage()));

						} catch (InterruptedException ex) {
							manejarInterrupcion(ex);
						} catch (Exception ex) {
							Platform.runLater(() -> log("[ERROR] Error desconocido. No se pudo editar la etiqueta."));
						}
					}));

					// Acción al BORRAR
					ctrl.setOnBorrar(() -> enHilo(() -> {
						try {
							api.eliminarEtiqueta(tableroId, etiqueta.getIdEtiqueta());
							Platform.runLater(() -> {
								log("[OK] Etiqueta eliminada.");
								cargarTablero(tableroId);
							});
						} catch (EliminarEtiquetaException ex) {
							Platform.runLater(() -> log("[ERROR] No se pudo eliminar la etiqueta: " + ex.getMessage()));
						} catch (InterruptedException ex) {
							manejarInterrupcion(ex);
						} catch (Exception ex) {
							Platform.runLater(() -> log("[ERROR] Error desconocido. No se pudo eliminar la etiqueta."));
						}
					}));
				});
	}

	// -------------------------------------------------------------------------
	// CARGA DE DATOS
	// -------------------------------------------------------------------------

	private void cargarTablero(String tableroId) {
		this.tableroIdActual = tableroId;
		// Hacer tod0 en un hilo separado para no congelar la UI
		enHilo(() -> {
			try {
				TableroDtoResponse tablero = api.obtenerTableroPorId(tableroId);

				// Columnas de ese tablero
				List<ColumnaDtoResponse> columnas = api.obtenerColumnas(tableroId);

				VentanaPrincipalController.log.info("--- COLUMNAS RECIBIDAS DEL GET ---");
				columnas.forEach(c -> log.info("{} -> Posición: {}", c.getNombre(), c.getPosicionHorizontal()));

				this.columnasActuales = columnas;

				// Etiquetas del tablero
				List<EtiquetaDtoResponse> etiquetas = api.obtenerEtiquetas(tableroId);

				// Volver al hilo de JavaFX para tocar la UI
				Platform.runLater(() -> {
					boolean isBloqueado = tablero.isBloqueadoTablero();

					if (isBloqueado) {
						lblNombreTablero.setText(tablero.getNombreTablero() + " 🔒");
					} else {
						lblNombreTablero.setText(tablero.getNombreTablero());
					}
					lblPropietario.setText(tablero.getEmailCreador());

					dragCardNuevaTarea.setVisible(!isBloqueado);
					dragCardNuevaTarea.setManaged(!isBloqueado);

					boardContainer.getChildren().clear();
					filterContainer.getChildren().clear();

					// Separamos finalizadas del resto
					List<ColumnaDtoResponse> normales = columnas.stream().filter(c -> !c.getNombre().equals(FINALIZADAS))
							.sorted((a, b) -> Integer.compare(a.getPosicionHorizontal(), b.getPosicionHorizontal())).toList();

					ColumnaDtoResponse finalizadas = columnas.stream().filter(c -> c.getNombre().equals(FINALIZADAS))
							.findFirst().orElse(null);

					// Primero las columnas normales
					normales.forEach(col -> boardContainer.getChildren().add(crearColumnaUI(tableroId, col)));

					// Luego el +
					if (!isBloqueado) {
						boardContainer.getChildren().add(crearBotonAnadirLista(normales.size()));
					}

					// Ultimo finalizadas
					if (finalizadas != null) {
						boardContainer.getChildren().add(crearColumnaUI(tableroId, finalizadas));
					}

					// Cargar etiquetas en el panel de filtros
					if (etiquetas != null) {
						etiquetas.forEach(eti -> {
							HBox row = new HBox();
							row.setSpacing(8);
							row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

							CheckBox chk = new CheckBox(eti.getNombre());
							chk.getStyleClass().add("filter-check");
							javafx.scene.shape.Circle circle = new javafx.scene.shape.Circle(6);
							circle.setStyle("-fx-fill: " + eti.getColor() + ";");
							chk.setGraphic(circle);

							// Lógica de Filtros
							chk.setSelected(filtrosActivos.contains(eti.getIdEtiqueta()));
							chk.setOnAction(e -> {
								if (chk.isSelected()) {
									filtrosActivos.add(eti.getIdEtiqueta());
									log("[INFO] Filtro activado por etiqueta: " + eti.getNombre());
								} else {
									filtrosActivos.remove(eti.getIdEtiqueta());
									log("[INFO] Filtro desactivado por etiqueta: " + eti.getNombre());
								}
								aplicarFiltros();
							});

							HBox.setHgrow(chk, javafx.scene.layout.Priority.ALWAYS);
							chk.setMaxWidth(Double.MAX_VALUE);

							Button btnEdit = new Button();
							try {
								Image iconLapiz = new Image(Objects.requireNonNull(getClass().getResourceAsStream(ICONO_EDITAR_COLUMNA)));
								ImageView imgLapiz = new ImageView(iconLapiz);
								imgLapiz.setFitHeight(12);
								imgLapiz.setFitWidth(12);
								btnEdit.setGraphic(imgLapiz);
							} catch (Exception e) {
								btnEdit.setText("✏");
							}
							btnEdit.setStyle(FX_BACKGROUND_COLOR_TRANSPARENT_FX_CURSOR_HAND);
							btnEdit.setOnAction(e -> onEditarEtiqueta(tableroId, eti));

							row.getChildren().addAll(chk, btnEdit);
							filterContainer.getChildren().add(row);
						});
					}

					if (!tableroId.equals(tableroLogueadoId)) {// Asi evitamos sobrecargar el log al recargar el mismo
																// tablero
						log("[INFO] Tablero cargado: " + tablero.getNombreTablero());
						tableroLogueadoId = tableroId;
					}
				});
			} catch (ObtenerTableroException ex) {
				Platform.runLater(() -> log("[ERROR] No se pudo cargar el tablero: " + ex.getMessage()));
			} catch (InterruptedException ex) {
				manejarInterrupcion(ex);
			} catch (Exception ex) {
				Platform.runLater(() -> log("[ERROR] Error desconocido. No se pudo cargar el tablero."));
			}
		});
	}

	// -------------------------------------------------------------------------
	// CONSTRUCCIÓN DE UI DINÁMICA
	// -------------------------------------------------------------------------

	private VBox crearColumnaUI(String tableroId, ColumnaDtoResponse columna) {
		// Construye el bloque visual de una columna y carga sus tareas
		VBox vbox = new VBox();
		vbox.setPrefWidth(280);
		vbox.setSpacing(0);
		vbox.getStyleClass().add("lista-card");

		// Guardamos el ID de la columna en el nodo visual IMPORTANTE PARA DESEMPATES
		vbox.setUserData(columna.getIdColumna());

		HBox header = new HBox();
		header.setSpacing(8);
		header.getStyleClass().add("lista-header");

		Label lblNombre = new Label(columna.getNombre());
		lblNombre.getStyleClass().add("titulo-lista-editable");
		lblNombre.setMaxWidth(Double.MAX_VALUE);
		HBox.setHgrow(lblNombre, javafx.scene.layout.Priority.ALWAYS);
		header.getChildren().add(lblNombre);

		try {
			if (columna.getLimiteTareas() > 0) {
				Label lblLimite = new Label("Límite: " + columna.getLimiteTareas());
				lblLimite.getStyleClass().add("lista-count");
				header.getChildren().add(lblLimite);
			}
		} catch (Exception e) {
			log.error(e.getMessage());
		}

		VBox tareasBox = new VBox();
		tareasBox.setSpacing(8);
		tareasBox.setPadding(new Insets(10));

		// Bloque de botones papelera y lapiz
		if (!columna.getNombre().equalsIgnoreCase(FINALIZADAS)) {

			Button btnEditarCol = new Button();
			try {
				Image iconLapiz = new Image(Objects.requireNonNull(getClass().getResourceAsStream(ICONO_EDITAR_COLUMNA)));
				ImageView imgLapiz = new ImageView(iconLapiz);
				imgLapiz.setFitHeight(20);
				imgLapiz.setFitWidth(20);
				btnEditarCol.setGraphic(imgLapiz);
			} catch (Exception e) {
				btnEditarCol.setText("✏"); // caso de que la imagen no cargue
			}
			btnEditarCol.setStyle(FX_BACKGROUND_COLOR_TRANSPARENT_FX_CURSOR_HAND);
			btnEditarCol.setOnAction(e -> onEditarColumna(tableroId, columna));

			// Añadimos botones al HBox de la cabecera OJO SE OLVIDA DE NORMAL
			header.getChildren().addAll(btnEditarCol);

			// Cursor arrastable
			header.setStyle("-fx-cursor: move;");

			header.setOnDragDetected(event -> {
				Dragboard db = header.startDragAndDrop(TransferMode.MOVE);
				ClipboardContent content = new ClipboardContent();
				content.putString("COLUMNA:::" + columna.getIdColumna() + ":::" + columna.getPosicionHorizontal() + ":::"
						+ columna.getNombre() + ":::" + columna.getLimiteTareas());
				db.setContent(content);
				event.consume();
			});
		}
		vbox.getChildren().addAll(header, tareasBox);

		enHilo(() -> {
			try {
				List<TareaDtoResponse> tareas = api.obtenerTareas(tableroId, columna.getIdColumna());
				Platform.runLater(() -> tareas.stream()
						.sorted((a, b) -> Integer.compare(a.getPosicionVertical(), b.getPosicionVertical())).forEach(t -> {
							VBox card = crearTareaUI(columna.getIdColumna(), t);
							boolean mostrar = filtrosActivos.isEmpty() || tareaTieneAlgunaEtiquetaFiltro(t);
							card.setVisible(mostrar);
							card.setManaged(mostrar);
							tareasBox.getChildren().add(card);
						}));
			} catch (EditarTareaException e) {
				Platform.runLater(() -> log("[ERROR] No se pudieron cargar las tareas: " + e.getMessage()));
			} catch (InterruptedException ex) {
				manejarInterrupcion(ex);
			} catch (Exception ex) {
				Platform.runLater(() -> log("[ERROR] Error desconocido. No se pudieron cargar las tareas."));
			}
		});

		// DRAG AND DROP
		// SOBREVOLAR
		vbox.setOnDragOver(event -> {
			if (event.getGestureSource() != vbox && event.getDragboard().hasString()) {
				event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
			}
			event.consume();
		});

		// SOLTAR TAREA
		vbox.setOnDragDropped(event -> {
			Dragboard db = event.getDragboard();
			boolean success = false;

			if (db.hasString()) {
				String payload = db.getString();

				// CASO MOVER COLUMNA
				if (payload.startsWith("COLUMNA:::")) {
					if (!columna.getNombre().equalsIgnoreCase(FINALIZADAS)) {
						String[] datos = payload.split(":::");
						String idColOrigen = datos[1];
						String nombreOrigen = datos[3];

						if (!idColOrigen.equals(columna.getIdColumna())) {
							int indiceDestino = boardContainer.getChildren().indexOf(vbox);

							enHilo(() -> {
								try {
									api.moverColumna(tableroId, idColOrigen, indiceDestino);

									Platform.runLater(() -> {
										// MODIFICACIÓN AQUÍ: Mensaje detallado
										log("[OK] Columna '" + nombreOrigen + "' movida a la posición "
												+ indiceDestino);
										cargarTablero(tableroId);
									});

								} catch (EditarTableroException e) {
									Platform.runLater(() -> log("[ERROR] No se pudo mover la columna '" + nombreOrigen
											+ "': " + e.getMessage()));
								} catch (InterruptedException ex) {
									manejarInterrupcion(ex);
								} catch (Exception ex) {
									log.error(ex.getMessage());
									Platform.runLater(() -> log("[ERROR] Error desconocido al mover la columna."));
								}
							});
						}
					}
					success = true;
				}
				// CASO TAREA NUEVA
				else if (payload.startsWith("NUEVA_TAREA:::")) {
					String[] datos = payload.split(":::");
					String titulo = datos.length > 1 ? datos[1] : "";
					String desc = datos.length > 2 ? datos[2] : "";
					String tipo = datos.length > 3 ? datos[3] : TAREA_SIMPLE;
					String color = datos.length > 4 ? datos[4] : null;

					if ("null".equals(color))
						color = null;

					onCrearTareaDrag(tableroId, columna.getIdColumna(), titulo, desc, tipo, color);
					success = true;
				}

				// CASO MOVER TAREA EXISTENTE
				else {
					String[] datos = payload.split(":");
					String idColOrigen = datos[0];
					String idTarea = datos[1];
					String tituloTarea = datos[2];

					if (!idColOrigen.equals(columna.getIdColumna())) {
						// VALIDACIÓN DE FLUJO DE TRABAJO (WORKFLOW)
						if (columna.getColumnaOrigenPermitida() != null
								&& !columna.getColumnaOrigenPermitida().equals(idColOrigen)) {
							String nombreReq = columnasActuales.stream()
									.filter(c -> c.getIdColumna().equals(columna.getColumnaOrigenPermitida())).map(ColumnaDtoResponse::getNombre)
									.findFirst().orElse("otra columna específica");
							Platform.runLater(() -> log("[WARN] Flujo bloqueado: Para ir a '" + columna.getNombre()
									+ "', la tarea debe venir de '" + nombreReq + "'."));
							success = false;
						} else {
							onMoverTarea(tableroId, idColOrigen, columna.getIdColumna(), idTarea, tituloTarea,
									columna.getNombre());
							success = true;
						}
					} else {
						success = true;
					}
				}
			}
			event.setDropCompleted(success);
			event.consume();
		});

		return vbox;
	}

	private VBox crearTareaUI(String columnaIdOrigen, TareaDtoResponse tarea) {
		VBox card = new VBox();
		card.setSpacing(6);
		card.setPadding(new Insets(10));
		card.getStyleClass().add(tarea.isCompletada() ? "tarjeta-card-done" : "tarjeta-card");

		if (tarea.getColorFondo() != null && !tarea.getColorFondo().equals("null") && !tarea.getColorFondo().isBlank()) {
			String color = tarea.getColorFondo();
			card.setStyle("-fx-background-color: linear-gradient(to bottom right, derive(" + color + ", 30%), " + color
					+ " 60%, derive(" + color + ", -40%)); -fx-background-radius: 10; -fx-border-color: derive(" + color
					+ ", 40%); -fx-border-radius: 10; -fx-border-width: 1; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 8, 0, 0, 2), innershadow(gaussian, rgba(255,255,255,0.3), 6, 0, 0, 2);");
		}

		HBox fila = new HBox();
		fila.setSpacing(8);
		fila.setAlignment(Pos.CENTER_LEFT);

		CheckBox chk = new CheckBox();
		chk.setSelected(tarea.isCompletada());
		chk.getStyleClass().add("tarjeta-check");

		chk.setOnAction(e -> {
			// IMPORTANTE: Guardamos el estado anterior por si falla
			boolean estadoDeseado = chk.isSelected();
			enHilo(() -> {
				try {
					api.cambiarEstadoTarea(tableroIdActual, columnaIdOrigen, tarea.getIdTarea(), estadoDeseado);
					Platform.runLater(() -> {
					    log("[OK] Tarea '" + tarea.getTitulo() + "' " + (estadoDeseado ? "marcada como completada." : "desmarcada."));
					    cargarTablero(tableroIdActual);
					});
				} catch (CrearTareaException ex) {
					Platform.runLater(() -> {
						log("[ERROR] No se pudo actualizar la tarea: " + ex.getMessage());
						chk.setSelected(!estadoDeseado); // Revertimos el click

						Alert alert = new Alert(Alert.AlertType.WARNING);
						alert.setTitle(ACCION_DENEGADA);
						alert.setHeaderText("No se pudo cambiar el estado de la tarea");
						alert.setContentText(ex.getMessage());
						alert.showAndWait();
					});
				} catch (InterruptedException ex) {
                    manejarInterrupcion(ex);
				} catch (Exception ex) {
					log.error(ex.getMessage());
					Platform.runLater(() -> {
						log("[ERROR] Error desconocido al actualizar la tarea.");
						chk.setSelected(!estadoDeseado); // Revertimos el click

						Alert alert = new Alert(Alert.AlertType.WARNING);
						alert.setTitle(ACCION_DENEGADA);
						alert.setHeaderText("No se pudo cambiar el estado de la tarea");
						alert.setContentText(ex.getMessage());
						alert.showAndWait();
					});
				}
			});
		});

		Label lblTitulo = new Label(tarea.getTitulo());
		lblTitulo.setWrapText(true);
		lblTitulo.setMaxWidth(Double.MAX_VALUE);
		lblTitulo.setStyle("-fx-text-fill: #cbd5e1; -fx-font-weight: bold;");
		HBox.setHgrow(lblTitulo, Priority.ALWAYS);

		Button btnEditarTarea = new Button("✏");
		try {
			Image iconLapiz = new Image(Objects.requireNonNull(getClass().getResourceAsStream(ICONO_EDITAR_TAREA)));
			ImageView imgLapiz = new ImageView(iconLapiz);
			imgLapiz.setFitHeight(18);
			imgLapiz.setFitWidth(18);
			btnEditarTarea.setGraphic(imgLapiz);
			btnEditarTarea.setText("");
		} catch (Exception ex) {
			log.error(ex.getMessage());
		}
		btnEditarTarea.setStyle(FX_BACKGROUND_COLOR_TRANSPARENT_FX_CURSOR_HAND);
		btnEditarTarea.setOnAction(e -> onEditarTarea(tableroIdActual, columnaIdOrigen, tarea));

		Button btnEtiquetasTarea = new Button("🏷");
		try {
			Image iconEtiqueta = new Image(Objects.requireNonNull(getClass().getResourceAsStream(ICONO_ETIQUETA)));
			ImageView imgEtiqueta = new ImageView(iconEtiqueta);
			imgEtiqueta.setFitHeight(18);
			imgEtiqueta.setFitWidth(18);
			btnEtiquetasTarea.setGraphic(imgEtiqueta);
			btnEtiquetasTarea.setText("");
		} catch (Exception ex) {
			log.error(ex.getMessage());
		}
		btnEtiquetasTarea.setStyle(FX_BACKGROUND_COLOR_TRANSPARENT_FX_CURSOR_HAND);
		btnEtiquetasTarea.setOnAction(e -> onGestionarEtiquetas(tableroIdActual, columnaIdOrigen, tarea));

		fila.getChildren().addAll(chk, lblTitulo, btnEtiquetasTarea, btnEditarTarea);
		card.getChildren().add(fila);

		if (tarea.getDescripcion() != null && !tarea.getDescripcion().isBlank()) {
			Label lblDesc = new Label(tarea.getDescripcion());
			lblDesc.setWrapText(true);
			lblDesc.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px;");
			card.getChildren().add(lblDesc);
		}

		if (tarea.isCompletada()) {
			Label lblFinalizada = new Label("✓ Finalizada");
			lblFinalizada.setStyle("-fx-text-fill: #4ade80; -fx-font-size: 9px; -fx-font-weight: bold;");
			card.getChildren().add(lblFinalizada);
		}

		// BLOQUE DEL CHECKLIST INTERACTIVO REVISADO
		if (CHECKLIST.equalsIgnoreCase(tarea.getTipo())) {
			int total = tarea.getChecklist() != null ? tarea.getChecklist().size() : 0;
			long completados = tarea.getChecklist() != null ? tarea.getChecklist().stream().filter(ItemChecklistDtoResponse::isCompletado).count() : 0;

			Label lblProgreso = new Label("☑ " + completados + " / " + total);
			String colorProgreso = (total > 0 && completados == total) ? "#4ade80" : "#94a3b8";
			lblProgreso.setStyle("-fx-text-fill: " + colorProgreso + "; -fx-font-size: 11px; -fx-font-weight: bold;");
			card.getChildren().add(lblProgreso);

			if (total > 0) {
				VBox itemsBox = new VBox(4);
				itemsBox.setPadding(new Insets(4, 0, 0, 6));

				for (ItemChecklistDtoResponse item : tarea.getChecklist()) {
					CheckBox chkItem = new CheckBox(item.getContenido());
					chkItem.setSelected(item.isCompletado());
					chkItem.setWrapText(true);
					chkItem.setMaxWidth(Double.MAX_VALUE); // Para que ocupe el ancho y el hover quede bonito

					// Asignamos las clases CSS en lugar de colores fijos
					chkItem.getStyleClass().add("subtarea-item");
					if (item.isCompletado()) {
						chkItem.getStyleClass().add("subtarea-item-done");
					}

					chkItem.setOnAction(e -> {
						// Guardamos el estado deseado por si falla
						boolean estadoDeseado = chkItem.isSelected();

						// 1. ACTUALIZAMOS EL OBJETO LOCAL EN MEMORIA
						item.setCompletado(estadoDeseado);

						enHilo(() -> {
							try {
								// 2. ENVIAMOS LA TAREA COMPLETA (con el item cambiado) AL BACKEND
								api.editarTarea(tableroIdActual, columnaIdOrigen, tarea.getIdTarea(), tarea);

								Platform.runLater(() -> {
								    log("[OK] Ítem '" + item.getContenido() + "' " + (estadoDeseado ? "completado." : "desmarcado."));
								    cargarTablero(tableroIdActual);
								});
							} catch (EditarTareaException ex) {
								// Revertimos en memoria
								item.setCompletado(!estadoDeseado);

								Platform.runLater(() -> {
									log("[ERROR] No se pudo actualizar el ítem: " + ex.getMessage());
									chkItem.setSelected(!estadoDeseado); // Revertimos visualmente el click

									// Mostrar Alerta de Error
									Alert alert = new Alert(Alert.AlertType.WARNING);
									alert.setTitle(ACCION_DENEGADA);
									alert.setHeaderText("No se pudo actualizar el ítem del checklist");
									alert.setContentText(ex.getMessage());
									alert.showAndWait();
								});
							} catch (InterruptedException ex) {
								manejarInterrupcion(ex);
							} catch (Exception ex) {
								log(ex.getMessage());
								// Revertimos en memoria
								item.setCompletado(!estadoDeseado);

								Platform.runLater(() -> {
									log("[ERROR] Error desconocido al actualizar el item de la checklist.");
									chkItem.setSelected(!estadoDeseado); // Revertimos visualmente el click

									// Mostrar Alerta de Error
									Alert alert = new Alert(Alert.AlertType.WARNING);
									alert.setTitle(ACCION_DENEGADA);
									alert.setHeaderText("No se pudo actualizar el ítem del checklist");
									alert.setContentText(ex.getMessage());
									alert.showAndWait();
								});
							}
						});
					});

					itemsBox.getChildren().add(chkItem);
				}
				card.getChildren().add(itemsBox);
			}
		}

		// DRAG AND DROP
		card.setOnDragDetected(event -> {
			Dragboard db = card.startDragAndDrop(TransferMode.MOVE);
			ClipboardContent content = new ClipboardContent();
			content.putString(columnaIdOrigen + ":" + tarea.getIdTarea() + ":" + tarea.getTitulo());
			db.setContent(content);
			event.consume();
		});

		card.setUserData(tarea);
		return card;
	}

	private VBox crearBotonAnadirLista(int posicionNueva) {
		// BOTON + AL FINAL DE LAS LISTAS
		VBox box = new VBox();
		box.setPrefWidth(260);
		box.setMinHeight(80);
		box.setSpacing(8);
		box.setAlignment(javafx.geometry.Pos.CENTER);
		box.setPadding(new Insets(20, 16, 20, 16));
		box.getStyleClass().add("add-list-card");

		Label plus = new Label("+");
		plus.getStyleClass().add("add-list-plus");

		Label lbl = new Label("Añadir columna");
		lbl.getStyleClass().add("add-list-label");

		box.getChildren().addAll(plus, lbl);

		// Accion al pulsar el boton usando el NUEVO MOTOR LIMPIO
		box.setOnMouseClicked(e ->
			SceneManager.getInstance().abrirPopup("/pds/loop/view/columna/VentanaCrearColumna.fxml", "Añadir columna",
					(VentanaCrearColumnaController ctrl) -> {
						ctrl.setOnGuardar(() -> {
							String nombre = ctrl.getNombreFinal();
							enHilo(() -> {
								try {
									api.crearColumna(tableroIdActual, nombre, posicionNueva);
									Platform.runLater(() -> {
										log("[OK] Lista creada: " + nombre);
										cargarTablero(tableroIdActual);
									});
								} catch (CrearColumnaException ex) {
									Platform.runLater(
											() -> log("[ERROR] No se pudo crear la lista: " + ex.getMessage()));
								} catch (InterruptedException ex) {
									manejarInterrupcion(ex);
								} catch (Exception ex) {
									Platform.runLater(
											() -> log("[ERROR] Error desconocido. No se pudo crear la lista."));
								}
							});
						});
					})
		);

		return box;
	}

	// -------------------------------------------------------------------------
	// LÓGICA DE FILTROS
	// -------------------------------------------------------------------------

	@FXML
	private void onMostrarTodoFiltros() {
	    if (!filtrosActivos.isEmpty()) {
	        log("[INFO] Se han limpiado todos los filtros de etiquetas.");
	    }
		filtrosActivos.clear();
		// Desmarcamos visualmente todos los CheckBox del panel lateral
		for (Node node : filterContainer.getChildren()) {
			if (node instanceof HBox row && row.getChildren().getFirst() instanceof CheckBox checkBox) {
				checkBox.setSelected(false);
			}
		}
		aplicarFiltros();
	}

	private void aplicarFiltros() {
		for (Node colNode : boardContainer.getChildren()) {
			if (colNode instanceof VBox columnaBox
					&& columnaBox.getStyleClass().contains("lista-card")
					&& columnaBox.getChildren().size() > 1
					&& columnaBox.getChildren().get(1) instanceof VBox tareasBox) {

				for (Node taskNode : tareasBox.getChildren()) {
					if (taskNode.getUserData() instanceof TareaDtoResponse tarea) {
						boolean mostrar = filtrosActivos.isEmpty() || tareaTieneAlgunaEtiquetaFiltro(tarea);
						taskNode.setVisible(mostrar);
						taskNode.setManaged(mostrar);
					}
				}
			}
		}
	}

	private boolean tareaTieneAlgunaEtiquetaFiltro(TareaDtoResponse tarea) {
		if (tarea.getEtiquetas() == null || tarea.getEtiquetas().isEmpty())
			return false;
		return tarea.getEtiquetas().stream().anyMatch(et -> filtrosActivos.contains(et.getIdEtiqueta()));
	}

	// -------------------------------------------------------------------------
	// Logica de Compartir / Importar
	// -------------------------------------------------------------------------

	@FXML
	private void onCompartirTablero() {
		// comprobamos que realmente hay un tablero cargado
		if (this.tableroIdActual == null || this.tableroIdActual.trim().isEmpty()) {
			return;
		}

		SceneManager.getInstance().abrirPopup("/pds/loop/view/tablero/VentanaCompartirTablero.fxml",
				"Compartir Tablero", (VentanaCompartirTableroController ctrl) -> {

					// 1. Inyectamos los datos iniciales
					ctrl.setUrlTablero(this.tableroIdActual);

					// 2. Acción al COPIAR
					ctrl.setOnCopiar(() -> {
						// Aquí puedes manejar la lógica de negocio o de orquestación.
						// Como no hay que llamar a la API para copiar un texto,
						// simplemente lo registramos en el Log de la aplicación.
						Platform.runLater(() -> {
							log("[OK] Enlace del tablero compartido copiado al portapapeles.");
						});
					});
				});
	}

	@FXML
	private void onAbrirImportarTablero() {
		SceneManager.getInstance().abrirPopup("/pds/loop/view/tablero/VentanaImportarTablero.fxml", "Importar Tablero",
				(VentanaImportarTableroController ctrl) -> {

					// Definimos qué pasa cuando el popup nos devuelve el ID del tablero
					ctrl.setOnImportar((String idTableroPegado) -> {

						// 1. Cargamos el tablero usando tu método existente
						cargarTablero(idTableroPegado);

						// 2. Cerramos la ventanita modal porque ya hemos terminado
						Platform.runLater(ctrl::cerrarVentana);
						
					});
				});
	}

	// -------------------------------------------------------------------------
	// UTILIDADES
	// -------------------------------------------------------------------------

	private void enHilo(Runnable tarea) {
		executor.submit(tarea);
	}

	private void log(String mensaje) {
		logArea.appendText(mensaje + "\n");
	}

	/* Funciones de apoyo para asginar iconos limpios */
	private void asignarIcono(Button boton, String ruta, double width, double height) {
		try {
			Image img = new Image(getClass().getResourceAsStream(ruta));
			ImageView imgView = new ImageView(img);
			imgView.setFitWidth(width);
			imgView.setFitHeight(height);
			imgView.setPreserveRatio(true);
			boton.setGraphic(imgView);
		} catch (Exception e) {
            log.error("No se pudo cargar el icono: {}", ruta);
		}
	}

	private void manejarInterrupcion(InterruptedException ex) {
		log.error("El hilo fue interrumpido: {}", ex.getMessage());
		Thread.currentThread().interrupt();
	}

}