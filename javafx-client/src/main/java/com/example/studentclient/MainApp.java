package com.example.studentclient;

import javafx.application.Application;
import com.example.studentclient.ui.SceneManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        // initialize SceneManager then show login
        SceneManager.init(primaryStage);
        primaryStage.setTitle("Student Certificate Management System");
        
        // Set minimum window size to prevent it from being too small
        primaryStage.setMinWidth(500);
        primaryStage.setMinHeight(600);
        
        // Make window resizable
        primaryStage.setResizable(true);
        
        // delegate loading to SceneManager so history and styling are consistent
        SceneManager.getInstance().switchToLogin();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
