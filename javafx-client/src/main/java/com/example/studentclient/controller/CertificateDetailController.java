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
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

/**
 * Controller for certificate detail view. Load certificate by id and display metadata, preview, history,
 * and teacher approve/reject actions.
 */
public class CertificateDetailController {

    @FXML private ImageView previewImage;
    @FXML private WebView pdfView;

    @FXML private Label titleLabel;
    @FXML private TextArea descArea;
    @FXML private Label uploadedLabel;
    @FXML private Label statusLabel;

    @FXML private ListView<String> historyList;
    @FXML private TextArea commentArea;

    @FXML private Button downloadBtn;
    @FXML private Button approveBtn;
    @FXML private Button rejectBtn;
    @FXML private Button closeBtn;

    private final RestClient client = Session.getClient();
    private String certificateId;
    private String fileUrl;

    @FXML
    public void initialize() {
        // hide teacher controls by default
        boolean isTeacher = UserSession.isTeacher();
        approveBtn.setVisible(isTeacher);
        rejectBtn.setVisible(isTeacher);
        commentArea.setVisible(isTeacher);

        downloadBtn.setOnAction(e -> onDownload());
        approveBtn.setOnAction(e -> onApprove());
        rejectBtn.setOnAction(e -> onReject());
        closeBtn.setOnAction(e -> onClose());
    }

    public void setCertificateId(String id) {
        this.certificateId = id;
        loadCertificate();
    }

    private void loadCertificate() {
        RequestHelper.runWithRetry(() -> client.getJsonNode("/certificates/" + certificateId), dto -> {
            if (dto == null) {
                AlertUtil.showError("Not found", "Certificate not found");
                return;
            }
            populate(dto);
        }, ex -> {
            String msg = ex.getMessage();
            AlertUtil.showError("Load failed", msg == null ? "Unknown error" : msg);
        }, 2, 1000L);
    }

    private void populate(JsonNode dto) {
        titleLabel.setText(dto.path("title").asText("-"));
        descArea.setText(dto.path("description").asText(""));
        uploadedLabel.setText(dto.path("uploadedAt").asText(dto.path("createdAt").asText("")));
        statusLabel.setText(dto.path("approvalStatus").asText(dto.path("status").asText("")));

        // approval history
        historyList.getItems().clear();
        if (dto.has("approvals") && dto.get("approvals").isArray()) {
            for (JsonNode a : dto.get("approvals")) {
                String who = a.path("teacher").path("username").asText(a.path("teacherName").asText("Teacher"));
                String when = a.path("date").asText(a.path("createdAt").asText(""));
                String comment = a.path("comment").asText("");
                String line = String.format("%s — %s\n%s", who, when, comment);
                historyList.getItems().add(line);
            }
        } else if (dto.has("history") && dto.get("history").isArray()) {
            for (JsonNode a : dto.get("history")) historyList.getItems().add(a.asText());
        }

        // preview / file
        fileUrl = dto.path("fileDownloadUrl").asText(dto.path("fileUrl").asText(dto.path("fileName").asText("")));
        if (fileUrl != null && !fileUrl.isBlank()) {
            // if image extension, load into ImageView, otherwise show pdf placeholder and attempt to load via webview if possible
            String lower = fileUrl.toLowerCase();
            if (lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".gif")) {
                try {
                    Image im = new Image(fileUrl, true);
                    previewImage.setImage(im);
                    previewImage.setVisible(true);
                    pdfView.setVisible(false);
                } catch (Exception e) {
                    previewImage.setVisible(false);
                    pdfView.setVisible(false);
                }
            } else {
                // try to load PDF into webview by URL (may open external viewer instead)
                try {
                    WebEngine eng = pdfView.getEngine();
                    eng.load(fileUrl);
                    pdfView.setVisible(true);
                    previewImage.setVisible(false);
                } catch (Exception e) {
                    pdfView.setVisible(false);
                    previewImage.setVisible(false);
                }
            }
        }
    }

    private void onDownload() {
        if (fileUrl == null || fileUrl.isBlank()) {
            AlertUtil.showWarning("No file", "No file available");
            return;
        }
        try {
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(new URI(fileUrl));
            else new Alert(Alert.AlertType.INFORMATION, "Open this URL in browser: " + fileUrl).show();
        } catch (IOException | URISyntaxException e) {
            AlertUtil.showError("Open failed", e.getMessage());
        }
    }

    private void onApprove() {
        String comment = commentArea.getText();
        RequestHelper.runWithRetry(() -> client.postJsonNode("/certificates/" + certificateId + "/approve", Map.of("comment", comment == null ? "" : comment)), resp -> {
            AlertUtil.showInfo("Approved", "Certificate approved");
            loadCertificate();
        }, ex -> {
            AlertUtil.showError("Approve failed", ex.getMessage());
        }, 2, 1000L);
    }

    private void onReject() {
        String comment = commentArea.getText();
        RequestHelper.runWithRetry(() -> client.postJsonNode("/certificates/" + certificateId + "/reject", Map.of("reason", comment == null ? "" : comment)), resp -> {
            AlertUtil.showInfo("Rejected", "Certificate rejected");
            loadCertificate();
        }, ex -> {
            AlertUtil.showError("Reject failed", ex.getMessage());
        }, 2, 1000L);
    }

    private void onClose() {
        Stage s = (Stage) closeBtn.getScene().getWindow();
        s.close();
    }
}
