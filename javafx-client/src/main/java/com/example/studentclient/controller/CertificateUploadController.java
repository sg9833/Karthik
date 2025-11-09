package com.example.studentclient.controller;

import com.example.studentclient.service.Session;
import com.example.studentclient.service.RestClient;
import com.example.studentclient.service.ApiException;
import com.example.studentclient.util.AlertUtil;
import com.example.studentclient.util.RequestHelper;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class CertificateUploadController {

    @FXML
    private TextField titleField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private ComboBox<String> categoryBox;

    @FXML
    private DatePicker datePicker;

    @FXML
    private Label fileLabel;

    @FXML
    private Label errorLabel;

    @FXML
    private Button submitButton;

    private File selectedFile;

    private final RestClient client = Session.getClient();

    @FXML
    public void initialize() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        categoryBox.getItems().addAll("Course", "Seminar", "Competition", "Other");
    }

    @FXML
    private void onChooseFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select certificate file");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Supported Files", "*.pdf", "*.PDF", "*.png", "*.PNG", "*.jpg", "*.JPG", "*.jpeg", "*.JPEG"),
                new FileChooser.ExtensionFilter("PDF Files", "*.pdf", "*.PDF"),
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.PNG", "*.jpg", "*.JPG", "*.jpeg", "*.JPEG")
        );
        File f = chooser.showOpenDialog(titleField.getScene().getWindow());
        if (f != null) {
            selectedFile = f;
            fileLabel.setText(f.getName());
        }
    }

    @FXML
    private void onCancel() {
        Stage stage = (Stage) titleField.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void onSubmit() {
        System.out.println("DEBUG: onSubmit() called");
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        String title = titleField.getText();
        String desc = descriptionArea.getText();
        String category = categoryBox.getValue();
        var date = datePicker.getValue();

        System.out.println("DEBUG: Title: " + title);
        System.out.println("DEBUG: Category: " + category);
        System.out.println("DEBUG: Date: " + date);
        System.out.println("DEBUG: Selected file: " + selectedFile);

        if (title == null || title.isBlank()) { 
            System.out.println("DEBUG: Title validation failed");
            showError("Title is required."); 
            return; 
        }
        if (category == null || category.isBlank()) { 
            System.out.println("DEBUG: Category validation failed");
            showError("Category is required."); 
            return; 
        }
        if (date == null) { 
            System.out.println("DEBUG: Date validation failed");
            showError("Achievement date is required."); 
            return; 
        }
        if (selectedFile == null || !selectedFile.exists()) { 
            System.out.println("DEBUG: File validation failed");
            showError("Please choose a certificate file to upload."); 
            return; 
        }

        System.out.println("DEBUG: All validations passed, disabling submit button");
        submitButton.setDisable(true);

        System.out.println("DEBUG: Starting RequestHelper.runWithRetry");
        RequestHelper.runWithRetry(() -> {
            System.out.println("DEBUG: Inside runWithRetry lambda, preparing upload");
            Map<String, String> fields = new HashMap<>();
            fields.put("title", title);
            fields.put("description", desc == null ? "" : desc);
            fields.put("category", category);
            fields.put("achievementDate", date.format(DateTimeFormatter.ISO_LOCAL_DATE));

            System.out.println("DEBUG: Calling client.uploadCertificate");
            System.out.println("DEBUG: Fields: " + fields);
            System.out.println("DEBUG: File: " + selectedFile.getAbsolutePath());
            
            JsonNode result = client.uploadCertificate(fields, selectedFile);
            System.out.println("DEBUG: Upload completed successfully, result: " + result);
            return result;
        }, resp -> {
            System.out.println("DEBUG: Success callback triggered");
            Platform.runLater(() -> {
                AlertUtil.showInfo("Upload", "Upload successful");
                Stage stage = (Stage) titleField.getScene().getWindow();
                stage.close();
                submitButton.setDisable(false);
            });
        }, ex -> {
            System.out.println("DEBUG: Error callback triggered: " + ex.getMessage());
            ex.printStackTrace();
            String msg = ex.getMessage();
            Platform.runLater(() -> {
                AlertUtil.showError("Upload failed", msg == null ? "Unknown error" : msg);
                showError("Upload failed: " + (msg == null ? "Unknown" : msg));
                submitButton.setDisable(false);
            });
        }, 2, 1000L);
        
        System.out.println("DEBUG: RequestHelper.runWithRetry call completed (running in background)");
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
