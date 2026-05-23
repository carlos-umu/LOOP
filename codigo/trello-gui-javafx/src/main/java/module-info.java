module pds.loop {
	requires javafx.controls;
	requires javafx.fxml;
	requires jakarta.xml.bind;
	requires com.google.common;
	requires javafx.base;
	requires javafx.graphics;
	requires com.fasterxml.jackson.core;
	requires com.fasterxml.jackson.annotation;
	requires com.fasterxml.jackson.databind;
	requires org.apache.logging.log4j;
	requires java.net.http;
	requires org.slf4j;

	// Esto es lo que te falta:
	// Permite que JavaFX use reflexión para cargar tus controladores
	opens pds.loop.view.auth to javafx.fxml;
	opens pds.loop.view.tablero to javafx.fxml;
	opens pds.loop.view.columna to javafx.fxml;
	opens pds.loop.view.tarea to javafx.fxml;
	opens pds.loop.view.etiqueta to javafx.fxml;


	// Esto es lo que te falta:
	// Permite que JavaFX use reflexión para cargar tus controladores
	opens pds.loop.view.client.dto to com.fasterxml.jackson.databind;

	exports pds.loop;
	opens pds.loop.view.tablero.menu to javafx.fxml;
}
