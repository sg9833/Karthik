package com.example.studentclient.controller;

import com.example.studentclient.service.RestClient;
import com.example.studentclient.ui.SceneManager;
import com.example.studentclient.service.UserSession;
import com.example.studentclient.service.Session;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.animation.FadeTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * TimelineController
 * <p>
 * Renders a horizontal timeline of certificates grouped by year or category.
 * Includes milestone markers and entry animations.
 */
public class TimelineController {

    @FXML private ScrollPane scrollPane;
    @FXML private HBox timelineBox;
    @FXML private ComboBox<String> groupBy;

    private final RestClient client = Session.getClient();
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    public void initialize() {
        groupBy.getItems().addAll("Year", "Category");
        groupBy.setValue("Year");
        groupBy.setOnAction(e -> loadTimeline());

        // small UX: allow dragging the timeline with mouse drag
        enableDragScroll();

        // load initial timeline
        loadTimeline();
    }

    private void enableDragScroll() {
        final Object[] drag = new Object[2]; // store lastX
        timelineBox.addEventFilter(MouseEvent.MOUSE_PRESSED, ev -> {
            drag[0] = ev.getSceneX();
            timelineBox.setCursor(Cursor.CLOSED_HAND);
        });
        timelineBox.addEventFilter(MouseEvent.MOUSE_RELEASED, ev -> timelineBox.setCursor(Cursor.DEFAULT));
        timelineBox.addEventFilter(MouseEvent.MOUSE_DRAGGED, ev -> {
            if (drag[0] != null) {
                double last = (double) drag[0];
                double delta = last - ev.getSceneX();
                double width = timelineBox.getWidth();
                if (width > 0) {
                    double h = scrollPane.getHvalue() + delta / width;
                    scrollPane.setHvalue(Math.max(0, Math.min(1, h)));
                }
                drag[0] = ev.getSceneX();
            }
        });
    }

    @FXML
    public void onBackClicked() {
        try {
            SceneManager.getInstance().switchToStudentDashboard();
        } catch (Exception e) {
            // fallback: print and ignore
            e.printStackTrace();
        }
    }

