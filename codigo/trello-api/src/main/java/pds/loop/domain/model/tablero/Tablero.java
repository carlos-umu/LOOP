package pds.loop.domain.model.tablero;

import static pds.loop.domain.exceptions.EntidadNoEncontradaException.COLUMNA_NO_ENCONTRADA;
import static pds.loop.domain.exceptions.EntidadNoEncontradaException.ETIQ_NO_ENCONTRADA;
import static pds.loop.domain.exceptions.EntidadNoEncontradaException.TAREA_NO_ENCONTRADA;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import jakarta.validation.Valid;
import pds.loop.domain.exceptions.AtributoDuplicadoException;
import pds.loop.domain.exceptions.DatoInvalidoException;
import pds.loop.domain.exceptions.EntidadNoEncontradaException;
import pds.loop.domain.exceptions.LimiteTareasExcedidoException;
import pds.loop.domain.exceptions.ReglaNegocioViolacionException;
import pds.loop.domain.exceptions.TableroBloqueadoException;
import pds.loop.domain.ports.input.dto.ItemChecklistDTO;
import pds.loop.domain.ports.input.requests.tarea.CrearTareaChecklistCommand;
import pds.loop.domain.ports.input.requests.tarea.CrearTareaSimpleCommand;
import pds.loop.domain.ports.input.requests.tarea.EditarTareaChecklistCommand;
import pds.loop.domain.ports.input.requests.tarea.EditarTareaSimpleCommand;

/*
 * Modelo de dominio del tablero
 * Representa el concepto en la logica de negocio solo JAVA puro
 * */
public class Tablero {

	private static final int POSICION_FINAL = 999;
	private static final int MIN_LONG_NOMBRE_TAB = 3;
	private static final int MAX_LONG_NOMBRE_TAB = 50;

	private static final String MSG_ETIQUETA_EN_USO = " ya está en uso para otra etiqueta.";
	/*
	 * PROPIEDADES
	 */

	private final TableroId idTablero;
	private String nombreTablero;
	private final String urlTablero;
	private final String emailCreador;
	private Boolean bloqueadoTablero;
	private static final String COL_FINALIZADAS = "Finalizadas";
	private List<ColumnaTareas> columnas;
	private List<Etiqueta> etiquetas;

	// PARA CONSTRUIR TABLEROS NUEVOS
	public static Tablero crearNuevo(TableroId id, String nombre, String url, String email) {
		validarNombre(nombre);

		Tablero nuevoTablero = new Tablero(id, nombre, url, email, false, new LinkedList<>(), new ArrayList<>());

		ColumnaTareas finalizadas = new ColumnaTareas(new ColumnaTareasId(UUID.randomUUID().toString()),
				COL_FINALIZADAS, POSICION_FINAL, id != null ? id.getId() : null, 0);
		nuevoTablero.columnas.add(finalizadas);
		return nuevoTablero;
	}

	public static Tablero reconstruir(TableroId id, String nombre, String url, String email, boolean bloqueado,
			List<ColumnaTareas> columnas, List<Etiqueta> etiquetas) {
		return new Tablero(id, nombre, url, email, bloqueado, columnas, etiquetas);
	}

	// CONSTRUCTOR PARA RECONSTRUIR DESDE LA BASE DE DATOS
	private Tablero(TableroId idTablero, String nombreTablero, String urlTablero, String emailCreador,
			boolean bloqueadoTablero, List<ColumnaTareas> columnas, List<Etiqueta> etiquetas) {

		this.idTablero = idTablero;
		this.nombreTablero = nombreTablero;
		this.urlTablero = urlTablero;
		this.emailCreador = emailCreador;
		this.bloqueadoTablero = bloqueadoTablero;
		this.columnas = (columnas != null) ? new ArrayList<>(columnas) : new ArrayList<>();
		this.etiquetas = (etiquetas != null) ? new ArrayList<>(etiquetas) : new ArrayList<>();

	}

