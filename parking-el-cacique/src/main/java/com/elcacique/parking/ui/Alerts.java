package com.elcacique.parking.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

final class Alerts {

    private Alerts() {
    }

    static void error(String message) {
        show(Alert.AlertType.ERROR, "Error", message);
    }

    static void warning(String message) {
        show(Alert.AlertType.WARNING, "Aviso", message);
    }

    static void info(String title, String message) {
        show(Alert.AlertType.INFORMATION, title, message);
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle("Parqueadero El Cacique");
        alert.setHeaderText(title);
        alert.getDialogPane().getStylesheets().add(Theme.stylesheet());
        alert.getDialogPane().setMinWidth(420);
        alert.showAndWait();
    }
}
