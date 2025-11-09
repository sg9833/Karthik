package com.example.studentclient.controller;

import com.example.studentclient.service.Session;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.concurrent.Task;
import com.example.studentclient.service.RestClient;
import com.example.studentclient.service.Session;
import com.example.studentclient.service.ApiException;
import com.example.studentclient.util.RequestHelper;
import com.example.studentclient.util.AlertUtil;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;

import java.util.ArrayList;
import java.util.List;
import java.io.IOException;

public class DashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label roleLabel;

    @FXML
    private Button notifButton;

    @FXML
    private Label notifBadge;

    private final RestClient client = Session.getClient();

    @FXML
    public void initialize() {
        JsonNode user = Session.getCurrentUser();
        if (user != null) {
            String name = user.has("username") ? user.get("username").asText() : user.path("name").asText("User");
            welcomeLabel.setText("Welcome, " + name + "!");
            if (user.has("role")) roleLabel.setText("Role: " + user.get("role").asText());
            else if (user.has("roles")) roleLabel.setText("Roles: " + user.get("roles").toString());
        } else {
            welcomeLabel.setText("Welcome!");
        }
        loadNotifications();
    }

    private void loadNotifications() {
        RequestHelper.runWithRetry(() -> client.getUnreadNotifications(), n -> {
            int count = 0; if (n != null && n.isArray()) count = n.size(); notifBadge.setText(String.valueOf(count)); notifBadge.setVisible(count > 0);
        }, ex -> {
            // ignore failures for badge updates but log via alert if needed
        }, 2, 1000L);
    }
}
