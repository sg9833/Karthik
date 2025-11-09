package com.example.studentclient.controller;

import com.example.studentclient.service.RestClient;
import com.example.studentclient.service.Session;
import com.example.studentclient.service.UserSession;
import com.example.studentclient.service.ApiException;
import com.example.studentclient.util.AlertUtil;
import com.example.studentclient.util.RequestHelper;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Profile screen controller. Allows viewing/updating name/email, changing password, and uploading avatar.
 */
public class ProfileController {

    @FXML private ImageView avatarView;
    @FXML private Button uploadPicBtn;
    @FXML private Label avatarMsg;

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private Button saveProfileBtn;

    @FXML private PasswordField currentPassField;
    @FXML private PasswordField newPassField;
    @FXML private PasswordField confirmPassField;
    @FXML private Button changePassBtn;

    @FXML private Button closeBtn;
    @FXML private Label statusLabel;

    private final RestClient client = Session.getClient();
    private JsonNode currentUser;

    @FXML
    public void initialize() {
        currentUser = Session.getCurrentUser();
        if (currentUser != null) {
            nameField.setText(currentUser.path("name").asText(currentUser.path("fullName").asText("")));
            emailField.setText(currentUser.path("email").asText(""));
            String avatar = currentUser.path("avatarUrl").asText(currentUser.path("avatar").asText(""));
            if (avatar != null && !avatar.isBlank()) {
                try { avatarView.setImage(new Image(avatar, true)); } catch (Exception ignored) {}
            }
        }

        uploadPicBtn.setOnAction(e -> onUploadPicture());
        saveProfileBtn.setOnAction(e -> onSaveProfile());
        changePassBtn.setOnAction(e -> onChangePassword());
        closeBtn.setOnAction(e -> ((Stage) closeBtn.getScene().getWindow()).close());
    }

    private void onUploadPicture() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choose profile picture");
        fc.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = fc.showOpenDialog(uploadPicBtn.getScene().getWindow());
        if (file == null) return;

        avatarMsg.setText("Uploading...");
        RequestHelper.runWithRetry(() -> {
            String id = currentUser != null ? currentUser.path("id").asText(currentUser.path("userId").asText("")) : "";
            return client.postMultipart("/users/" + id + "/avatar", null, file, "file");
        }, resp -> {
            avatarMsg.setText("Uploaded");
            if (resp != null && resp.has("avatarUrl")) avatarView.setImage(new Image(resp.get("avatarUrl").asText(), true));
        }, ex -> {
            avatarMsg.setText("Upload failed: " + (ex.getMessage() == null ? "Unknown" : ex.getMessage()));
            AlertUtil.showError("Upload failed", ex.getMessage());
        }, 2, 1000L);
    }

    private void onSaveProfile() {
        String name = nameField.getText();
        String email = emailField.getText();
        if (name == null || name.isBlank() || email == null || email.isBlank()) {
            statusLabel.setText("Name and email are required.");
            return;
        }
        statusLabel.setText("Saving...");
        RequestHelper.runWithRetry(() -> {
            String id = currentUser != null ? currentUser.path("id").asText(currentUser.path("userId").asText("")) : "";
            Map<String, String> body = new HashMap<>();
            body.put("name", name);
            body.put("email", email);
            return client.putJsonNode("/users/" + id, body);
        }, resp -> {
            statusLabel.setText("Profile updated");
            try { Session.setCurrentUser(client.getCurrentUser()); } catch (Exception ignored) {}
        }, ex -> {
            statusLabel.setText("Save failed: " + (ex.getMessage() == null ? "Unknown" : ex.getMessage()));
            AlertUtil.showError("Save failed", ex.getMessage());
        }, 2, 1000L);
    }

    private void onChangePassword() {
        String current = currentPassField.getText();
        String nw = newPassField.getText();
        String confirm = confirmPassField.getText();
        if (current == null || current.isBlank() || nw == null || nw.isBlank() || confirm == null || confirm.isBlank()) {
            statusLabel.setText("Please fill all password fields.");
            return;
        }
        if (!nw.equals(confirm)) { statusLabel.setText("New passwords do not match."); return; }
        statusLabel.setText("Changing password...");
        RequestHelper.runWithRetry(() -> {
            String id = currentUser != null ? currentUser.path("id").asText(currentUser.path("userId").asText("")) : "";
            Map<String, String> body = new HashMap<>();
            body.put("currentPassword", current);
            body.put("newPassword", nw);
            return client.postJsonNode("/users/" + id + "/password", body);
        }, resp -> {
            statusLabel.setText("Password changed successfully.");
            AlertUtil.showInfo("Password", "Password changed successfully.");
        }, ex -> {
            statusLabel.setText("Password change failed: " + (ex.getMessage() == null ? "Unknown" : ex.getMessage()));
            AlertUtil.showError("Password change failed", ex.getMessage());
        }, 2, 1000L);
    }
}
