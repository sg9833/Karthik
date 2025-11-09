package com.example.studentclient.controller;

import com.example.studentclient.service.RestClient;
import com.example.studentclient.service.Session;
import com.example.studentclient.service.UserSession;
import com.example.studentclient.service.ApiException;
import com.example.studentclient.ui.SceneManager;
import com.example.studentclient.util.AlertUtil;
import com.example.studentclient.util.RequestHelper;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.application.Platform;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorLabel;

    private final RestClient client = Session.getClient();

    @FXML
    public void initialize() {
        errorLabel.setText("");
    }

    @FXML
    private void onLoginClicked() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        loginButton.setDisable(true);
        errorLabel.setText("Signing in...");

        RequestHelper.runWithRetry(() -> {
            // perform login and return current user node
            client.login(username, password);
            JsonNode me = client.getCurrentUser();
            Session.setCurrentUser(me);
            return me;
        }, me -> {
            // success on FX thread
            navigateToDashboard(me);
            loginButton.setDisable(false);
        }, ex -> {
            // error on FX thread
            String msg = ex.getMessage();
            AlertUtil.showError("Login failed", msg == null ? "Unknown error" : msg);
            errorLabel.setText("Login failed: " + (msg == null ? "Unknown" : msg));
            loginButton.setDisable(false);
        }, 2, 1000L);
    }

    private void navigateToDashboard(JsonNode me) {
        try {
            // route based on role
            System.out.println("DEBUG: User data: " + me);
            System.out.println("DEBUG: isAdmin? " + UserSession.isAdmin());
            System.out.println("DEBUG: isTeacher? " + UserSession.isTeacher());
            System.out.println("DEBUG: isStudent? " + UserSession.isStudent());
            
            if (UserSession.isAdmin()) {
                System.out.println("DEBUG: Loading AdminDashboard...");
                SceneManager.getInstance().switchToAdmin();
            } else if (UserSession.isTeacher()) {
                System.out.println("DEBUG: Loading TeacherDashboard...");
                SceneManager.getInstance().switchToTeacherDashboard();
            } else {
                System.out.println("DEBUG: Loading StudentDashboard...");
                SceneManager.getInstance().switchToStudentDashboard();
            }
            System.out.println("DEBUG: Dashboard loaded successfully");
        } catch (IOException e) {
            e.printStackTrace();
            String msg = "Failed to open dashboard: " + e.getMessage();
            System.err.println("ERROR: " + msg);
            errorLabel.setText(msg);
            AlertUtil.showError("Dashboard Error", msg);
        } catch (Exception e) {
            e.printStackTrace();
            String msg = "Unexpected error: " + e.getMessage();
            System.err.println("ERROR: " + msg);
            errorLabel.setText(msg);
            AlertUtil.showError("Dashboard Error", msg);
        }
    }
}
