package com.example.studentclient.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Simple Scene manager to switch between screens and manage back navigation.
 */
public class SceneManager {
    private static SceneManager instance;
    private Stage primaryStage;
    private final Deque<String> history = new ArrayDeque<>();

    private SceneManager(Stage stage) {
        this.primaryStage = stage;
    }

    public static void init(Stage stage) {
        instance = new SceneManager(stage);
    }

    public static SceneManager getInstance() {
        return instance;
    }

    private void load(String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();
        
        // Set proper window size based on page type
        double width = 1400;
        double height = 900;
        
        // Login page gets smaller size
        if (fxmlPath.contains("login.fxml")) {
            width = 500;
            height = 600;
        }
        // Dialogs and detail views get medium size
        else if (fxmlPath.contains("Profile.fxml") || 
                 fxmlPath.contains("CertificateDetail.fxml") ||
                 fxmlPath.contains("CertificateApproval.fxml")) {
            width = 1000;
            height = 800;
        }
        // Statistics and graphs get large size
        else if (fxmlPath.contains("statistics.fxml") || 
                 fxmlPath.contains("AchievementGraph.fxml") ||
                 fxmlPath.contains("TimelineView.fxml")) {
            width = 1600;
            height = 900;
        }
        
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        primaryStage.setScene(scene);
        
        // Center the window on screen
        primaryStage.centerOnScreen();
    }

    private void pushHistory(String fxmlPath) {
        if (fxmlPath != null) history.push(fxmlPath);
    }

    public void switchToLogin() throws IOException {
        pushHistory("/fxml/login.fxml");
        load("/fxml/login.fxml");
    }

    public void switchToStudentDashboard() throws IOException {
        pushHistory("/fxml/student_dashboard.fxml");
        load("/fxml/student_dashboard.fxml");
    }

    public void switchToTeacherDashboard() throws IOException {
        pushHistory("/fxml/TeacherDashboard.fxml");
        load("/fxml/TeacherDashboard.fxml");
    }

    public void switchToStatistics() throws IOException {
        pushHistory("/fxml/statistics.fxml");
        load("/fxml/statistics.fxml");
    }
    
        public void switchToTimeline() throws IOException {
            pushHistory("/fxml/TimelineView.fxml");
            load("/fxml/TimelineView.fxml");
        }

    public void switchToAdmin() throws IOException {
        pushHistory("/fxml/admin_dashboard.fxml");
        load("/fxml/admin_dashboard.fxml");
    }

    public void goBack() throws IOException {
        // pop current
        if (!history.isEmpty()) history.pop();
        if (!history.isEmpty()) {
            String prev = history.pop();
            load(prev);
        }
    }

    public void logout() throws IOException {
        // clear history and go to login
        history.clear();
        switchToLogin();
    }
}
