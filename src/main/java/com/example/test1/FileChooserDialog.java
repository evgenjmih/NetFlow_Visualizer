package com.example.test1;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.Optional;

public class FileChooserDialog {

    private final Stage primaryStage;

    public FileChooserDialog(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    // Класс для хранения результата (файл и выбранный вариант)
    public static class DialogResult {
        private File file;
        private ImportNetworkDevice.networkDeviceSystemType selectedOption;

        public DialogResult(File file, ImportNetworkDevice.networkDeviceSystemType selectedOption) {
            this.file = file;
            this.selectedOption = selectedOption;
        }

        public File getFile() {
            return file;
        }

        public ImportNetworkDevice.networkDeviceSystemType getSelectedOption() {
            return selectedOption;
        }
    }

    public DialogResult showDialog() {
        // Создаем диалоговое окно
        Dialog<DialogResult> dialog = new Dialog<>();
        dialog.setTitle("Выберите файл и ОС");
        dialog.setHeaderText("Пожалуйста, выберите файл и операционную систему");

        // Устанавливаем кнопки "OK" и "CANCEL"
        ButtonType okButtonType = new ButtonType("Выбрать файл", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, cancelButtonType);

        // Создаем ComboBox с выбором ОС
        ComboBox<ImportNetworkDevice.networkDeviceSystemType> osComboBox = new ComboBox<>();
        osComboBox.getItems().setAll(ImportNetworkDevice.networkDeviceSystemType.values());
        osComboBox.setValue(ImportNetworkDevice.networkDeviceSystemType.WINDOWS_RUS);
        osComboBox.setPromptText("Выберите ОС");

        // Создаем FileChooser
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите файл");


        // Добавляем ComboBox и кнопку "Выбрать файл" в диалог
        VBox vbox = new VBox(10);
        vbox.getChildren().addAll(osComboBox);
        dialog.getDialogPane().setContent(vbox);

        // Обработка нажатия кнопки "OK"
        dialog.setResultConverter(buttonType -> {
            if (buttonType == okButtonType) {
                File selectedFile = fileChooser.showOpenDialog(primaryStage);
                if (selectedFile != null && osComboBox.getValue() != null) {
                    return new DialogResult(selectedFile, osComboBox.getValue());
                }
            }
            return null; // Если нажата "CANCEL" или не выбран файл/ОС, возвращаем null
        });

        // Показываем диалог и возвращаем результат
        Optional<DialogResult> result = dialog.showAndWait();
        return result.orElse(null);
    }
}
