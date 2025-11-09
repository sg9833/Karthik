package com.example.studentclient.util;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Helper to run background requests with retry, a simple blocking progress UI, logging and error callbacks.
 */
public final class RequestHelper {
    private static final Logger logger = Logger.getLogger(RequestHelper.class.getName());

    private RequestHelper() {}

    /**
     * Run work on a background thread with retries. Shows a simple modal ProgressIndicator while running.
     * onSuccess and onError are executed on the JavaFX Application Thread.
     */
    public static <T> void runWithRetry(Callable<T> work,
                                        Consumer<T> onSuccess,
                                        Consumer<Exception> onError,
                                        int maxRetries,
                                        long delayMillis) {

        // create and show progress stage on FX thread
        final Stage[] progressStage = new Stage[1];
        Platform.runLater(() -> {
            ProgressIndicator pi = new ProgressIndicator();
            StackPane root = new StackPane(pi);
            root.setStyle("-fx-padding:20; -fx-background-color: rgba(0,0,0,0.0);");
            Scene scene = new Scene(root);
            Stage stage = new Stage(StageStyle.TRANSPARENT);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            progressStage[0] = stage;
            try {
                stage.show();
            } catch (Exception e) {
                logger.log(Level.WARNING, "Could not show progress stage", e);
            }
        });

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                Exception lastEx = null;
                T result = null;
                for (int attempt = 1; attempt <= Math.max(1, maxRetries); attempt++) {
                    try {
                        result = work.call();
                        lastEx = null;
                        break;
                    } catch (Exception e) {
                        lastEx = e;
                        logger.log(Level.WARNING, String.format("Request attempt %d failed: %s", attempt, e.getMessage()), e);
                        if (attempt < maxRetries) {
                            try { Thread.sleep(delayMillis); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); break; }
                        }
                    }
                }

                final T finalResult = result;
                final Exception finalEx = lastEx;

                Platform.runLater(() -> {
                    // hide progress
                    try {
                        if (progressStage[0] != null) progressStage[0].close();
                    } catch (Exception ignored) {}

                    if (finalEx == null) {
                        try { if (onSuccess != null) onSuccess.accept(finalResult); } catch (Exception e) { logger.log(Level.SEVERE, "onSuccess handler error", e); }
                    } else {
                        try { if (onError != null) onError.accept(finalEx); } catch (Exception e) { logger.log(Level.SEVERE, "onError handler error", e); }
                    }
                });

                return null;
            }
        };

        Thread th = new Thread(task, "request-helper-thread");
        th.setDaemon(true);
        th.start();
    }
}
