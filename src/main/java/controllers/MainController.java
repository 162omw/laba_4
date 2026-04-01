package controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import models.PrivilegedTariff;
import models.RegularTariff;
import models.TariffBase;

import java.io.*;

public class MainController {

    @FXML private TableView<TariffBase> tariffTable;
    @FXML private TableColumn<TariffBase, String> nameColumn;
    @FXML private TableColumn<TariffBase, String> typeColumn;
    @FXML private TableColumn<TariffBase, Double> priceColumn;
    @FXML private TableColumn<TariffBase, String> discountColumn;
    @FXML private TableColumn<TariffBase, Double> finalPriceColumn;

    private ObservableList<TariffBase> tariffData = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        discountColumn.setCellValueFactory(new PropertyValueFactory<>("discountName"));
        finalPriceColumn.setCellValueFactory(new PropertyValueFactory<>("finalPrice"));

        tariffTable.setItems(tariffData);
    }

    @FXML
    private void handleAdd() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/edit-tariff-view.fxml"));
            EditTariffController controller = new EditTariffController();
            loader.setController(controller);

            Stage stage = new Stage();
            stage.setTitle("Добавить тариф");
            stage.setScene(new Scene(loader.load()));
            stage.showAndWait();

            if (controller.isOkClicked()) {
                tariffData.add(controller.getTariff());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleEdit() {
        TariffBase selected = tariffTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/edit-tariff-view.fxml"));
                EditTariffController controller = new EditTariffController(selected);
                loader.setController(controller);

                Stage stage = new Stage();
                stage.setTitle("Редактировать тариф");
                stage.setScene(new Scene(loader.load()));
                stage.showAndWait();

                if (controller.isOkClicked()) {
                    tariffTable.refresh();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Внимание", "Выберите тариф для редактирования.");
        }
    }

    @FXML
    private void handleDelete() {
        int selectedIndex = tariffTable.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            tariffData.remove(selectedIndex);
        } else {
            showAlert(Alert.AlertType.WARNING, "Внимание", "Выберите тариф для удаления.");
        }
    }

    @FXML
    private void handleSaveToFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить данные");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Текстовые файлы (*.txt)", "*.txt"));
        java.io.File file = fileChooser.showSaveDialog(tariffTable.getScene().getWindow());

        if (file != null) {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(file))) {
                for (TariffBase tariff : tariffData) {
                    double discount = 0;
                    // Если есть скидка, вытаскиваем ее процент
                    if (tariff.getDiscountStrategy() instanceof models.YesDiscountStrategy) {
                        discount = ((models.YesDiscountStrategy) tariff.getDiscountStrategy()).getDiscountPercent();
                    }
                    writer.println(tariff.getType() + ";" + tariff.getName() + ";" + tariff.getPrice() + ";" + discount);
                }
                showAlert(Alert.AlertType.INFORMATION, "Успех", "Данные успешно сохранены в текстовый файл!");
            } catch (java.io.IOException e) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось сохранить файл.");
            }
        }
    }

    @FXML
    private void handleLoadFromFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Открыть файл");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Текстовые файлы (*.txt)", "*.txt"));
        java.io.File file = fileChooser.showOpenDialog(tariffTable.getScene().getWindow());

        if (file != null) {
            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(file))) {
                tariffData.clear();
                String line;

                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(";");

                    if (parts.length >= 3) {
                        String type = parts[0];
                        String name = parts[1];
                        double price = Double.parseDouble(parts[2]);
                        // Если файл старый (без скидки), по умолчанию ставим 15. Если новый - берем из файла.
                        double discount = parts.length > 3 ? Double.parseDouble(parts[3]) : 15.0;

                        if ("Льготный".equals(type)) {
                            tariffData.add(new PrivilegedTariff(name, price, discount));
                        } else {
                            tariffData.add(new RegularTariff(name, price));
                        }
                    }
                }
                showAlert(Alert.AlertType.INFORMATION, "Успех", "Данные загружены из текстового файла.");
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось загрузить данные. Проверьте формат файла.");
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}