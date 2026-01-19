package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        view.MainView mainView = new view.MainView();
        Scene scene = new Scene(mainView.getRoot(), 900, 600);

        scene.getStylesheets().add(getClass().getResource("/estilos.css").toExternalForm());

        stage.setTitle("Gestión de Lampreas Violeta");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
