package com.example.studentclient.controller;

import com.example.studentclient.service.Session;
import com.example.studentclient.service.UserSession;
import com.example.studentclient.ui.SceneManager;
import com.example.studentclient.service.RestClient;
import com.example.studentclient.service.ApiException;
import com.example.studentclient.util.RequestHelper;
import com.example.studentclient.util.AlertUtil;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TeacherDashboardController {

    @FXML
    private TableView<PendingRow> pendingTable;

    @FXML
    private TableColumn<PendingRow, String> colStudent;

    @FXML
    private TableColumn<PendingRow, String> colTitle;

    @FXML
    private TableColumn<PendingRow, String> colDate;

    @FXML
    private TableColumn<PendingRow, String> colCategory;

    @FXML
    private TableColumn<PendingRow, Void> colActions;

    @FXML
    private ListView<JsonNode> studentsList;

    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> categoryFilter;
    @FXML
    private DatePicker startDate;
    @FXML
    private DatePicker endDate;

    @FXML
    private javafx.scene.control.Button notifButton;

    @FXML
    private javafx.scene.control.Label notifBadge;

    // Navigation buttons
    @FXML
    private Button navOverview;
    @FXML
    private Button navPending;
    @FXML
    private Button navStudents;
    @FXML
    private Button navStats;

    // Page containers
    @FXML
    private ScrollPane overviewPage;
    @FXML
    private ScrollPane pendingPage;
    @FXML
    private ScrollPane studentsPage;
    @FXML
    private ScrollPane statsPage;

    // Overview page elements
    @FXML
    private Label overviewPending;
    @FXML
    private Label overviewApproved;
    @FXML
    private Label overviewStudents;
    @FXML
    private Label overviewWeekly;
    @FXML
    private TableView<PendingRow> overviewRecentTable;
    @FXML
    private TableColumn<PendingRow, String> overviewColStudent;
    @FXML
    private TableColumn<PendingRow, String> overviewColTitle;
    @FXML
    private TableColumn<PendingRow, String> overviewColDate;
    @FXML
    private TableColumn<PendingRow, String> overviewColStatus;

    // Pending page elements
    @FXML
    private Label pendingCountLabel;

    // Students page elements
    @FXML
    private Label studentsCountLabel;
    
    // Statistics page elements
    @FXML
    private Label statsTotalCerts;
    @FXML
    private Label statsApproved;
    @FXML
    private Label statsPending;
    @FXML
    private Label statsRejected;
    @FXML
    private TableView<CategoryStats> statsCategoryTable;
    @FXML
    private TableColumn<CategoryStats, String> statsCategoryCol;
    @FXML
    private TableColumn<CategoryStats, String> statsCategoryCountCol;
    @FXML
    private TableColumn<CategoryStats, String> statsCategoryApprovedCol;
    @FXML
    private TableColumn<CategoryStats, String> statsCategoryPendingCol;
    @FXML
    private TableColumn<CategoryStats, String> statsCategoryRejectedCol;
    @FXML
    private TableView<StudentStats> statsStudentTable;
    @FXML
    private TableColumn<StudentStats, String> statsStudentNameCol;
    @FXML
    private TableColumn<StudentStats, String> statsStudentTotalCol;
    @FXML
    private TableColumn<StudentStats, String> statsStudentApprovedCol;
    @FXML
    private TableColumn<StudentStats, String> statsStudentPendingCol;
    @FXML
    private TableView<PendingRow> statsRecentTable;
    @FXML
    private TableColumn<PendingRow, String> statsRecentDateCol;
    @FXML
    private TableColumn<PendingRow, String> statsRecentStudentCol;
    @FXML
    private TableColumn<PendingRow, String> statsRecentTitleCol;
    @FXML
    private TableColumn<PendingRow, String> statsRecentStatusCol;

    private final RestClient client = Session.getClient();
    private final ObservableList<PendingRow> pendingData = FXCollections.observableArrayList();
    private final ObservableList<JsonNode> studentsData = FXCollections.observableArrayList();
    private FilteredList<PendingRow> filteredPending;

    @FXML
    public void initialize() {
        // Setup pending table columns with formatted dates
        colStudent.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));
        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(formatDate(c.getValue().getDate())));
        colCategory.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));

        // Setup overview table columns with formatted dates
        if (overviewColStudent != null) overviewColStudent.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));
        if (overviewColTitle != null) overviewColTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        if (overviewColDate != null) overviewColDate.setCellValueFactory(c -> new SimpleStringProperty(formatDate(c.getValue().getDate())));
        if (overviewColStatus != null) overviewColStatus.setCellValueFactory(c -> new SimpleStringProperty("PENDING"));

        filteredPending = new FilteredList<>(pendingData, p -> true);
        SortedList<PendingRow> sorted = new SortedList<>(filteredPending);
        sorted.comparatorProperty().bind(pendingTable.comparatorProperty());
        pendingTable.setItems(sorted);
        studentsList.setItems(studentsData);

        setupActionsColumn();

        studentsList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(JsonNode item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item.has("username") ? item.get("username").asText() : item.path("name").asText("Student"));
            }
        });

        studentsList.getSelectionModel().selectedItemProperty().addListener((obs, oldS, newS) -> {
            if (newS != null) {
                String id = newS.has("id") ? newS.get("id").asText() : newS.path("userId").asText("");
                if (!id.isBlank()) showStudentGraph(id);
            }
        });

        // wire filters
        if (searchField != null) searchField.textProperty().addListener((obs, o, n) -> applyFilters());
        if (categoryFilter != null) categoryFilter.valueProperty().addListener((obs, o, n) -> applyFilters());
        if (startDate != null) startDate.valueProperty().addListener((obs, o, n) -> applyFilters());
        if (endDate != null) endDate.valueProperty().addListener((obs, o, n) -> applyFilters());

        // Setup statistics tables
        if (statsCategoryCol != null) statsCategoryCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));
        if (statsCategoryCountCol != null) statsCategoryCountCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTotal())));
        if (statsCategoryApprovedCol != null) statsCategoryApprovedCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getApproved())));
        if (statsCategoryPendingCol != null) statsCategoryPendingCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getPending())));
        if (statsCategoryRejectedCol != null) statsCategoryRejectedCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getRejected())));
        
        if (statsStudentNameCol != null) statsStudentNameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        if (statsStudentTotalCol != null) statsStudentTotalCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTotal())));
        if (statsStudentApprovedCol != null) statsStudentApprovedCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getApproved())));
        if (statsStudentPendingCol != null) statsStudentPendingCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getPending())));
        
        if (statsRecentDateCol != null) statsRecentDateCol.setCellValueFactory(c -> new SimpleStringProperty(formatDate(c.getValue().getDate())));
        if (statsRecentStudentCol != null) statsRecentStudentCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStudentName()));
        if (statsRecentTitleCol != null) statsRecentTitleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));
        if (statsRecentStatusCol != null) statsRecentStatusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        
        loadPending();
        loadStudents();
        loadNotifications();
        
        // Show overview page by default and load overview data
        showPage(overviewPage);
        setActiveTab(navOverview);
        updateOverviewStats(); // Load overview stats on initialization
    }

    private void setupActionsColumn() {
        colActions.setCellFactory(tc -> new TableCell<>() {
            private final Button approveBtn = new Button("✓ Approve");
            private final Button rejectBtn = new Button("✗ Reject");
            private final javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(10, approveBtn, rejectBtn);

            {
                // Modern styling for Approve button - GREEN
                approveBtn.setMinWidth(90);
                approveBtn.setPrefWidth(90);
                approveBtn.setMaxWidth(90);
                approveBtn.setMinHeight(32);
                approveBtn.setPrefHeight(32);
                approveBtn.setMaxHeight(32);
                approveBtn.setStyle(
                    "-fx-font-size: 12px; -fx-padding: 0; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-color: #10b981; " +
                    "-fx-text-fill: white; " +
                    "-fx-background-radius: 6; " +
                    "-fx-cursor: hand; " +
                    "-fx-effect: dropshadow(gaussian, rgba(16, 185, 129, 0.3), 4, 0, 0, 2);"
                );
                
                // Modern styling for Reject button - RED
                rejectBtn.setMinWidth(90);
                rejectBtn.setPrefWidth(90);
                rejectBtn.setMaxWidth(90);
                rejectBtn.setMinHeight(32);
                rejectBtn.setPrefHeight(32);
                rejectBtn.setMaxHeight(32);
                rejectBtn.setStyle(
                    "-fx-font-size: 12px; -fx-padding: 0; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-color: #ef4444; " +
                    "-fx-text-fill: white; " +
                    "-fx-background-radius: 6; " +
                    "-fx-cursor: hand; " +
                    "-fx-effect: dropshadow(gaussian, rgba(239, 68, 68, 0.3), 4, 0, 0, 2);"
                );
                
                // Hover effects
                approveBtn.setOnMouseEntered(e -> approveBtn.setStyle(
                    "-fx-font-size: 12px; -fx-padding: 0; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-color: #059669; " +
                    "-fx-text-fill: white; " +
                    "-fx-background-radius: 6; " +
                    "-fx-cursor: hand; " +
                    "-fx-effect: dropshadow(gaussian, rgba(16, 185, 129, 0.5), 6, 0, 0, 3);"
                ));
                approveBtn.setOnMouseExited(e -> approveBtn.setStyle(
                    "-fx-font-size: 12px; -fx-padding: 0; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-color: #10b981; " +
                    "-fx-text-fill: white; " +
                    "-fx-background-radius: 6; " +
                    "-fx-cursor: hand; " +
                    "-fx-effect: dropshadow(gaussian, rgba(16, 185, 129, 0.3), 4, 0, 0, 2);"
                ));
                
                rejectBtn.setOnMouseEntered(e -> rejectBtn.setStyle(
                    "-fx-font-size: 12px; -fx-padding: 0; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-color: #dc2626; " +
                    "-fx-text-fill: white; " +
                    "-fx-background-radius: 6; " +
                    "-fx-cursor: hand; " +
                    "-fx-effect: dropshadow(gaussian, rgba(239, 68, 68, 0.5), 6, 0, 0, 3);"
                ));
                rejectBtn.setOnMouseExited(e -> rejectBtn.setStyle(
                    "-fx-font-size: 12px; -fx-padding: 0; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-color: #ef4444; " +
                    "-fx-text-fill: white; " +
                    "-fx-background-radius: 6; " +
                    "-fx-cursor: hand; " +
                    "-fx-effect: dropshadow(gaussian, rgba(239, 68, 68, 0.3), 4, 0, 0, 2);"
                ));
                
                box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                
                approveBtn.setOnAction(e -> {
                    PendingRow row = getTableView().getItems().get(getIndex());
                    confirmApprove(row);
                });
                rejectBtn.setOnAction(e -> {
                    PendingRow row = getTableView().getItems().get(getIndex());
                    confirmReject(row);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else setGraphic(box);
            }
        });
    }

    private void confirmApprove(PendingRow row) {
        openApprovalDialog(row);
    }

    private void confirmReject(PendingRow row) {
        openApprovalDialog(row);
    }

    private void openApprovalDialog(PendingRow row) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/CertificateApproval.fxml"));
            javafx.scene.Parent root = loader.load();
            CertificateApprovalController ctrl = loader.getController();
            // pass data: certificateId, studentName, title, category, date, ACTUAL FILE URL
            String fileUrl = row.getFileUrl();
            if (fileUrl == null || fileUrl.isEmpty()) {
                // Fallback: construct file URL from certificate ID
                fileUrl = "http://localhost:8080/api/certificates/" + row.getCertificateId() + "/file";
            }
            ctrl.setData(row.getCertificateId(), row.getStudentName(), row.getTitle(), row.getCategory(), row.getDate(), fileUrl);
            Stage dialog = new Stage();
            dialog.initOwner(pendingTable.getScene().getWindow());
            dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            dialog.setTitle("Certificate Review - " + row.getStudentName());
            
            // Set larger dialog size for better preview visibility
            Scene scene = new Scene(root, 950, 900);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            dialog.setScene(scene);
            
            // Set minimum size and make resizable
            dialog.setMinWidth(900);
            dialog.setMinHeight(850);
            dialog.setResizable(true);
            
            // Center on screen
            dialog.centerOnScreen();
            
            dialog.showAndWait();
            CertificateApprovalController c = loader.getController();
            if (c != null && c.isSubmitted()) {
                // refresh pending list
                pendingData.remove(row);
            }
        } catch (IOException e) {
            AlertUtil.showError("Dialog failed", e.getMessage());
        }
    }

    private void doApprove(PendingRow row) {
        RequestHelper.runWithRetry(() -> client.postJsonNode("/certificates/" + row.getCertificateId() + "/approve", java.util.Map.of("approval", "APPROVED")), resp -> Platform.runLater(() -> pendingData.remove(row)), ex -> AlertUtil.showError("Approve failed", ex.getMessage()), 2, 1000L);
    }

    private void doReject(PendingRow row, String reason) {
        RequestHelper.runWithRetry(() -> client.postJsonNode("/certificates/" + row.getCertificateId() + "/reject", java.util.Map.of("reason", reason == null ? "" : reason)), resp -> Platform.runLater(() -> pendingData.remove(row)), ex -> AlertUtil.showError("Reject failed", ex.getMessage()), 2, 1000L);
    }

    private void loadPending() {
        pendingData.clear();
        RequestHelper.runWithRetry(() -> client.getJsonNode("/certificates/pending"), resp -> {
            if (resp != null && resp.isArray()) {
                for (JsonNode c : resp) {
                    String certId = c.path("id").asText(c.path("certificateId").asText(""));
                    String title = c.path("title").asText("");
                    String category = c.path("category").asText("");
                    String date = c.path("createdAt").asText(c.path("uploadedAt").asText(""));
                    String studentName = c.path("student").path("username").asText(c.path("student").path("name").asText("Student"));
                    String studentId = c.path("student").path("id").asText(c.path("student").path("userId").asText(""));
                    
                    // CRITICAL: Extract the actual file download URL from the backend
                    // Backend now returns proper API endpoint in fileDownloadUrl field
                    String fileUrl = c.path("fileDownloadUrl").asText(
                        c.path("fileUrl").asText(
                            c.path("filePath").asText("")
                        )
                    );
                    
                    // Construct full URL with base URL
                    if (!fileUrl.isEmpty()) {
                        if (!fileUrl.startsWith("http")) {
                            // Prepend base URL to relative path
                            fileUrl = "http://localhost:8080" + fileUrl;
                        }
                    } else {
                        // Fallback: construct from certificate ID
                        fileUrl = "http://localhost:8080/api/certificates/" + certId + "/file";
                    }
                    
                    PendingRow row = new PendingRow(certId, title, category, date, studentName, studentId, fileUrl);
                    Platform.runLater(() -> pendingData.add(row));
                }
            }
        }, ex -> AlertUtil.showError("Load pending failed", ex.getMessage()), 2, 1000L);
    }

    private void applyFilters() {
        String q = searchField == null ? "" : searchField.getText();
        String selectedCat = categoryFilter == null ? null : categoryFilter.getValue();
        LocalDate from = startDate == null ? null : startDate.getValue();
        LocalDate to = endDate == null ? null : endDate.getValue();

        filteredPending.setPredicate(row -> {
            if (q != null && !q.isBlank()) {
                String s = q.toLowerCase();
                boolean found = row.getStudentName().toLowerCase().contains(s) || row.getTitle().toLowerCase().contains(s) || row.getCategory().toLowerCase().contains(s);
                if (!found) return false;
            }
            if (selectedCat != null && !selectedCat.equals("All") && !selectedCat.isBlank()) {
                if (!row.getCategory().equalsIgnoreCase(selectedCat)) return false;
            }
            if ((from != null) || (to != null)) {
                LocalDate d = parseDateToLocalDate(row.getDate());
                if (d == null) return false;
                if (from != null && d.isBefore(from)) return false;
                if (to != null && d.isAfter(to)) return false;
            }
            return true;
        });
    }

    private static LocalDate parseDateToLocalDate(String s) {
        if (s == null || s.isBlank()) return null;
        try { return LocalDate.parse(s, DateTimeFormatter.ISO_DATE); } catch (DateTimeParseException ignored) {}
        try { return LocalDate.parse(s, DateTimeFormatter.ISO_DATE_TIME); } catch (DateTimeParseException ignored) {}
        try { if (s.length() >= 10) return LocalDate.parse(s.substring(0,10)); } catch (Exception ignored) {}
        return null;
    }
    
    /**
     * Format date string to readable format: "Nov 9, 2025 11:09 AM"
     */
    private String formatDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return "";
        
        try {
            // Try parsing ISO datetime format
            java.time.LocalDateTime dateTime = java.time.LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_DATE_TIME);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");
            return dateTime.format(formatter);
        } catch (DateTimeParseException e) {
            try {
                // Try parsing just date
                LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ISO_DATE);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d, yyyy");
                return date.format(formatter);
            } catch (DateTimeParseException e2) {
                // Return first 16 characters if all parsing fails (better than full ISO string)
                return dateStr.length() > 16 ? dateStr.substring(0, 16) : dateStr;
            }
        }
    }

    private void loadStudents() {
        studentsData.clear();
        RequestHelper.runWithRetry(() -> {
            JsonNode resp = client.getJsonNode("/users?role=STUDENT");
            if (resp == null || !resp.isArray()) resp = client.getJsonNode("/students");
            return resp;
        }, resp -> { if (resp != null && resp.isArray()) for (JsonNode s : resp) Platform.runLater(() -> studentsData.add(s)); }, ex -> AlertUtil.showError("Load students failed", ex.getMessage()), 2, 1000L);
    }

    private void showStudentGraph(String studentId) {
        RequestHelper.runWithRetry(() -> client.getJsonNode("/certificates/graph/" + studentId), graph -> Platform.runLater(() -> openGraphWindow(graph)), ex -> AlertUtil.showError("Load graph failed", ex.getMessage()), 2, 1000L);
    }

    private void openGraphWindow(JsonNode graph) {
        Stage s = new Stage();
        s.initModality(Modality.NONE);
        s.setTitle("Student Achievement Graph");
        
        // Create larger canvas for better visibility
        Canvas canvas = new Canvas(1200, 600);
        drawGraphOnCanvas(canvas, graph);
        VBox box = new VBox(canvas);
        box.setStyle("-fx-padding: 20; -fx-background-color: white;");
        
        // Set proper window size
        Scene scene = new Scene(box, 1280, 700);
        s.setScene(scene);
        
        // Set minimum size and make resizable
        s.setMinWidth(900);
        s.setMinHeight(600);
        s.setResizable(true);
        
        s.show();
    }

    private void drawGraphOnCanvas(Canvas canvas, JsonNode graph) {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        if (graph == null) return;
        List<JsonNode> nodes = new ArrayList<>();
        List<JsonNode> edges = new ArrayList<>();
        
        // The API returns "certificates" (nodes) and "connections" (edges)
        if (graph.has("certificates") && graph.get("certificates").isArray()) {
            graph.get("certificates").forEach(nodes::add);
        } else if (graph.has("nodes") && graph.get("nodes").isArray()) {
            graph.get("nodes").forEach(nodes::add);
        } else if (graph.isArray()) {
            graph.forEach(nodes::add);
        }
        
        if (graph.has("connections") && graph.get("connections").isArray()) {
            graph.get("connections").forEach(edges::add);
        } else if (graph.has("edges") && graph.get("edges").isArray()) {
            graph.get("edges").forEach(edges::add);
        }

        int n = nodes.size();
        if (n == 0) { g.fillText("(No nodes)", 20, 20); return; }
        double cx = canvas.getWidth()/2, cy = canvas.getHeight()/2, r = Math.min(cx, cy)-60;
        double step = 2*Math.PI/Math.max(1, n), angle = 0;
        double[] xs = new double[n], ys = new double[n];
        for (int i=0;i<n;i++) { xs[i]=cx+r*Math.cos(angle); ys[i]=cy+r*Math.sin(angle); angle+=step; }
        g.setLineWidth(2); g.setStroke(javafx.scene.paint.Color.GRAY);
        for (JsonNode e: edges) {
            String from = e.has("fromCertificate") ? e.get("fromCertificate").asText() : 
                         e.has("from") ? e.get("from").asText() : 
                         e.path("source").asText();
            String to = e.has("toCertificate") ? e.get("toCertificate").asText() : 
                       e.has("to") ? e.get("to").asText() : 
                       e.path("target").asText();
            int fi = findNodeIndex(nodes, from), ti = findNodeIndex(nodes, to);
            if (fi>=0 && ti>=0) g.strokeLine(xs[fi], ys[fi], xs[ti], ys[ti]);
        }
        for (int i=0;i<n;i++) {
            g.setFill(javafx.scene.paint.Color.web("#4facfe")); g.fillOval(xs[i]-14, ys[i]-14, 28, 28);
            g.setFill(javafx.scene.paint.Color.WHITE);
            String title = nodes.get(i).has("title") ? nodes.get(i).get("title").asText() : nodes.get(i).path("name").asText("#"+i);
            g.fillText(title, xs[i]-20, ys[i]+28);
        }
    }

    private int findNodeIndex(List<JsonNode> nodes, String id) {
        for (int i=0;i<nodes.size();i++) {
            JsonNode n = nodes.get(i);
            if (n.has("id") && n.get("id").asText().equals(id)) return i;
            if (n.has("certificateId") && n.get("certificateId").asText().equals(id)) return i;
        }
        return -1;
    }

    @FXML
    private void onBackClicked() {
        try {
            SceneManager.getInstance().goBack();
        } catch (IOException e) {
            Platform.runLater(() -> new Alert(Alert.AlertType.WARNING, "Cannot go back: " + e.getMessage()).show());
        }
    }

    @FXML
    private void onHomeClicked() {
        try {
            SceneManager.getInstance().switchToTeacherDashboard();
        } catch (IOException e) {
            Platform.runLater(() -> new Alert(Alert.AlertType.WARNING, "Cannot go home: " + e.getMessage()).show());
        }
    }

    @FXML
    private void onLogoutClicked() {
        UserSession.logout();
    }

    @FXML
    private void onStatsClicked() {
        try {
            com.example.studentclient.ui.SceneManager.getInstance().switchToStatistics();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Failed to open statistics: " + e.getMessage()).show();
        }
    }

    @FXML
    private void onAdminClicked() {
        JsonNode user = Session.getCurrentUser();
        boolean isAdmin = false;
        if (user != null) {
            if (user.has("role") && "ADMIN".equalsIgnoreCase(user.get("role").asText())) isAdmin = true;
            if (!isAdmin && user.has("roles") && user.get("roles").isArray()) {
                for (JsonNode r : user.get("roles")) if ("ADMIN".equalsIgnoreCase(r.asText())) isAdmin = true;
            }
        }
        if (!isAdmin) { Platform.runLater(() -> new Alert(Alert.AlertType.WARNING, "You are not authorized to access admin panel").show()); return; }
        try { com.example.studentclient.ui.SceneManager.getInstance().switchToAdmin(); }
        catch (IOException e) { Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, "Failed to open admin panel: " + e.getMessage()).show()); }
    }

    @FXML
    private void onNotificationsClicked() {
        RequestHelper.runWithRetry(() -> client.getUnreadNotifications(), node -> {
            if (node == null || !node.isArray() || node.size() == 0) {
                AlertUtil.showInfo("Notifications", "No unread notifications");
                notifBadge.setText("0");
                return;
            }
            List<String> items = new ArrayList<>();
            List<Long> ids = new ArrayList<>();
            for (JsonNode n : node) {
                items.add(n.path("message").asText("(no message)"));
                ids.add(n.path("id").asLong(-1));
            }
            ChoiceDialog<String> dlg = new ChoiceDialog<>(items.get(0), items);
            dlg.setTitle("Notifications"); dlg.setHeaderText("Unread notifications");
            dlg.showAndWait().ifPresent(selected -> {
                int idx = items.indexOf(selected);
                if (idx >= 0) {
                    Long nid = ids.get(idx);
                    RequestHelper.runWithRetry(() -> { client.markNotificationRead(nid); return null; }, resp -> loadNotifications(), ex -> AlertUtil.showError("Mark failed", ex.getMessage()), 2, 1000L);
                }
            });
        }, ex -> AlertUtil.showError("Load notifications failed", ex.getMessage()), 2, 1000L);
    }

    private void loadNotifications() {
        RequestHelper.runWithRetry(() -> client.getUnreadNotifications(), n -> { int count = 0; if (n != null && n.isArray()) count = n.size(); notifBadge.setText(String.valueOf(count)); notifBadge.setVisible(count > 0); notifBadge.setManaged(count > 0); }, ex -> {}, 2, 1000L);
    }

    // Navigation methods
    @FXML
    private void onNavOverviewClicked() {
        showPage(overviewPage);
        setActiveTab(navOverview);
        updateOverviewStats();
    }

    @FXML
    private void onNavPendingClicked() {
        showPage(pendingPage);
        setActiveTab(navPending);
        updatePendingCount();
    }

    @FXML
    private void onNavStudentsClicked() {
        showPage(studentsPage);
        setActiveTab(navStudents);
        updateStudentsCount();
    }

    @FXML
    private void onNavStatsClicked() {
        showPage(statsPage);
        setActiveTab(navStats);
        loadStatistics(); // Load statistics when page is opened
    }

    @FXML
    private void onClearFilters() {
        if (searchField != null) searchField.clear();
        if (categoryFilter != null) categoryFilter.setValue(null);
        if (startDate != null) startDate.setValue(null);
        if (endDate != null) endDate.setValue(null);
    }

    private void showPage(javafx.scene.Node page) {
        // Hide all pages
        if (overviewPage != null) { overviewPage.setVisible(false); overviewPage.setManaged(false); }
        if (pendingPage != null) { pendingPage.setVisible(false); pendingPage.setManaged(false); }
        if (studentsPage != null) { studentsPage.setVisible(false); studentsPage.setManaged(false); }
        if (statsPage != null) { statsPage.setVisible(false); statsPage.setManaged(false); }
        
        // Show selected page
        if (page != null) {
            page.setVisible(true);
            page.setManaged(true);
        }
    }

    private void setActiveTab(Button activeButton) {
        // Remove active class from all tabs
        if (navOverview != null) navOverview.getStyleClass().remove("nav-tab-active");
        if (navPending != null) navPending.getStyleClass().remove("nav-tab-active");
        if (navStudents != null) navStudents.getStyleClass().remove("nav-tab-active");
        if (navStats != null) navStats.getStyleClass().remove("nav-tab-active");
        
        // Add active class to selected tab
        if (activeButton != null && !activeButton.getStyleClass().contains("nav-tab-active")) {
            activeButton.getStyleClass().add("nav-tab-active");
        }
    }

    private void updateOverviewStats() {
        // Update pending count
        if (overviewPending != null) {
            overviewPending.setText(String.valueOf(pendingData.size()));
        }
        
        // Update students count
        if (overviewStudents != null) {
            overviewStudents.setText(String.valueOf(studentsData.size()));
        }
        
        // Count approved today (placeholder - would need actual data)
        if (overviewApproved != null) {
            overviewApproved.setText("0");
        }
        
        // Count weekly submissions (placeholder)
        if (overviewWeekly != null) {
            overviewWeekly.setText("0");
        }
        
        // Populate recent table
        if (overviewRecentTable != null) {
            ObservableList<PendingRow> recentData = FXCollections.observableArrayList();
            int count = Math.min(5, pendingData.size());
            for (int i = 0; i < count; i++) {
                recentData.add(pendingData.get(i));
            }
            overviewRecentTable.setItems(recentData);
        }
    }

    private void updatePendingCount() {
        if (pendingCountLabel != null) {
            int count = pendingData.size();
            pendingCountLabel.setText(count + (count == 1 ? " pending" : " pending"));
        }
    }

    private void updateStudentsCount() {
        if (studentsCountLabel != null) {
            int count = studentsData.size();
            studentsCountLabel.setText(count + (count == 1 ? " student" : " students"));
        }
    }

    private void loadStatistics() {
        // Calculate statistics from available pending data (since we don't have access to all certificates)
        Platform.runLater(() -> {
            try {
                // Use the existing pendingData which is already loaded
                int totalCerts = pendingData.size();
                int approved = 0; // We only have pending data
                int pending = pendingData.size();
                int rejected = 0; // We only have pending data
                
                java.util.Map<String, CategoryStats> categoryMap = new java.util.HashMap<>();
                java.util.Map<String, StudentStats> studentMap = new java.util.HashMap<>();
                ObservableList<PendingRow> recentList = FXCollections.observableArrayList();
                
                // Process pending certificates
                for (PendingRow cert : pendingData) {
                    String category = cert.getCategory() != null && !cert.getCategory().isEmpty() 
                        ? cert.getCategory() : "Uncategorized";
                    String studentName = cert.getStudentName();
                    
                    // Category stats (all pending)
                    CategoryStats catStats = categoryMap.getOrDefault(category, new CategoryStats(category, 0, 0, 0, 0));
                    catStats.total++;
                    catStats.pending++;
                    categoryMap.put(category, catStats);
                    
                    // Student stats (all pending)
                    StudentStats stuStats = studentMap.getOrDefault(studentName, new StudentStats(studentName, 0, 0, 0));
                    stuStats.total++;
                    stuStats.pending++;
                    studentMap.put(studentName, stuStats);
                    
                    // Recent activity (up to 30)
                    if (recentList.size() < 30) {
                        PendingRow row = new PendingRow(
                            cert.getCertificateId(), 
                            cert.getTitle(), 
                            category, 
                            cert.getDate(), 
                            studentName, 
                            cert.getStudentId(), 
                            "PENDING"
                        );
                        recentList.add(row);
                    }
                }
                
                // Update summary labels
                if (statsTotalCerts != null) statsTotalCerts.setText(String.valueOf(totalCerts));
                if (statsApproved != null) statsApproved.setText(String.valueOf(approved));
                if (statsPending != null) statsPending.setText(String.valueOf(pending));
                if (statsRejected != null) statsRejected.setText(String.valueOf(rejected));
                
                // Update category table
                if (statsCategoryTable != null) {
                    ObservableList<CategoryStats> catList = FXCollections.observableArrayList(categoryMap.values());
                    catList.sort((a, b) -> Integer.compare(b.getTotal(), a.getTotal()));
                    statsCategoryTable.setItems(catList);
                }
                
                // Update student table
                if (statsStudentTable != null) {
                    ObservableList<StudentStats> stuList = FXCollections.observableArrayList(studentMap.values());
                    stuList.sort((a, b) -> Integer.compare(b.getTotal(), a.getTotal()));
                    statsStudentTable.setItems(stuList);
                }
                
                // Update recent table
                if (statsRecentTable != null) {
                    statsRecentTable.setItems(recentList);
                }
                
                // Add note about pending-only statistics
                if (totalCerts == 0) {
                    if (statsTotalCerts != null) statsTotalCerts.setText("0");
                    AlertUtil.showInfo("Statistics", "No pending certificates found. Statistics show pending certificates only.");
                }
            } catch (Exception e) {
                AlertUtil.showError("Load statistics failed", e.getMessage());
            }
        });
    }

    public static class PendingRow {
        private final String certificateId;
        private final String title;
        private final String category;
        private final String date;
        private final String studentName;
        private final String studentId;
        private String status = "PENDING";
        private String fileUrl = "";

        public PendingRow(String certificateId, String title, String category, String date, String studentName, String studentId) {
            this.certificateId = certificateId; this.title = title; this.category = category; this.date = date; this.studentName = studentName; this.studentId = studentId;
        }
        
        public PendingRow(String certificateId, String title, String category, String date, String studentName, String studentId, String statusOrFileUrl) {
            this.certificateId = certificateId; this.title = title; this.category = category; this.date = date; this.studentName = studentName; this.studentId = studentId; 
            // If it looks like a URL or file path, treat as fileUrl, otherwise as status
            if (statusOrFileUrl != null && (statusOrFileUrl.startsWith("http") || statusOrFileUrl.contains("/") || statusOrFileUrl.contains("\\"))) {
                this.fileUrl = statusOrFileUrl;
            } else {
                this.status = statusOrFileUrl;
            }
        }

        public String getCertificateId() { return certificateId; }
        public String getTitle() { return title; }
        public String getCategory() { return category; }
        public String getDate() { return date; }
        public String getStudentName() { return studentName; }
        public String getStudentId() { return studentId; }
        public String getStatus() { return status; }
        public String getFileUrl() { return fileUrl; }
    }
    
    public static class CategoryStats {
        private final String category;
        private int total;
        private int approved;
        private int pending;
        private int rejected;
        
        public CategoryStats(String category, int total, int approved, int pending, int rejected) {
            this.category = category; this.total = total; this.approved = approved; this.pending = pending; this.rejected = rejected;
        }
        
        public String getCategory() { return category; }
        public int getTotal() { return total; }
        public int getApproved() { return approved; }
        public int getPending() { return pending; }
        public int getRejected() { return rejected; }
    }
    
    public static class StudentStats {
        private final String name;
        private int total;
        private int approved;
        private int pending;
        
        public StudentStats(String name, int total, int approved, int pending) {
            this.name = name; this.total = total; this.approved = approved; this.pending = pending;
        }
        
        public String getName() { return name; }
        public int getTotal() { return total; }
        public int getApproved() { return approved; }
        public int getPending() { return pending; }
    }
}
