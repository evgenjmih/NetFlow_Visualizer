package com.example.test1;

import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class FileSaver {

    public static void saveFile(String content, Stage primaryStage) {
        // Создаем FileChooser
        FileChooser fileChooser = new FileChooser();

        // Устанавливаем фильтр для расширений (например, .txt)
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(
                "Текстовые файлы (*.txt)", "*.txt");
        fileChooser.getExtensionFilters().add(extFilter);

        // Устанавливаем начальное имя файла
        fileChooser.setInitialFileName("example.txt");

        // Показываем диалог сохранения файла
        File file = fileChooser.showSaveDialog(primaryStage);

        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(content); // Записываем содержимое в файл
                System.out.println("Файл успешно сохранен: " + file.getAbsolutePath());
            } catch (IOException e) {
                System.err.println("Ошибка при сохранении файла: " + e.getMessage());
            }
        }
    }
}