	/*
	 * METODOS
	 */
	public Tarea cambiarEstadoTarea(TareaId tareaId, boolean nuevoEstado) {

		for (ColumnaTareas columna : columnas) {
			for (Tarea tarea : columna.getTareas()) {
				if (tarea.getIdTarea().equals(tareaId)) {

					tarea.setCompletada(nuevoEstado);
					boolean estaEnFinalizadas = columna.getNombre().equalsIgnoreCase(getColumnaFinalizadas().getNombre());

					if (nuevoEstado && !estaEnFinalizadas) {
						moverAFinalizadas(columna, tarea);
					} else if (!nuevoEstado && estaEnFinalizadas) {
						moverAPrimeraColumna(columna, tarea);
					}
					return tarea;
				}
			}
		}
		throw new ReglaNegocioViolacionException(TAREA_NO_ENCONTRADA + tareaId.getId());

	}
	private void moverAFinalizadas(ColumnaTareas columnaOrigen, Tarea tarea) {
		ColumnaTareas columnaFinalizadas = getColumnaFinalizadas();
		
		columnaOrigen.removeTarea(tarea);
		columnaFinalizadas.addTarea(tarea);
		tarea.setIdColumna(columnaFinalizadas.getIdColumna().getId());
	}
	private void moverAPrimeraColumna(ColumnaTareas columnaOrigen, Tarea tarea) {
		ColumnaTareas primeraColumna = columnas.getFirst();
		if (primeraColumna.getLimiteTareas() > 0 && primeraColumna.getTareas().size() >= primeraColumna.getLimiteTareas()) {
			throw new LimiteTareasExcedidoException(
					"No se puede quitar la tarea de 'Finalizadas' porque la columna '"
							+ primeraColumna.getNombre() + "' está llena.");
		}
		columnaOrigen.removeTarea(tarea);
		primeraColumna.addTarea(tarea);
		tarea.setIdColumna(primeraColumna.getIdColumna().getId());
	}

	public ColumnaTareas getColumnaFinalizadas() {
		return columnas.stream().filter(c -> COL_FINALIZADAS.equals(c.getNombre())).findFirst()
				.orElseThrow(() -> new ReglaNegocioViolacionException("No existe columna de finalizadas"));
	}

	/*
	 * GETTERS && SETTERS
	 */

	public TableroId getIdTablero() {
		return idTablero;
	}

	public String getNombreTablero() {
		return nombreTablero;
	}

	public void setNombreTablero(String nombreTablero) {
		validarTableroNoBloqueado();

		if (nombreTablero == null || nombreTablero.trim().isEmpty()) {
			throw new DatoInvalidoException("El nombre del tablero no puede ser nulo o vacío");
		}
		this.nombreTablero = nombreTablero;
	}

	public String getUrlTablero() {
		return urlTablero;
	}

	public String getEmailCreador() {
		return emailCreador;
	}

	public Boolean isBloqueadoTablero() {
		return bloqueadoTablero;
	}

	public void setBloqueadoTablero(Boolean bloqueadoTablero) {
		this.bloqueadoTablero = bloqueadoTablero;
	}

	public List<ColumnaTareas> getColumnas() {
		return Collections.unmodifiableList(columnas);
	}

	public ColumnaTareas addColumna(String nombre, int posicionHorizontal, int limiteTareas) {
		validarTableroNoBloqueado();

		if (nombre == null || nombre.trim().isEmpty()) {
			throw new DatoInvalidoException("El nombre de la columna no puede ser nulo o vacío.");
		}
		if (nombre.equalsIgnoreCase(COL_FINALIZADAS)) {
			throw new ReglaNegocioViolacionException("El nombre 'Finalizadas' está reservado.");
		}
		if (columnas.stream().anyMatch(c -> c.getNombre().equalsIgnoreCase(nombre))) {
			throw new DatoInvalidoException("Ya existe una columna con el nombre: " + nombre);
		}
		// La posicion de "Finalizadas" es 999 por lo que comprobamos que la columna no
		// sea la de "Finalizadas"
		if (posicionHorizontal < 0 || posicionHorizontal > columnas.size()) {
			throw new ReglaNegocioViolacionException(
					"Posición inválida: " + posicionHorizontal + ". Debe estar entre 0 y " + columnas.size() + ".");
		}
		if (limiteTareas < 0) {
			throw new ReglaNegocioViolacionException("El límite de tareas no puede ser negativo.");
		}

		ColumnaTareasId nuevoId = new ColumnaTareasId(UUID.randomUUID().toString());
		ColumnaTareas nuevaColumna = new ColumnaTareas(nuevoId, nombre, posicionHorizontal, this.idTablero.getId(),
				limiteTareas);

		this.columnas.add(posicionHorizontal, nuevaColumna);
		return nuevaColumna;
	}

