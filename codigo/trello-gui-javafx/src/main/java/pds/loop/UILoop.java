package pds.loop;

import javafx.application.Application;
import javafx.stage.Stage;
import pds.loop.view.SceneManager;

public class UILoop extends Application {

	@Override
	public void start(Stage stage) {
		stage.setTitle("Loop - Workspace");
		stage.setMinWidth(800); // Evita que encojan la app demasiado
		stage.setMinHeight(600);
		// 1) Inicializar el SceneManager con el stage principal
		SceneManager.getInstance().inicializar(stage);
		// 2) Empezar la aplicación mostrando la ventana de login
		SceneManager.getInstance().showVentanaLogin();
	}

	public static void main(String[] args) {
		launch(args);
	}
}