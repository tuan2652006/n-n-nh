package vn.nenanh;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("ui/main.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Nén ảnh & chuyển JPEG sang PDF");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