	public ColumnaTareas editarColumna(ColumnaTareasId idColumna, String nuevoNombre, int nuevoLimite,
			String origenPermitido) {
		validarTableroNoBloqueado();

		ColumnaTareas columna = buscarColumna(idColumna.getId());

		if (columna.getNombre().equalsIgnoreCase(COL_FINALIZADAS) && !nuevoNombre.equalsIgnoreCase(COL_FINALIZADAS)) {
			throw new ReglaNegocioViolacionException("No puedes cambiar el nombre de la columna 'Finalizadas'.");
		}

		boolean nombreDuplicado = columnas.stream()
				.anyMatch(c -> !c.getIdColumna().equals(idColumna) && c.getNombre().equalsIgnoreCase(nuevoNombre));
		if (nombreDuplicado) {
			throw new AtributoDuplicadoException("Ya existe otra columna con el nombre: " + nuevoNombre);
		}
		if (nuevoNombre == null || nuevoNombre.trim().isEmpty()) {
			throw new DatoInvalidoException("El nombre de la columna no puede ser nulo o vacío.");
		}
		if (nuevoLimite < 0) {
			throw new DatoInvalidoException("El límite de tareas no puede ser negativo.");
		}

		columna.setNombre(nuevoNombre);
		columna.setLimiteTareas(nuevoLimite);
		columna.setColumnaOrigenPermitida(origenPermitido);

		return columna;
	}

	public void removeColumna(ColumnaTareasId idColumna) {
		validarTableroNoBloqueado();

		ColumnaTareas col = buscarColumna(idColumna.getId());

		if (col.getNombre().equalsIgnoreCase(COL_FINALIZADAS)) {
			throw new ReglaNegocioViolacionException(
					"La columna 'Finalizadas' es parte del sistema y no puede eliminarse.");
		}

		this.columnas.remove(col);
	}

	public void moverColumna(ColumnaTareasId idColumna, int nuevaPosicion) {
		// Aquí da igual si está bloqueado
		
		ColumnaTareas columnaAMover = buscarColumna(idColumna.getId());

		if (columnaAMover.getNombre().equalsIgnoreCase(COL_FINALIZADAS)) {
			throw new ReglaNegocioViolacionException(
					"La columna 'Finalizadas' no puede moverse de su posición especial.");
		}

		int maxPosible = columnas.size() - 1;
		if ((nuevaPosicion < 0 || nuevaPosicion > maxPosible) && nuevaPosicion != POSICION_FINAL) {
			throw new ReglaNegocioViolacionException("Posición de destino inválida: " + nuevaPosicion);
		}

		columnas.remove(columnaAMover);
		columnas.add(nuevaPosicion, columnaAMover);
	}

	private ColumnaTareas addTareaAux(ColumnaTareasId idColumna, String nombreTarea) {
		validarTableroNoBloqueado();

		if (this.columnas.stream().flatMap(c -> c.getTareas().stream())
				.anyMatch(c -> c.getTitulo().equals(nombreTarea))) {
			throw new ReglaNegocioViolacionException("El nombre ya está en uso para otra tarea");
		}
		if(nombreTarea == null || nombreTarea.trim().isEmpty()) {
			throw new DatoInvalidoException("El nombre de la tarea no puede ser nulo o vacío.");
		}

		return buscarColumna(idColumna.getId());
	}

