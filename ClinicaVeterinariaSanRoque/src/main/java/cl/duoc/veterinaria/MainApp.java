package cl.duoc.veterinaria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("/cl/duoc/veterinaria/clinica-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1220, 760);
        stage.setTitle("Clínica Veterinaria San Roque - Gestión Clínica");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
