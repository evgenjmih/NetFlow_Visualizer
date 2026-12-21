package com.example.test1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;


public class HelloApplication extends Application {
    public static Stage primaryStage;
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("graph_editor.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 700);
        stage.setTitle("Проверка совместимости настроек МСЭ и информационных потоков");
        GraphEditorController controller = fxmlLoader.getController();
        controller.setPrimaryStage(primaryStage);
        stage.setScene(scene);
        stage.show();
        System.out.println(GlobalVariables.net.getNetworkDeviceList());

    }

    public static void main(String[] args) {

        launch();

    }
}