	public Tarea addTareaSimple(ColumnaTareasId idColumna, @Valid CrearTareaSimpleCommand cmd) {

		ColumnaTareas columna = addTareaAux(idColumna, cmd.nombre());

		Tarea nuevaTarea;
		nuevaTarea = new TareaSimple(new TareaId(UUID.randomUUID().toString()), cmd.nombre(), cmd.descripcion(),
				false, idColumna.getId(), cmd.colorFondo());

		columna.addTarea(nuevaTarea);

		return nuevaTarea;
	}

	public Tarea addTareaCheckList(ColumnaTareasId idColumna, @Valid CrearTareaChecklistCommand cmd) {

		ColumnaTareas columna = addTareaAux(idColumna, cmd.nombre());

		Tarea nuevaTarea;
		nuevaTarea = new TareaChecklist(new TareaId(UUID.randomUUID().toString()), cmd.nombre(), false,
				idColumna.getId(), cmd.colorFondo());

		columna.addTarea(nuevaTarea);

		return nuevaTarea;
	}

	public Tarea editTareaSimple(ColumnaTareasId idColumna, EditarTareaSimpleCommand cmd) {
		validarTableroNoBloqueado();

		Tarea tarea = buscarTarea(idColumna.getId(), cmd.tareaId());

		if (!(tarea instanceof TareaSimple smp)) {
			throw new ReglaNegocioViolacionException("La tarea no es de tipo Simple");
		}

		validarTituloTareaUnico(smp.getIdTarea().getId(), cmd.titulo());

		smp.setTitulo(cmd.titulo());
		smp.setDescripcion(cmd.descripcion());
		smp.setColorFondo(cmd.colorFondo());

		if (!Objects.equals(smp.isCompletada(), cmd.completada())) {
			this.cambiarEstadoTarea(smp.getIdTarea(), cmd.completada());
		}

		return smp;
	}

	public Tarea editTareaCheckList(ColumnaTareasId idColumna, EditarTareaChecklistCommand cmd) {
		validarTableroNoBloqueado();

		Tarea tarea = buscarTarea(idColumna.getId(), cmd.tareaId());

		if (!(tarea instanceof TareaChecklist chk)) {
			throw new ReglaNegocioViolacionException("La tarea no es de tipo CheckList");
		}

		validarTituloTareaUnico(chk.getIdTarea().getId(), cmd.titulo());

		chk.setTitulo(cmd.titulo());
		chk.setColorFondo(cmd.colorFondo());

		boolean todasHechas = cmd.items() != null && !cmd.items().isEmpty()
				&& cmd.items().stream().allMatch(ItemChecklistDTO::completado);

		if (!Objects.equals(chk.isCompletada(), todasHechas)) {
			this.cambiarEstadoTarea(chk.getIdTarea(), todasHechas);
		}

		if (cmd.items() != null) {
			chk.getItems().clear();
			cmd.items().forEach(dto -> {
				String id = (dto.idItem() == null || dto.idItem().isBlank()) ? UUID.randomUUID().toString()
						: dto.idItem();
				chk.addItem(new ItemChecklist(id, dto.contenido(), dto.completado()));
			});
		}

		return chk;
	}

	public void removeTarea(ColumnaTareasId idColumna, TareaId idTarea) {
		validarTableroNoBloqueado();
		ColumnaTareas columna = buscarColumna(idColumna.getId());
		Tarea tarea = buscarTarea(idColumna.getId(), idTarea.getId());
		columna.removeTarea(tarea);
	}

