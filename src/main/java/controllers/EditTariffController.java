package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import models.PrivilegedTariff;
import models.RegularTariff;
import models.TariffBase;
import models.TariffException;
import models.YesDiscountStrategy;

public class EditTariffController {

    @FXML private Label titleLabel;
    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private ComboBox<String> discountComboBox;

    @FXML private Label discountLabel;
    @FXML private TextField discountField;

    @FXML private Button actionButton;

    private TariffBase tariff;
    private boolean isEditMode;
    private boolean isOkClicked = false;

    public EditTariffController() {
        this.isEditMode = false;
    }

    public EditTariffController(TariffBase tariff) {
        this.tariff = tariff;
        this.isEditMode = true;
    }

    @FXML
    private void initialize() {
        discountComboBox.getItems().addAll("Без скидки (Обычный)", "Со скидкой (Льготный)");

        discountComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            boolean isDiscount = "Со скидкой (Льготный)".equals(newValue);
            discountLabel.setVisible(isDiscount);
            discountLabel.setManaged(isDiscount);
            discountField.setVisible(isDiscount);
            discountField.setManaged(isDiscount);
        });

        if (isEditMode) {
            titleLabel.setText("Редактирование тарифа");
            actionButton.setText("Сохранить изменения");

            nameField.setText(tariff.getName());
            priceField.setText(String.valueOf(tariff.getPrice()));

            if (tariff instanceof PrivilegedTariff) {
                discountComboBox.setValue("Со скидкой (Льготный)");
                if (tariff.getDiscountStrategy() instanceof YesDiscountStrategy) {
                    YesDiscountStrategy strategy = (YesDiscountStrategy) tariff.getDiscountStrategy();
                    discountField.setText(String.valueOf(strategy.getDiscountPercent())); // Убрали приведение типов
                }
            } else {
                discountComboBox.setValue("Без скидки (Обычный)");
            }
            // УДАЛЕНО: discountComboBox.setDisable(true); чтобы можно было менять тип тарифа
        } else {
            titleLabel.setText("Добавление тарифа");
            actionButton.setText("Добавить");
            discountComboBox.setValue("Без скидки (Обычный)");
        }
    }

    @FXML
    private void handleSave() {
        try {
            String name = nameField.getText();
            if (name == null || name.trim().isEmpty()) {
                throw new TariffException("Название не может быть пустым!");
            }

            double price;
            try {
                price = Double.parseDouble(priceField.getText());
            } catch (NumberFormatException e) {
                throw new TariffException("Цена должна быть числом!");
            }

            if (price < 1000 || price > 500000) {
                throw new TariffException("Цена должна быть в диапазоне от 1000 до 500000!");
            }

            String type = discountComboBox.getValue();
            int discount = 0; // Теперь используем int

            if ("Со скидкой (Льготный)".equals(type)) {
                try {
                    discount = Integer.parseInt(discountField.getText()); // Парсим целое число
                    if (discount < 1 || discount > 99) {
                        throw new TariffException("Скидка должна быть от 1 до 99 процентов!");
                    }
                } catch (NumberFormatException e) {
                    throw new TariffException("Введите корректный процент скидки (целое число)!");
                }
            }

            // Мы всегда создаем новый объект, что позволяет без проблем изменять тип тарифа на лету
            if ("Со скидкой (Льготный)".equals(type)) {
                tariff = new PrivilegedTariff(name, price, discount);
            } else {
                tariff = new RegularTariff(name, price);
            }

            isOkClicked = true;
            closeWindow();

        } catch (TariffException e) {
            showError("Ошибка ввода", e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }

    public boolean isOkClicked() { return isOkClicked; }
    public TariffBase getTariff() { return tariff; }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}