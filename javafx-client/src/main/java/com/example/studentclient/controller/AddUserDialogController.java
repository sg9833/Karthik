package com.example.studentclient.controller;

import com.example.studentclient.service.Session;
import com.example.studentclient.service.RestClient;
import com.example.studentclient.util.AlertUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

public class AddUserDialogController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField fullNameField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private Label errorLabel;

    private final RestClient client = Session.getClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private Runnable onSuccessCallback;

    @FXML
    public void initialize() {
        // Setup role options
        roleComboBox.setItems(FXCollections.observableArrayList("STUDENT", "TEACHER", "ADMIN"));
        roleComboBox.setValue("STUDENT"); // Default role
    }

    public void setOnSuccessCallback(Runnable callback) {
        this.onSuccessCallback = callback;
    }

    @FXML
    private void onCancel() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void onSubmit() {
        // Clear previous errors
        hideError();

        // Get form values
        String username = usernameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String fullName = fullNameField.getText();
        String role = roleComboBox.getValue();

        // Validate inputs
        if (username == null || username.trim().isEmpty()) {
            showError("Username is required");
            return;
        }
        
        if (username.length() < 3) {
            showError("Username must be at least 3 characters long");
            return;
        }

        if (email == null || email.trim().isEmpty()) {
            showError("Email is required");
            return;
        }
        
        if (!isValidEmail(email)) {
            showError("Please enter a valid email address");
            return;
        }

        if (password == null || password.trim().isEmpty()) {
            showError("Password is required");
            return;
        }
        
        if (!isValidPassword(password)) {
            showError("Password must be at least 8 characters and include uppercase, lowercase, number and special character");
            return;
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            showError("Full name is required");
            return;
        }

        if (role == null || role.trim().isEmpty()) {
            showError("Role is required");
            return;
        }

        // Create user data
        Map<String, Object> userData = new HashMap<>();
        userData.put("username", username.trim());
        userData.put("email", email.trim());
        userData.put("password", password);
        userData.put("fullName", fullName.trim());
        userData.put("role", role);

        // Show loading state
        Button submitBtn = (Button) errorLabel.getScene().lookup(".button");
        
        // Submit to backend
        new Thread(() -> {
            try {
                System.out.println("Creating new user: " + username);
                
                // Call the registration endpoint
                JsonNode response = client.postJsonNode("/auth/register", userData);
                
                Platform.runLater(() -> {
                    if (response != null && response.has("token")) {
                        // Success
                        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                        successAlert.setTitle("Success");
                        successAlert.setHeaderText("User Created");
                        successAlert.setContentText("User '" + username + "' has been created successfully!");
                        successAlert.showAndWait();
                        
                        // Call success callback to refresh the user list
                        if (onSuccessCallback != null) {
                            onSuccessCallback.run();
                        }
                        
                        // Close dialog
                        Stage stage = (Stage) usernameField.getScene().getWindow();
                        stage.close();
                    } else {
                        showError("Failed to create user. Please try again.");
                    }
                });
                
            } catch (Exception e) {
                Platform.runLater(() -> {
                    String errorMsg = e.getMessage();
                    if (errorMsg != null && errorMsg.contains("already exists")) {
                        showError("Username or email already exists. Please use different values.");
                    } else if (errorMsg != null && errorMsg.contains("400")) {
                        showError("Invalid input. Please check all fields and try again.");
                    } else if (errorMsg != null && errorMsg.contains("401")) {
                        showError("Unauthorized. Please login again.");
                    } else {
                        showError("Failed to create user: " + (errorMsg != null ? errorMsg : "Unknown error"));
                    }
                    System.err.println("Error creating user: " + e.getMessage());
                    e.printStackTrace();
                });
            }
        }).start();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    private boolean isValidPassword(String password) {
        if (password.length() < 8) {
            return false;
        }
        
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }
        
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }
}
