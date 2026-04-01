module laba_4 {  // Изменили название здесь
    requires javafx.controls;
    requires javafx.fxml;

    opens application to javafx.graphics, javafx.fxml;
    opens controllers to javafx.fxml;
    opens models to javafx.base;

    exports application;
    exports controllers;
    exports models;
}