package com.example.studentclient.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.function.Consumer;

/**
 * Reusable certificate node UI component.
 * - Shows icon, title, date and a status indicator
 * - Applies style classes based on status: approved/pending/rejected
 * - Hover effects and click handling supported
 * - Draggable: updates layoutX/layoutY while dragging
 */
public class CertificateNode extends StackPane {
    private final SimpleStringProperty id = new SimpleStringProperty();
    private final Label titleLabel = new Label();
    private final Label dateLabel = new Label();
    private final Circle statusDot = new Circle(6);
    private final ImageView icon = new ImageView();
    private Consumer<CertificateNode> onClick;

    // dragging
    private double mouseAnchorX;
    private double mouseAnchorY;

    public CertificateNode(String id, String title, String date, String status) {
        this.id.set(id);
        getStyleClass().add("certificate-node");

        icon.setFitWidth(48);
        icon.setFitHeight(48);
        // default icon (simple circle if no image)
        Circle defaultIcon = new Circle(22, Color.web("#4facfe"));

        titleLabel.setText(title == null ? "Untitled" : title);
        titleLabel.getStyleClass().add("certificate-title");
        dateLabel.setText(date == null ? "" : date);
        dateLabel.getStyleClass().add("certificate-date");
        statusDot.getStyleClass().add("status-dot");

        VBox v = new VBox(6);
        v.setAlignment(Pos.CENTER);
        if (icon.getImage() != null) v.getChildren().add(icon); else v.getChildren().add(defaultIcon);
        v.getChildren().addAll(titleLabel, dateLabel, statusDot);

        getChildren().add(v);
        setPrefWidth(140);
        setPrefHeight(120);

        applyStatusStyle(status);

        // hover effect
        setOnMouseEntered(e -> { setScaleX(1.05); setScaleY(1.05); setCursor(Cursor.HAND); });
        setOnMouseExited(e -> { setScaleX(1.0); setScaleY(1.0); setCursor(Cursor.DEFAULT); });

        // click
        addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
            if (onClick != null) onClick.accept(this);
            e.consume();
        });

        // draggable
        addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            mouseAnchorX = e.getSceneX() - getLayoutX();
            mouseAnchorY = e.getSceneY() - getLayoutY();
            toFront();
            e.consume();
        });
        addEventHandler(MouseEvent.MOUSE_DRAGGED, e -> {
            double nx = e.getSceneX() - mouseAnchorX;
            double ny = e.getSceneY() - mouseAnchorY;
            setLayoutX(nx);
            setLayoutY(ny);
            e.consume();
        });
    }

    public String getCertificateId() { return id.get(); }
    public void setOnNodeClick(Consumer<CertificateNode> c) { this.onClick = c; }

    public void applyStatusStyle(String status) {
        getStyleClass().removeAll("approved", "pending", "rejected");
        String s = status == null ? "PENDING" : status.toUpperCase();
        switch (s) {
            case "APPROVED":
            case "APPROVED_BY_TEACHER":
                getStyleClass().add("approved");
                statusDot.setFill(Color.web("#2ecc71"));
                break;
            case "REJECTED":
                getStyleClass().add("rejected");
                statusDot.setFill(Color.web("#e74c3c"));
                break;
            default:
                getStyleClass().add("pending");
                statusDot.setFill(Color.web("#f39c12"));
                break;
        }
    }

    public void setIconImage(Image image) { if (image != null) icon.setImage(image); }
    public String getTitle() { return titleLabel.getText(); }
    public void setTitle(String t) { titleLabel.setText(t); }
    public String getDate() { return dateLabel.getText(); }
    public void setDate(String d) { dateLabel.setText(d); }
}