    /**
     * Load certificates and build the timeline UI grouped per selection.
     * Uses a simple milestone rule: certificates with category containing 'capstone' or 'major'
     * or with an explicit property 'isMilestone' (case-insensitive) are treated as milestones.
     */
    @FXML
    public void loadTimeline() {
        timelineBox.getChildren().clear();

        // Run network on background thread
        new Thread(() -> {
            try {
                JsonNode me = UserSession.getCurrentUser();
                if (me == null) return;
                String studentId = me.has("id") ? me.get("id").asText() : me.path("userId").asText("");
                if (studentId == null || studentId.isBlank()) return;
                JsonNode arr = client.getJsonNode("/certificates/student/" + studentId);

                if (arr == null || !arr.isArray()) {
                    return;
                }

                List<JsonNode> items = new ArrayList<>();
                arr.forEach(items::add);

                String group = groupBy.getValue();
                Map<String, List<JsonNode>> grouped;

                if ("Category".equals(group)) {
                    grouped = items.stream().collect(Collectors.groupingBy(n -> {
                        JsonNode c = n.get("category");
                        return c == null || c.isNull() ? "Uncategorized" : c.asText();
                    }, TreeMap::new, Collectors.toList()));
                } else {
                    // Year grouping
                    grouped = items.stream().collect(Collectors.groupingBy(n -> {
                        JsonNode dateNode = n.get("achievementDate");
                        if (dateNode == null || dateNode.isNull() || dateNode.asText().isEmpty()) {
                            dateNode = n.get("uploadDate");
                        }
                        try {
                            LocalDate d = LocalDate.parse(dateNode.asText(), dtf);
                            return String.valueOf(d.getYear());
                        } catch (Exception ex) {
                            return "Unknown";
                        }
                    }, TreeMap::new, Collectors.toList()));
                }

                // Ensure chronological order for years (TreeMap sorts keys)

                List<javafx.scene.Node> columns = new ArrayList<>();

                for (Map.Entry<String, List<JsonNode>> e : grouped.entrySet()) {
                    String key = e.getKey();
                    List<JsonNode> groupList = e.getValue();

                    // sort certificates in group by date ascending
                    groupList.sort(Comparator.comparing(n -> {
                        JsonNode d = n.hasNonNull("achievementDate") ? n.get("achievementDate") : n.get("uploadDate");
                        try { return LocalDate.parse(d.asText(), dtf); } catch (Exception ex) { return LocalDate.of(1970,1,1); }
                    }));

                    VBox col = new VBox(12);
                    col.setPrefWidth(220);
                    Label yearLabel = new Label(key);
                    yearLabel.setFont(Font.font(18));
                    yearLabel.setWrapText(true);
                    yearLabel.setTextAlignment(TextAlignment.CENTER);
                    col.getChildren().add(yearLabel);

                    VBox.setVgrow(yearLabel, Priority.NEVER);

                                            for (JsonNode cert : groupList) {
                                                VBox itemBox = createCertificateNode(cert);
                                                col.getChildren().add(itemBox);
                                            }

                    columns.add(col);
                }

                // Add to UI with animation
                Platform.runLater(() -> {
                    timelineBox.getChildren().addAll(columns);

                    // simple sequential entry animation
                    List<javafx.animation.Transition> transitions = new ArrayList<>();
                    double delay = 0;
                    for (javafx.scene.Node c : timelineBox.getChildren()) {
                        TranslateTransition tt = new TranslateTransition(Duration.millis(350), c);
                        tt.setFromY(20);
                        tt.setToY(0);
                        tt.setDelay(Duration.millis(delay));
                        FadeTransition ft = new FadeTransition(Duration.millis(350), c);
                        ft.setFromValue(0);
                        ft.setToValue(1);
                        ft.setDelay(Duration.millis(delay));
                        transitions.add(tt);
                        transitions.add(ft);
                        delay += 80;
                    }
                    SequentialTransition seq = new SequentialTransition();
                    seq.getChildren().addAll(transitions);
                    seq.play();
                });

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private VBox createCertificateNode(JsonNode cert) {
        VBox box = new VBox(4);
        box.setPrefWidth(200);
        box.setStyle("-fx-padding:6; -fx-background-color: transparent;");

        // Title
        String title = cert.hasNonNull("title") ? cert.get("title").asText() : "Untitled";
        Label t = new Label(title);
        t.setWrapText(true);
        t.setStyle("-fx-font-weight: bold;");

        // Date
        String dateText = "";
        try {
            JsonNode d = cert.hasNonNull("achievementDate") ? cert.get("achievementDate") : cert.get("uploadDate");
            dateText = d != null && !d.isNull() ? d.asText() : "";
        } catch (Exception ignored) {}
        Label dateLabel = new Label(dateText);
        dateLabel.setStyle("-fx-text-fill: #666666; -fx-font-size: 11;");

        // Marker
        boolean milestone = isMilestone(cert);
        Circle marker = new Circle(milestone ? 10 : 6);
        marker.setFill(milestone ? Color.web("#ff6f61") : Color.web("#4a90e2"));

        HBox row = new HBox(8);
        row.getChildren().addAll(marker, new VBox(t, dateLabel));

        // click opens detail (open CertificateDetail dialog)
        final JsonNode certRef = cert;
        final String titleRef = title;
        final String dateRef = dateText;
        row.setOnMouseClicked(evt -> {
            try {
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/CertificateDetail.fxml"));
                javafx.scene.Parent root = loader.load();
                CertificateDetailController ctrl = loader.getController();
                String cid = certRef.hasNonNull("id") ? certRef.get("id").asText() : certRef.path("certificateId").asText("");
                if (cid == null || cid.isBlank()) cid = certRef.path("id").asText("");
                if (cid == null || cid.isBlank()) {
                    // fallback: show quick details
                    javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION, titleRef + "\n" + dateRef);
                    a.show();
                    return;
                }
                ctrl.setCertificateId(cid);
                javafx.stage.Stage dialog = new javafx.stage.Stage();
                dialog.initOwner(row.getScene().getWindow());
                dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                dialog.setTitle("Certificate Details");
                
                // Set proper dialog size
                javafx.scene.Scene scene = new javafx.scene.Scene(root, 1100, 850);
                scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
                dialog.setScene(scene);
                
                // Set minimum size and make resizable
                dialog.setMinWidth(1000);
                dialog.setMinHeight(750);
                dialog.setResizable(true);
                
                dialog.showAndWait();
            } catch (Exception ex) {
                ex.printStackTrace();
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR, "Failed to open detail: " + ex.getMessage());
                a.show();
            }
        });

        box.getChildren().add(row);
        return box;
    }

    private boolean isMilestone(JsonNode cert) {
        // rules: explicit isMilestone flag OR category contains capstone/major OR title contains capstone
        if (cert.hasNonNull("isMilestone") && cert.get("isMilestone").asBoolean(false)) return true;
        String cat = cert.hasNonNull("category") ? cert.get("category").asText("") : "";
        String title = cert.hasNonNull("title") ? cert.get("title").asText("") : "";
        String combined = (cat + " " + title).toLowerCase();
        return combined.contains("capstone") || combined.contains("major") || combined.contains("milestone");
    }

}
