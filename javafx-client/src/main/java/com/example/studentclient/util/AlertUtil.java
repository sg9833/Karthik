package com.example.studentclient.util;

import javafx.application.Platform;
import javafx.scene.control.Alert;

public final class AlertUtil {
    private AlertUtil() {}

    public static void showError(String title, String message) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle(title == null ? "Error" : title);
            a.setHeaderText(null);
            a.setContentText(message == null ? "An error occurred" : message);
            a.showAndWait();
        });
    }

    public static void showInfo(String title, String message) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle(title == null ? "Info" : title);
            a.setHeaderText(null);
            a.setContentText(message == null ? "" : message);
            a.showAndWait();
        });
    }

    public static void showWarning(String title, String message) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setTitle(title == null ? "Warning" : title);
            a.setHeaderText(null);
            a.setContentText(message == null ? "" : message);
            a.showAndWait();
        });
    }
}