	public void moverTarea(ColumnaTareasId idColOrigen, TareaId idTarea, ColumnaTareasId idColDestino) {

		ColumnaTareas colOrigen = buscarColumna(idColOrigen.getId());
		Tarea tarea = buscarTarea(idColOrigen.getId(), idTarea.getId());
		ColumnaTareas colDestino = buscarColumna(idColDestino.getId());

		if (colDestino.getLimiteTareas() > 0 && colDestino.getTareas().size() >= colDestino.getLimiteTareas()) {
			throw new LimiteTareasExcedidoException(
					"No se puede mover: límite de tareas alcanzado en la columna destino.");
		}

		if (colDestino.getColumnaOrigenPermitida() != null
				&& !colDestino.getColumnaOrigenPermitida().equals(idColOrigen.getId())) {
			throw new ReglaNegocioViolacionException(
					"Flujo de trabajo inválido: La tarea debe venir de la columna requerida.");
		}

		colOrigen.removeTarea(tarea);
		colDestino.addTarea(tarea);
		tarea.setIdColumna(idColDestino.getId());
	}

	public List<Etiqueta> getEtiquetas() {
		return Collections.unmodifiableList(etiquetas);
	}

	public Etiqueta addEtiqueta(String nombre, String color) {
		validarTableroNoBloqueado();

		if (color == null || color.trim().isEmpty()) {
			throw new DatoInvalidoException("El color de la etiqueta no puede ser nulo o vacío.");
		}

		if (nombre == null || nombre.trim().isEmpty()) {
			throw new DatoInvalidoException("El nombre de la etiqueta no puede ser nulo o vacío.");
		}

		if (etiquetas.stream().anyMatch(e -> e.getColor().equalsIgnoreCase(color))) {
			throw new AtributoDuplicadoException("El color " + color + MSG_ETIQUETA_EN_USO);
		}

		if (etiquetas.stream().anyMatch(e -> e.getNombre().equalsIgnoreCase(nombre))) {
			throw new AtributoDuplicadoException("El nombre " + nombre + MSG_ETIQUETA_EN_USO);
		}

		Etiqueta nuevaEtiqueta = new Etiqueta(new EtiquetaId(UUID.randomUUID().toString()), nombre, color);
		this.etiquetas.add(nuevaEtiqueta);

		return nuevaEtiqueta;
	}

	public Etiqueta editEtiqueta(String idEtiqueta, String nombre, String color) {
		validarTableroNoBloqueado();

		if (nombre == null || nombre.trim().isEmpty()) {
			throw new DatoInvalidoException("El nombre de la etiqueta no puede ser nulo o vacío.");
		}
		if (color == null || color.trim().isEmpty()) {
			throw new DatoInvalidoException("El color de la etiqueta no puede ser nulo o vacío.");
		}

		Etiqueta etiquetaEditada = this.etiquetas.stream().filter(e -> e.getIdEtiqueta().getId().equals(idEtiqueta))
				.findFirst().orElseThrow(() -> new EntidadNoEncontradaException(ETIQ_NO_ENCONTRADA + idEtiqueta));

		boolean colorDuplicado = etiquetas.stream()
				.anyMatch(e -> !e.getIdEtiqueta().getId().equals(idEtiqueta) && e.getColor().equalsIgnoreCase(color));
		if (colorDuplicado) {
			throw new AtributoDuplicadoException("El color " + color + MSG_ETIQUETA_EN_USO);
		}

		boolean nombreDuplicado = etiquetas.stream()
				.anyMatch(e -> !e.getIdEtiqueta().getId().equals(idEtiqueta) && e.getNombre().equalsIgnoreCase(nombre));
		if (nombreDuplicado) {
			throw new AtributoDuplicadoException("El nombre " + nombre + MSG_ETIQUETA_EN_USO);
		}

		etiquetaEditada.setNombre(nombre);
		etiquetaEditada.setColor(color);

		return etiquetaEditada;
	}

	public void removeEtiqueta(String idEtiqueta) {
		validarTableroNoBloqueado();

		Etiqueta etiquetaABorrar = this.etiquetas.stream().filter(e -> e.getIdEtiqueta().getId().equals(idEtiqueta))
				.findFirst().orElseThrow(() -> new EntidadNoEncontradaException(ETIQ_NO_ENCONTRADA + idEtiqueta));

		this.etiquetas.remove(etiquetaABorrar);

		for (ColumnaTareas columna : columnas) {
			for (Tarea tarea : columna.getTareas()) {
				tarea.getEtiquetas().removeIf(e -> e.getIdEtiqueta().getId().equals(idEtiqueta));
			}
		}
	}

	public Tarea asignarEtiquetaATarea(String idColumna, String idTarea, String idEtiqueta) {

		Etiqueta etiqueta = this.etiquetas.stream().filter(e -> e.getIdEtiqueta().getId().equals(idEtiqueta))
				.findFirst().orElseThrow(() -> new EntidadNoEncontradaException(ETIQ_NO_ENCONTRADA + idEtiqueta));

		Tarea tarea = buscarTarea(idColumna, idTarea);

		boolean yaLaTiene = tarea.getEtiquetas().stream().anyMatch(e -> e.getIdEtiqueta().getId().equals(idEtiqueta));

		if (!yaLaTiene) {
			tarea.getEtiquetas().add(etiqueta);
		}

		return tarea;
	}

	public List<Etiqueta> obtenerEtiquetasDeTarea(String idColumna, String idTarea) {
		ColumnaTareas columna = buscarColumna(idColumna);
		return columna.getEtiquetasDeTarea(idTarea);
	}

	public Tarea quitarEtiquetaDeTarea(String idColumna, String idTarea, String idEtiqueta) {

		Tarea tarea = buscarTarea(idColumna, idTarea);

		tarea.getEtiquetas().removeIf(e -> e.getIdEtiqueta().getId().equals(idEtiqueta));

		return tarea;
	}

	/*
	 * HASHCODE && EQUALS
	 */

	@Override
	public int hashCode() {
		return Objects.hash(idTablero);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Tablero other = (Tablero) obj;
		return Objects.equals(idTablero, other.idTablero);
	}

	/*
	 * METODOS AUXILIARES
	 */

	// Metodo para cambiar nombre y/o bloquear el tablero
	public void actualizarDatos(String nombre, boolean bloqueado) {
		if (!bloqueado) {
			this.setBloqueadoTablero(false);
		}

		this.setNombreTablero(nombre);

		if (bloqueado) {
			this.setBloqueadoTablero(true);
		}
	}

	public void validarTableroNoBloqueado() {
		if (Boolean.TRUE.equals(this.bloqueadoTablero)) {
			throw new TableroBloqueadoException(this.getNombreTablero());
		}
	}

	private void validarTituloTareaUnico(String idTareaActual, String nuevoTitulo) {
		boolean tituloRepetido = this.columnas.stream().flatMap(c -> c.getTareas().stream())
				.filter(t -> !t.getIdTarea().getId().equals(idTareaActual))
				.anyMatch(t -> t.getTitulo().equalsIgnoreCase(nuevoTitulo));

		if (tituloRepetido) {
			throw new ReglaNegocioViolacionException("El nombre '" + nuevoTitulo + "' ya está en uso en este tablero.");
		}
	}

	// Buscar solo la Columna
	private ColumnaTareas buscarColumna(String idColumna) {
		return this.columnas.stream().filter(c -> c.getIdColumna().getId().equals(idColumna)).findFirst()
				.orElseThrow(() -> new EntidadNoEncontradaException(COLUMNA_NO_ENCONTRADA + idColumna));
	}

	// Buscar Tarea
	private Tarea buscarTarea(String idColumna, String idTarea) {
		ColumnaTareas columna = buscarColumna(idColumna);
		return columna.getTareas().stream().filter(t -> t.getIdTarea().getId().equals(idTarea)).findFirst()
				.orElseThrow(() -> new EntidadNoEncontradaException(TAREA_NO_ENCONTRADA + idTarea));
	}

	private static void validarNombre(String nombre) {
		if (nombre == null || nombre.trim().length() < MIN_LONG_NOMBRE_TAB) {
			throw new DatoInvalidoException("El nombre del tablero es nulo o demasiado corto.");
		}
		if (nombre.trim().length() > MAX_LONG_NOMBRE_TAB) {
			throw new DatoInvalidoException("El nombre del tablero es demasiado largo.");
		}
	}
}
