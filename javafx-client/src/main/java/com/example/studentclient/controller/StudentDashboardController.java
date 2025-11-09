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
import javafx.scene.layout.HBox;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.input.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;
import javafx.embed.swing.SwingFXUtils;
import java.awt.image.BufferedImage;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Sheet;

public class StudentDashboardController {

    @FXML
    private Button uploadButton;

    @FXML
    private javafx.scene.layout.Pane graphPane;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> categoryFilter;
    @FXML
    private DatePicker startDate;
    @FXML
    private DatePicker endDate;

    @FXML
    private TableView<CertificateRow> certTable;

    @FXML
    private TableColumn<CertificateRow, String> colTitle;

    @FXML
    private TableColumn<CertificateRow, String> colCategory;

    @FXML
    private TableColumn<CertificateRow, String> colDate;

    @FXML
    private TableColumn<CertificateRow, String> colStatus;

    @FXML
    private TableColumn<CertificateRow, Void> colActions;

    @FXML
    private javafx.scene.control.Button notifButton;

    @FXML
    private javafx.scene.control.Label notifBadge;

    @FXML
    private javafx.scene.control.Label totalCountLabel;

    // New dashboard navigation elements
    @FXML
    private javafx.scene.control.Label welcomeLabel;
    @FXML
    private javafx.scene.control.Label totalCertsLabel;
    @FXML
    private javafx.scene.control.Label approvedCertsLabel;
    @FXML
    private javafx.scene.control.Label pendingCertsLabel;
    @FXML
    private javafx.scene.control.Label rejectedCertsLabel;
    @FXML
    private javafx.scene.control.ListView<String> recentCertsList;
    
    // Navigation tabs
    @FXML
    private javafx.scene.control.Button navHome;
    @FXML
    private javafx.scene.control.Button navCertificates;
    @FXML
    private javafx.scene.control.Button navTimeline;
    @FXML
    private javafx.scene.control.Button navStats;
    @FXML
    private javafx.scene.control.Button navGraph;
    
    // Page containers
    @FXML
    private javafx.scene.control.ScrollPane homePage;
    @FXML
    private javafx.scene.control.ScrollPane certificatesPage;
    @FXML
    private javafx.scene.layout.VBox timelinePage;
    @FXML
    private javafx.scene.control.ScrollPane statsPage;
    @FXML
    private javafx.scene.control.ScrollPane graphPage;
    
    // Timeline page elements
    @FXML
    private javafx.scene.control.ComboBox<String> timelineGroupBy;
    @FXML
    private javafx.scene.control.ScrollPane timelineScrollPane;
    @FXML
    private javafx.scene.layout.HBox timelineBox;
    
    // Statistics page elements
    @FXML
    private javafx.scene.control.Button exportStatsButton;
    @FXML
    private javafx.scene.control.Label statsTotal;
    @FXML
    private javafx.scene.control.Label statsApproved;
    @FXML
    private javafx.scene.control.Label statsPending;
    @FXML
    private javafx.scene.control.Label statsRejected;
    @FXML
    private javafx.scene.control.Label achievementScore;
    @FXML
    private javafx.scene.chart.PieChart categoryPieChart;
    @FXML
    private javafx.scene.chart.LineChart<String, Number> timelineLineChart;
    @FXML
    private javafx.scene.chart.CategoryAxis statsTimelineXAxis;
    @FXML
    private javafx.scene.chart.NumberAxis statsTimelineYAxis;

    private final RestClient client = Session.getClient();
    private final ObservableList<CertificateRow> data = FXCollections.observableArrayList();
    private FilteredList<CertificateRow> filteredData;

    @FXML
    public void initialize() {
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        setupActionsColumn();
        
        // Set column resize policy for better layout
        certTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        filteredData = new FilteredList<>(data, p -> true);
        SortedList<CertificateRow> sorted = new SortedList<>(filteredData);
        sorted.comparatorProperty().bind(certTable.comparatorProperty());
        certTable.setItems(sorted);

        // wire filters
        searchField.textProperty().addListener((obs, oldV, newV) -> applyFilters());
        categoryFilter.valueProperty().addListener((obs, oldV, newV) -> applyFilters());
        startDate.valueProperty().addListener((obs, oldV, newV) -> applyFilters());
        endDate.valueProperty().addListener((obs, oldV, newV) -> applyFilters());

        loadCertificates();
        // load notifications for badge
        loadNotifications();
        
        // Initialize navigation - show home page by default
        showPage(homePage);
        setActiveTab(navHome);
        updateDashboardStats();
    }

    @FXML
    private void onNotificationsClicked() {
        RequestHelper.runWithRetry(() -> client.getUnreadNotifications(), node -> {
            if (node == null) { AlertUtil.showInfo("Notifications", "No notifications"); return; }
            List<String> items = new ArrayList<>();
            List<Long> ids = new ArrayList<>();
            if (node.isArray()) {
                for (JsonNode n : node) {
                    String msg = n.path("message").asText(n.path("text").asText("(no message)"));
                    items.add(msg + "\n" + n.path("createdAt").asText(""));
                    ids.add(n.path("id").asLong(-1));
                }
            }
            if (items.isEmpty()) { AlertUtil.showInfo("Notifications", "No unread notifications"); notifBadge.setText("0"); return; }
            ChoiceDialog<String> dlg = new ChoiceDialog<>(items.get(0), items);
            dlg.setTitle("Notifications"); dlg.setHeaderText("Unread notifications"); dlg.setContentText("Select to view and mark read");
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
        RequestHelper.runWithRetry(() -> client.getUnreadNotifications(), n -> { int count = 0; if (n != null && n.isArray()) count = n.size(); notifBadge.setText(String.valueOf(count)); notifBadge.setVisible(count > 0); }, ex -> {}, 2, 1000L);
    }

    private void setupActionsColumn() {
        colActions.setCellFactory(tc -> new TableCell<>() {
            private final Button viewBtn = new Button("View");
            private final Button dlBtn = new Button("Download");
            private final HBox box = new HBox(6, viewBtn, dlBtn);

            {
                viewBtn.setOnAction(e -> {
                    CertificateRow row = getTableView().getItems().get(getIndex());
                    showDetails(row);
                });
                dlBtn.setOnAction(e -> {
                    CertificateRow row = getTableView().getItems().get(getIndex());
                    downloadFile(row);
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

    private void showDetails(CertificateRow row) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Certificate details");
        a.setHeaderText(row.getTitle());
        a.setContentText("Category: " + row.getCategory() + "\nDate: " + row.getDate() + "\nStatus: " + row.getStatus());
        a.showAndWait();
    }

    private void downloadFile(CertificateRow row) {
        try {
            String filename = row.getFileName();
            if (filename == null || filename.isBlank() || filename.equals("null")) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Download Warning");
                alert.setHeaderText("No File Available");
                alert.setContentText("This certificate does not have an associated file to download. It may have been uploaded without a file attachment.");
                alert.showAndWait();
                return;
            }
            
            // Build the download URL
            String baseUrl = "http://localhost:8080";
            String url = baseUrl + "/api/files/" + filename;
            
            // Open in browser
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(url));
            } else {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Download Link");
                alert.setHeaderText("Open in Browser");
                alert.setContentText("Please open this URL in your browser:\n" + url);
                alert.showAndWait();
            }
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Download Error");
            alert.setHeaderText("Failed to Download File");
            alert.setContentText("Error: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void onUploadClicked() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/CertificateUpload.fxml"));
            javafx.scene.Parent root = loader.load();
            Stage dialog = new Stage();
            dialog.initOwner(uploadButton.getScene().getWindow());
            dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            dialog.setTitle("Upload Certificate");
            
            // Set proper dialog size
            Scene scene = new Scene(root, 700, 800);
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            dialog.setScene(scene);
            
            // Set minimum size and make resizable
            dialog.setMinWidth(600);
            dialog.setMinHeight(700);
            dialog.setResizable(true);
            
            dialog.showAndWait();
            // after dialog closes, reload certificates to reflect any new uploads
            loadCertificates();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Failed to open upload dialog: " + e.getMessage()).show();
        }
    }

    @FXML
    private void onExportGraphPng() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Save Graph as PNG");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image", "*.png"));
        fc.setInitialFileName("achievement-graph.png");
        File out = fc.showSaveDialog(uploadButton.getScene().getWindow());
        if (out == null) return;
        try {
            javafx.scene.image.WritableImage img = graphPane.snapshot(new javafx.scene.SnapshotParameters(), null);
            BufferedImage bimg = SwingFXUtils.fromFXImage(img, null);
            ImageIO.write(bimg, "PNG", out);
            new Alert(Alert.AlertType.INFORMATION, "Graph exported: " + out.getAbsolutePath()).show();
        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR, "Failed to export graph: " + e.getMessage()).show();
        }
    }

    @FXML
    private void onExportCertificatesPdf() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Save Certificates Report");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Document", "*.pdf"));
        fc.setInitialFileName("certificates-report.pdf");
        File out = fc.showSaveDialog(uploadButton.getScene().getWindow());
        if (out == null) return;

        Task<Void> t = new Task<>() {
            @Override
            protected Void call() throws Exception {
                try (PDDocument doc = new PDDocument()) {
                    PDPage page = new PDPage(PDRectangle.LETTER);
                    doc.addPage(page);
                    try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                        cs.beginText();
                        cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
                        cs.newLineAtOffset(50, 750);
                        cs.showText("Certificates Report");
                        cs.endText();

                        cs.beginText();
                        cs.setFont(PDType1Font.HELVETICA, 10);
                        cs.newLineAtOffset(50, 730);
                        // header
                        String header = String.format("%-40s %-20s %-12s %-10s", "Title", "Category", "Upload Date", "Status");
                        cs.showText(header);
                        cs.endText();

                        float y = 710;
                        for (CertificateRow r : data) {
                            if (y < 60) {
                                cs.close();
                                page = new PDPage(PDRectangle.LETTER);
                                doc.addPage(page);
                                // reopen content stream for new page
                                // Note: closing and creating new PDPageContentStream below
                            }
                            try (PDPageContentStream cs2 = new PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true)) {
                                cs2.beginText();
                                cs2.setFont(PDType1Font.HELVETICA, 10);
                                cs2.newLineAtOffset(50, y);
                                String line = String.format("%-40s %-20s %-12s %-10s", truncate(r.getTitle(),40), truncate(r.getCategory(),20), truncate(r.getDate(),12), truncate(r.getStatus(),10));
                                cs2.showText(line);
                                cs2.endText();
                            }
                            y -= 14;
                        }
                    }
                    doc.save(out);
                }
                return null;
            }
        };
        t.setOnSucceeded(ev -> Platform.runLater(() -> new Alert(Alert.AlertType.INFORMATION, "Exported certificates to: " + out.getAbsolutePath()).show()));
        t.setOnFailed(ev -> Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, "Export failed: " + t.getException().getMessage()).show()));
        new Thread(t).start();
    }

    private static String truncate(String s, int len) {
        if (s == null) return "";
        if (s.length() <= len) return s;
        return s.substring(0, len-3) + "...";
    }

    @FXML
    private void onExportStatsExcel() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Save Statistics as Excel");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel Workbook", "*.xlsx"));
        fc.setInitialFileName("statistics.xlsx");
        File out = fc.showSaveDialog(uploadButton.getScene().getWindow());
        if (out == null) return;

        Task<Void> t = new Task<>() {
            @Override
            protected Void call() throws Exception {
                try (Workbook wb = new XSSFWorkbook()) {
                    Sheet sheet = wb.createSheet("Certificates");
                    int rownum = 0;
                    Row header = sheet.createRow(rownum++);
                    header.createCell(0).setCellValue("Title");
                    header.createCell(1).setCellValue("Category");
                    header.createCell(2).setCellValue("Upload Date");
                    header.createCell(3).setCellValue("Status");

                    for (CertificateRow r : data) {
                        Row row = sheet.createRow(rownum++);
                        row.createCell(0).setCellValue(r.getTitle());
                        row.createCell(1).setCellValue(r.getCategory());
                        row.createCell(2).setCellValue(r.getDate());
                        row.createCell(3).setCellValue(r.getStatus());
                    }
                    for (int i=0;i<4;i++) sheet.autoSizeColumn(i);
                    try (java.io.FileOutputStream fos = new java.io.FileOutputStream(out)) {
                        wb.write(fos);
                    }
                }
                return null;
            }
        };
        t.setOnSucceeded(ev -> Platform.runLater(() -> new Alert(Alert.AlertType.INFORMATION, "Exported statistics to: " + out.getAbsolutePath()).show()));
        t.setOnFailed(ev -> Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, "Export failed: " + t.getException().getMessage()).show()));
        new Thread(t).start();
    }

    @FXML
    private void onViewGraphClicked() {
        RequestHelper.runWithRetry(() -> {
            JsonNode user = Session.getCurrentUser(); if (user == null) return null; String id = user.has("id") ? user.get("id").asText() : user.path("userId").asText(""); if (id.isBlank()) return null; return client.getJsonNode("/certificates/graph/" + id);
        }, graph -> Platform.runLater(() -> drawGraph(graph)), ex -> AlertUtil.showError("Load graph failed", ex.getMessage()), 2, 1000L);
    }

    private void drawGraph(JsonNode graph) {
        // Clear existing nodes
        graphPane.getChildren().clear();
        
        if (graph == null) {
            drawEmptyState();
            return;
        }
        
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
        if (n == 0) {
            drawEmptyState();
            return;
        }
        
        // Calculate positions with better spacing for larger canvas
        double cx = graphPane.getPrefWidth() / 2;
        double cy = graphPane.getPrefHeight() / 2;
        double r = Math.min(cx, cy) - 150;  // Increased margin from 100 to 150
        
        // Calculate node positions
        double[] xs = new double[n];
        double[] ys = new double[n];
        
        if (n == 1) {
            xs[0] = cx;
            ys[0] = cy;
        } else if (n <= 6) {
            double angle = -Math.PI / 2;
            double step = 2 * Math.PI / n;
            for (int i = 0; i < n; i++) {
                xs[i] = cx + r * Math.cos(angle);
                ys[i] = cy + r * Math.sin(angle);
                angle += step;
            }
        } else {
            int innerRing = Math.min(6, n / 2);
            double innerRadius = r * 0.5;
            double outerRadius = r;
            
            for (int i = 0; i < n; i++) {
                if (i < innerRing) {
                    double angle = 2 * Math.PI * i / innerRing - Math.PI / 2;
                    xs[i] = cx + innerRadius * Math.cos(angle);
                    ys[i] = cy + innerRadius * Math.sin(angle);
                } else {
                    double angle = 2 * Math.PI * (i - innerRing) / (n - innerRing) - Math.PI / 2;
                    xs[i] = cx + outerRadius * Math.cos(angle);
                    ys[i] = cy + outerRadius * Math.sin(angle);
                }
            }
        }
        
        // Draw connections first (so they appear behind nodes)
        for (JsonNode e : edges) {
            String from = e.has("fromCertificate") ? e.get("fromCertificate").asText() : 
                         e.has("from") ? e.get("from").asText() : 
                         e.path("source").asText();
            String to = e.has("toCertificate") ? e.get("toCertificate").asText() : 
                       e.has("to") ? e.get("to").asText() : 
                       e.path("target").asText();
            int fi = findNodeIndex(nodes, from);
            int ti = findNodeIndex(nodes, to);
            if (fi >= 0 && ti >= 0) {
                createCurvedConnection(xs[fi], ys[fi], xs[ti], ys[ti]);
            }
        }
        
        // Draw interactive nodes with animations
        for (int i = 0; i < n; i++) {
            JsonNode node = nodes.get(i);
            String title = node.has("title") ? node.get("title").asText() : 
                          node.path("name").asText("#" + node.path("id").asText());
            String category = node.has("category") ? node.get("category").asText() : "Other";
            String status = node.has("approvalStatus") ? node.get("approvalStatus").asText() : "PENDING";
            
            createInteractiveNode(xs[i], ys[i], title, category, status, node);
        }
    }
    
    private void drawEmptyState() {
        javafx.scene.layout.VBox emptyBox = new javafx.scene.layout.VBox(10);
        emptyBox.setAlignment(javafx.geometry.Pos.CENTER);
        emptyBox.setLayoutX(graphPane.getPrefWidth() / 2 - 250);
        emptyBox.setLayoutY(graphPane.getPrefHeight() / 2 - 40);
        
        javafx.scene.text.Text titleText = new javafx.scene.text.Text("📊 No Certificates Yet");
        titleText.setFont(javafx.scene.text.Font.font("SF Pro Display", javafx.scene.text.FontWeight.SEMI_BOLD, 24));
        titleText.setFill(javafx.scene.paint.Color.rgb(100, 116, 139));
        
        javafx.scene.text.Text subtitleText = new javafx.scene.text.Text("Upload your first certificate to see your achievement graph!");
        subtitleText.setFont(javafx.scene.text.Font.font("SF Pro Display", javafx.scene.text.FontWeight.NORMAL, 16));
        subtitleText.setFill(javafx.scene.paint.Color.rgb(148, 163, 184));
        
        emptyBox.getChildren().addAll(titleText, subtitleText);
        graphPane.getChildren().add(emptyBox);
    }
    
    private void createCurvedConnection(double x1, double y1, double x2, double y2) {
        // Calculate control point for curve
        double midX = (x1 + x2) / 2;
        double midY = (y1 + y2) / 2;
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dist = Math.sqrt(dx * dx + dy * dy);
        
        double offsetX = -dy / dist * (dist * 0.2);
        double offsetY = dx / dist * (dist * 0.2);
        double ctrlX = midX + offsetX;
        double ctrlY = midY + offsetY;
        
        // Create glow effect using QuadCurve
        javafx.scene.shape.QuadCurve glowCurve = new javafx.scene.shape.QuadCurve();
        glowCurve.setStartX(x1);
        glowCurve.setStartY(y1);
        glowCurve.setControlX(ctrlX);
        glowCurve.setControlY(ctrlY);
        glowCurve.setEndX(x2);
        glowCurve.setEndY(y2);
        glowCurve.setStroke(javafx.scene.paint.Color.rgb(99, 102, 241, 0.3));
        glowCurve.setStrokeWidth(10);  // Increased from 6 to 10 for larger canvas
        glowCurve.setFill(null);
        glowCurve.setEffect(new javafx.scene.effect.GaussianBlur(5));  // Increased blur from 3 to 5
        
        // Create main curve with gradient
        javafx.scene.shape.QuadCurve mainCurve = new javafx.scene.shape.QuadCurve();
        mainCurve.setStartX(x1);
        mainCurve.setStartY(y1);
        mainCurve.setControlX(ctrlX);
        mainCurve.setControlY(ctrlY);
        mainCurve.setEndX(x2);
        mainCurve.setEndY(y2);
        
        javafx.scene.paint.LinearGradient lineGradient = new javafx.scene.paint.LinearGradient(
            x1, y1, x2, y2, false, javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, javafx.scene.paint.Color.rgb(139, 92, 246, 0.8)),
            new javafx.scene.paint.Stop(1, javafx.scene.paint.Color.rgb(59, 130, 246, 0.8))
        );
        mainCurve.setStroke(lineGradient);
        mainCurve.setStrokeWidth(4);  // Increased from 2.5 to 4 for larger canvas
        mainCurve.setFill(null);
        
        // Add hover effect for connections
        mainCurve.setOnMouseEntered(e -> {
            mainCurve.setStrokeWidth(6);  // Increased from 3.5 to 6
            glowCurve.setStroke(javafx.scene.paint.Color.rgb(99, 102, 241, 0.6));
        });
        mainCurve.setOnMouseExited(e -> {
            mainCurve.setStrokeWidth(4);  // Increased from 2.5 to 4
            glowCurve.setStroke(javafx.scene.paint.Color.rgb(99, 102, 241, 0.3));
        });
        
        graphPane.getChildren().addAll(glowCurve, mainCurve);
    }
    
    private void createInteractiveNode(double x, double y, String title, String category, String status, JsonNode nodeData) {
        double nodeRadius = 50;  // Increased from 35 to 50 for larger canvas
        
        // Category-based color scheme
        javafx.scene.paint.Color primaryColor;
        javafx.scene.paint.Color secondaryColor;
        String emoji;
        
        switch (category.toLowerCase()) {
            case "course":
                primaryColor = javafx.scene.paint.Color.rgb(59, 130, 246);
                secondaryColor = javafx.scene.paint.Color.rgb(37, 99, 235);
                emoji = "📚";
                break;
            case "seminar":
                primaryColor = javafx.scene.paint.Color.rgb(168, 85, 247);
                secondaryColor = javafx.scene.paint.Color.rgb(126, 34, 206);
                emoji = "🎓";
                break;
            case "competition":
                primaryColor = javafx.scene.paint.Color.rgb(245, 158, 11);
                secondaryColor = javafx.scene.paint.Color.rgb(217, 119, 6);
                emoji = "🏆";
                break;
            default:
                primaryColor = javafx.scene.paint.Color.rgb(16, 185, 129);
                secondaryColor = javafx.scene.paint.Color.rgb(5, 150, 105);
                emoji = "⭐";
        }
        
        // Create node group
        javafx.scene.Group nodeGroup = new javafx.scene.Group();
        
        // Outer glow circle
        javafx.scene.shape.Circle glowCircle = new javafx.scene.shape.Circle(x, y, nodeRadius + 15);
        javafx.scene.paint.RadialGradient glow = new javafx.scene.paint.RadialGradient(
            0, 0, 0.5, 0.5, 0.5, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, javafx.scene.paint.Color.rgb(
                (int)(primaryColor.getRed() * 255),
                (int)(primaryColor.getGreen() * 255),
                (int)(primaryColor.getBlue() * 255), 0.4)),
            new javafx.scene.paint.Stop(1, javafx.scene.paint.Color.TRANSPARENT)
        );
        glowCircle.setFill(glow);
        
        // Main node circle
        javafx.scene.shape.Circle mainCircle = new javafx.scene.shape.Circle(x, y, nodeRadius);
        javafx.scene.paint.RadialGradient nodeGradient = new javafx.scene.paint.RadialGradient(
            0, 0, 0.3, 0.3, 1, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, primaryColor),
            new javafx.scene.paint.Stop(1, secondaryColor)
        );
        mainCircle.setFill(nodeGradient);
        mainCircle.setEffect(new javafx.scene.effect.DropShadow(15, javafx.scene.paint.Color.rgb(0, 0, 0, 0.4)));
        
        // Inner highlight
        javafx.scene.shape.Circle highlightCircle = new javafx.scene.shape.Circle(x - nodeRadius/3, y - nodeRadius/3, nodeRadius * 0.4);
        javafx.scene.paint.RadialGradient highlight = new javafx.scene.paint.RadialGradient(
            0, 0, 0.5, 0.5, 0.5, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
            new javafx.scene.paint.Stop(0, javafx.scene.paint.Color.rgb(255, 255, 255, 0.3)),
            new javafx.scene.paint.Stop(1, javafx.scene.paint.Color.TRANSPARENT)
        );
        highlightCircle.setFill(highlight);
        
        // Emoji icon - larger for bigger canvas
        javafx.scene.text.Text emojiText = new javafx.scene.text.Text(x - 18, y + 12, emoji);
        emojiText.setFont(javafx.scene.text.Font.font("Arial", 36));  // Increased from 24 to 36
        emojiText.setFill(javafx.scene.paint.Color.WHITE);
        
        // Status indicator - larger for bigger canvas
        if (status.equals("APPROVED")) {
            javafx.scene.shape.Circle statusCircle = new javafx.scene.shape.Circle(x + nodeRadius - 15, y - nodeRadius + 15, 10);  // Increased from 7 to 10
            statusCircle.setFill(javafx.scene.paint.Color.rgb(34, 197, 94));
            javafx.scene.text.Text checkMark = new javafx.scene.text.Text(x + nodeRadius - 19, y - nodeRadius + 20, "✓");
            checkMark.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 14));  // Increased from 10 to 14
            checkMark.setFill(javafx.scene.paint.Color.WHITE);
            nodeGroup.getChildren().addAll(statusCircle, checkMark);
        }
        
        // Title with shadow - larger fonts
        String displayTitle = title.length() > 25 ? title.substring(0, 23) + "..." : title;  // Allow more characters
        javafx.scene.text.Text titleShadow = new javafx.scene.text.Text(x - displayTitle.length() * 5, y + nodeRadius + 32, displayTitle);
        titleShadow.setFont(javafx.scene.text.Font.font("SF Pro Display", javafx.scene.text.FontWeight.SEMI_BOLD, 18));  // Increased from 13 to 18
        titleShadow.setFill(javafx.scene.paint.Color.rgb(0, 0, 0, 0.5));
        
        javafx.scene.text.Text titleText = new javafx.scene.text.Text(x - displayTitle.length() * 5, y + nodeRadius + 30, displayTitle);
        titleText.setFont(javafx.scene.text.Font.font("SF Pro Display", javafx.scene.text.FontWeight.SEMI_BOLD, 18));  // Increased from 13 to 18
        titleText.setFill(javafx.scene.paint.Color.rgb(226, 232, 240));
        
        // Category tag - larger font
        javafx.scene.text.Text categoryText = new javafx.scene.text.Text(x - category.length() * 3.5, y + nodeRadius + 50, category);
        categoryText.setFont(javafx.scene.text.Font.font("SF Pro Display", javafx.scene.text.FontWeight.NORMAL, 14));  // Increased from 10 to 14
        categoryText.setFill(javafx.scene.paint.Color.rgb(148, 163, 184, 0.8));
        
        nodeGroup.getChildren().addAll(glowCircle, mainCircle, highlightCircle, emojiText, titleShadow, titleText, categoryText);
        
        // Create tooltip with full certificate info
        Tooltip tooltip = new Tooltip(
            "📜 " + title + "\n" +
            "📂 Category: " + category + "\n" +
            "✅ Status: " + status + "\n" +
            (nodeData.has("uploadedAt") ? "📅 Uploaded: " + formatDate(nodeData.get("uploadedAt").asText()) : "")
        );
        tooltip.setStyle("-fx-font-size: 12px; -fx-background-color: rgba(30, 41, 59, 0.95); -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 10;");
        Tooltip.install(mainCircle, tooltip);
        
        // Add hover effects with scale animation
        javafx.animation.ScaleTransition scaleUp = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(200), nodeGroup);
        scaleUp.setToX(1.15);
        scaleUp.setToY(1.15);
        
        javafx.animation.ScaleTransition scaleDown = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(200), nodeGroup);
        scaleDown.setToX(1.0);
        scaleDown.setToY(1.0);
        
        mainCircle.setOnMouseEntered(e -> {
            scaleUp.playFromStart();
            mainCircle.setEffect(new javafx.scene.effect.DropShadow(25, primaryColor));
            mainCircle.setCursor(javafx.scene.Cursor.HAND);
        });
        
        mainCircle.setOnMouseExited(e -> {
            scaleDown.playFromStart();
            mainCircle.setEffect(new javafx.scene.effect.DropShadow(15, javafx.scene.paint.Color.rgb(0, 0, 0, 0.4)));
        });
        
        // Add click handler
        mainCircle.setOnMouseClicked(e -> {
            System.out.println("Clicked certificate: " + title);
            // Could add navigation or detail view here
        });
        
        // Add fade-in animation
        javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(javafx.util.Duration.millis(600), nodeGroup);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
        
        graphPane.getChildren().add(nodeGroup);
    }

    private int findNodeIndex(List<JsonNode> nodes, String id) {
        for (int i = 0; i < nodes.size(); i++) {
            JsonNode n = nodes.get(i);
            if (n.has("id") && n.get("id").asText().equals(id)) return i;
            if (n.has("certificateId") && n.get("certificateId").asText().equals(id)) return i;
        }
        return -1;
    }

    private void loadCertificates() {
        data.clear();
        RequestHelper.runWithRetry(() -> {
            JsonNode user = Session.getCurrentUser(); if (user == null) return null; String id = user.has("id") ? user.get("id").asText() : user.path("userId").asText(""); if (id.isBlank()) return null; return client.getJsonNode("/certificates/student/" + id);
        }, resp -> {
            if (resp == null) return;
            if (resp.isArray()) {
                for (JsonNode c : resp) {
                    String title = c.path("title").asText("");
                    String category = c.path("category").asText("");
                    String date = formatDate(c.path("uploadedAt").asText(c.path("createdAt").asText("")));
                    String status = c.path("approvalStatus").asText(c.path("status").asText(""));
                    String fileName = c.path("fileName").asText(c.path("fileDownloadUrl").asText(""));
                    CertificateRow row = new CertificateRow(title, category, date, status, fileName);
                    Platform.runLater(() -> data.add(row));
                }
            } else if (resp.has("certificates") && resp.get("certificates").isArray()) {
                for (JsonNode c : resp.get("certificates")) {
                    String title = c.path("title").asText("");
                    String category = c.path("category").asText("");
                    String date = formatDate(c.path("uploadedAt").asText(c.path("createdAt").asText("")));
                    String status = c.path("approvalStatus").asText(c.path("status").asText(""));
                    String fileName = c.path("fileName").asText(c.path("fileDownloadUrl").asText(""));
                    CertificateRow row = new CertificateRow(title, category, date, status, fileName);
                    Platform.runLater(() -> data.add(row));
                }
            }
            Platform.runLater(() -> {
                categoryFilter.getItems().clear(); categoryFilter.getItems().add("All"); data.stream().map(CertificateRow::getCategory).distinct().sorted().forEach(categoryFilter.getItems()::add); categoryFilter.setValue("All");
                updateTotalCount();
                updateDashboardStats(); // Update stats when certificates load
            });
        }, ex -> AlertUtil.showError("Load certificates failed", ex.getMessage()), 2, 1000L);
    }

    private void updateTotalCount() {
        if (totalCountLabel != null) {
            totalCountLabel.setText("Total: " + data.size());
        }
    }

    private String formatDate(String isoDate) {
        if (isoDate == null || isoDate.isBlank()) return "N/A";
        try {
            // Parse ISO date-time format (e.g., "2025-11-08T10:30:45")
            if (isoDate.contains("T")) {
                String dateOnly = isoDate.substring(0, isoDate.indexOf("T"));
                LocalDate date = LocalDate.parse(dateOnly);
                return date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
            }
            // Try to parse as LocalDate directly
            LocalDate date = LocalDate.parse(isoDate);
            return date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
        } catch (Exception e) {
            return isoDate; // Return original if parsing fails
        }
    }

    private void applyFilters() {
        String text = searchField.getText();
        String selectedCat = categoryFilter.getValue();
        LocalDate from = startDate.getValue();
        LocalDate to = endDate.getValue();

        filteredData.setPredicate(row -> {
            // text match in title, category, status
            boolean textMatch = true;
            if (text != null && !text.isBlank()) {
                String q = text.toLowerCase();
                textMatch = row.getTitle().toLowerCase().contains(q) || row.getCategory().toLowerCase().contains(q) || row.getStatus().toLowerCase().contains(q);
            }
            if (!textMatch) return false;
            // category
            if (selectedCat != null && !selectedCat.equals("All") && !selectedCat.isBlank()) {
                if (!row.getCategory().equalsIgnoreCase(selectedCat)) return false;
            }
            // date range
            if ((from != null) || (to != null)) {
                LocalDate d = row.getDateValue();
                if (d == null) return false;
                if (from != null && d.isBefore(from)) return false;
                if (to != null && d.isAfter(to)) return false;
            }
            return true;
        });
    }

    @FXML
    private void onBackClicked() {
        try {
            SceneManager.getInstance().goBack();
        } catch (IOException e) {
            new Alert(Alert.AlertType.WARNING, "Cannot go back: " + e.getMessage()).show();
        }
    }

    @FXML
    private void onHomeClicked() {
        try {
            SceneManager.getInstance().switchToStudentDashboard();
        } catch (IOException e) {
            new Alert(Alert.AlertType.WARNING, "Cannot go home: " + e.getMessage()).show();
        }
    }

    @FXML
    private void onLogoutClicked() {
        UserSession.logout();
    }

    @FXML
    private void onStatsClicked() {
        // Navigate to stats page within dashboard
        onNavStatsClicked();
    }

    @FXML
    private void onViewTimelineClicked() {
        // Navigate to timeline page within dashboard
        onNavTimelineClicked();
    }

    // Navigation methods for modern dashboard
    @FXML
    private void onNavHomeClicked() {
        showPage(homePage);
        setActiveTab(navHome);
        updateDashboardStats();
    }

    @FXML
    private void onNavCertificatesClicked() {
        showPage(certificatesPage);
        setActiveTab(navCertificates);
    }

    @FXML
    private void onNavTimelineClicked() {
        showPage(timelinePage);
        setActiveTab(navTimeline);
        loadTimelineData();
    }

    @FXML
    private void onNavStatsClicked() {
        showPage(statsPage);
        setActiveTab(navStats);
        loadStatisticsData();
    }

    @FXML
    private void onNavGraphClicked() {
        showPage(graphPage);
        setActiveTab(navGraph);
        if (graphPane != null) {
            // Load and draw the graph
            RequestHelper.runWithRetry(() -> {
                JsonNode user = Session.getCurrentUser(); if (user == null) return null; String id = user.has("id") ? user.get("id").asText() : user.path("userId").asText(""); if (id.isBlank()) return null; return client.getJsonNode("/certificates/graph/" + id);
            }, graph -> Platform.runLater(() -> drawGraph(graph)), ex -> AlertUtil.showError("Load graph failed", ex.getMessage()), 2, 1000L);
        }
    }

    private void showPage(javafx.scene.Node page) {
        if (homePage != null) { homePage.setVisible(false); homePage.setManaged(false); }
        if (certificatesPage != null) { certificatesPage.setVisible(false); certificatesPage.setManaged(false); }
        if (timelinePage != null) { timelinePage.setVisible(false); timelinePage.setManaged(false); }
        if (statsPage != null) { statsPage.setVisible(false); statsPage.setManaged(false); }
        if (graphPage != null) { graphPage.setVisible(false); graphPage.setManaged(false); }
        
        if (page != null) {
            page.setVisible(true);
            page.setManaged(true);
        }
    }

    private void setActiveTab(javafx.scene.control.Button activeTab) {
        if (navHome != null) navHome.getStyleClass().remove("nav-tab-active");
        if (navCertificates != null) navCertificates.getStyleClass().remove("nav-tab-active");
        if (navTimeline != null) navTimeline.getStyleClass().remove("nav-tab-active");
        if (navStats != null) navStats.getStyleClass().remove("nav-tab-active");
        if (navGraph != null) navGraph.getStyleClass().remove("nav-tab-active");
        
        if (activeTab != null && !activeTab.getStyleClass().contains("nav-tab-active")) {
            activeTab.getStyleClass().add("nav-tab-active");
        }
    }

    private void updateDashboardStats() {
        // Count certificates by status
        int total = data.size();
        int approved = (int) data.stream().filter(row -> "APPROVED".equalsIgnoreCase(row.getStatus())).count();
        int pending = (int) data.stream().filter(row -> "PENDING".equalsIgnoreCase(row.getStatus())).count();
        int rejected = (int) data.stream().filter(row -> "REJECTED".equalsIgnoreCase(row.getStatus())).count();
        
        if (totalCertsLabel != null) totalCertsLabel.setText(String.valueOf(total));
        if (approvedCertsLabel != null) approvedCertsLabel.setText(String.valueOf(approved));
        if (pendingCertsLabel != null) pendingCertsLabel.setText(String.valueOf(pending));
        if (rejectedCertsLabel != null) rejectedCertsLabel.setText(String.valueOf(rejected));
        
        // Update welcome message with user name
        if (welcomeLabel != null) {
            JsonNode user = UserSession.getCurrentUser();
            if (user != null) {
                String username = user.path("username").asText(user.path("name").asText("Student"));
                welcomeLabel.setText("Welcome back, " + username + "!");
            }
        }
        
        // Update recent certificates list (last 5)
        if (recentCertsList != null) {
            ObservableList<String> recentItems = FXCollections.observableArrayList();
            int count = Math.min(5, data.size());
            for (int i = 0; i < count; i++) {
                CertificateRow row = data.get(i);
                String statusIcon = getStatusIcon(row.getStatus());
                recentItems.add(statusIcon + " " + row.getTitle() + " - " + row.getCategory());
            }
            if (recentItems.isEmpty()) {
                recentItems.add("No certificates yet. Upload your first one!");
            }
            recentCertsList.setItems(recentItems);
        }
    }

    private String getStatusIcon(String status) {
        if (status == null) return "⏳";
        switch (status.toUpperCase()) {
            case "APPROVED": return "✅";
            case "REJECTED": return "❌";
            case "PENDING": return "⏳";
            default: return "📄";
        }
    }

    public static class CertificateRow {
        private final SimpleStringProperty title;
        private final SimpleStringProperty category;
        private final SimpleStringProperty date;
        private final SimpleStringProperty status;
        private final String fileName;
        private LocalDate dateValue;

        public CertificateRow(String title, String category, String date, String status, String fileName) {
            this.title = new SimpleStringProperty(title);
            this.category = new SimpleStringProperty(category);
            this.date = new SimpleStringProperty(date);
            this.status = new SimpleStringProperty(status);
            this.fileName = fileName;
            // try to parse date into LocalDate for filtering
            this.dateValue = parseDateToLocalDate(date);
        }

        private static LocalDate parseDateToLocalDate(String s) {
            if (s == null || s.isBlank()) return null;
            // try several common formats
            try {
                // ISO date-time
                return LocalDate.parse(s, DateTimeFormatter.ISO_DATE);
            } catch (DateTimeParseException ignored) {}
            try {
                return LocalDate.parse(s, DateTimeFormatter.ISO_DATE_TIME);
            } catch (DateTimeParseException ignored) {}
            try {
                // fallback: take first 10 chars yyyy-MM-dd
                if (s.length() >= 10) return LocalDate.parse(s.substring(0,10));
            } catch (Exception ignored) {}
            return null;
        }

        public LocalDate getDateValue() { return dateValue; }

        public String getTitle() { return title.get(); }
        public String getCategory() { return category.get(); }
        public String getDate() { return date.get(); }
        public String getStatus() { return status.get(); }
        public String getFileName() { return fileName; }
    }
    
    // Timeline data loading
    private void loadTimelineData() {
        if (timelineBox == null) return;
        
        // Initialize timeline groupBy if needed
        if (timelineGroupBy != null && timelineGroupBy.getItems().isEmpty()) {
            timelineGroupBy.getItems().addAll("All Time", "This Year", "This Month", "This Week");
            timelineGroupBy.setValue("All Time");
        }
        
        RequestHelper.runWithRetry(() -> {
            JsonNode user = Session.getCurrentUser();
            if (user == null) return null;
            String id = user.has("id") ? user.get("id").asText() : user.path("userId").asText("");
            if (id.isBlank()) return null;
            return client.getJsonNode("/certificates/student/" + id);
        }, result -> {
            if (result == null || timelineBox == null) return;
            Platform.runLater(() -> {
                timelineBox.getChildren().clear();
                
                if (result.isArray()) {
                    for (JsonNode cert : result) {
                        String title = cert.path("title").asText("Untitled");
                        String date = cert.path("uploadedAt").asText(cert.path("createdAt").asText("Unknown"));
                        String status = cert.path("approvalStatus").asText(cert.path("status").asText("PENDING"));
                        
                        // Create timeline item
                        javafx.scene.layout.VBox timelineItem = new javafx.scene.layout.VBox(8);
                        timelineItem.getStyleClass().add("timeline-item");
                        
                        javafx.scene.control.Label dateLabel = new javafx.scene.control.Label(formatDate(date));
                        dateLabel.getStyleClass().add("timeline-date");
                        
                        javafx.scene.control.Label titleLabel = new javafx.scene.control.Label(title);
                        titleLabel.getStyleClass().add("timeline-title");
                        titleLabel.setWrapText(true);
                        titleLabel.setMaxWidth(200);
                        
                        javafx.scene.control.Label statusLabel = new javafx.scene.control.Label(status);
                        statusLabel.getStyleClass().addAll("status-badge", "status-" + status.toLowerCase());
                        
                        timelineItem.getChildren().addAll(dateLabel, titleLabel, statusLabel);
                        timelineBox.getChildren().add(timelineItem);
                    }
                }
                
                if (timelineBox.getChildren().isEmpty()) {
                    javafx.scene.control.Label emptyLabel = new javafx.scene.control.Label("No certificates yet");
                    emptyLabel.getStyleClass().add("empty-message");
                    timelineBox.getChildren().add(emptyLabel);
                }
            });
        }, ex -> AlertUtil.showError("Load Timeline Failed", ex.getMessage()), 2, 1000L);
    }
    
    @FXML
    private void onRefreshTimeline() {
        loadTimelineData();
    }
    
    // Statistics data loading
    private void loadStatisticsData() {
        if (statsTotal == null) return;
        
        RequestHelper.runWithRetry(() -> {
            JsonNode user = Session.getCurrentUser();
            if (user == null) return null;
            String id = user.has("id") ? user.get("id").asText() : user.path("userId").asText("");
            if (id.isBlank()) return null;
            return client.getJsonNode("/certificates/student/" + id);
        }, result -> {
            if (result == null) return;
            
            final int[] counts = {0, 0, 0, 0}; // total, approved, pending, rejected
            final java.util.Map<String, Integer> categoryMap = new java.util.HashMap<>();
            
            if (result.isArray()) {
                counts[0] = result.size();
                for (JsonNode cert : result) {
                    String status = cert.path("approvalStatus").asText(cert.path("status").asText("PENDING")).toUpperCase();
                    String category = cert.path("category").asText("Other");
                    
                    switch (status) {
                        case "APPROVED": counts[1]++; break;
                        case "PENDING": counts[2]++; break;
                        case "REJECTED": counts[3]++; break;
                    }
                    
                    categoryMap.put(category, categoryMap.getOrDefault(category, 0) + 1);
                }
            }
            
            Platform.runLater(() -> {
                // Update stat labels
                if (statsTotal != null) statsTotal.setText(String.valueOf(counts[0]));
                if (statsApproved != null) statsApproved.setText(String.valueOf(counts[1]));
                if (statsPending != null) statsPending.setText(String.valueOf(counts[2]));
                if (statsRejected != null) statsRejected.setText(String.valueOf(counts[3]));
                
                // Calculate achievement score (approved * 10)
                int score = counts[1] * 10;
                if (achievementScore != null) achievementScore.setText(String.valueOf(score));
                
                // Update pie chart
                if (categoryPieChart != null) {
                    categoryPieChart.getData().clear();
                    for (java.util.Map.Entry<String, Integer> entry : categoryMap.entrySet()) {
                        javafx.scene.chart.PieChart.Data slice = new javafx.scene.chart.PieChart.Data(
                            entry.getKey() + " (" + entry.getValue() + ")", 
                            entry.getValue()
                        );
                        categoryPieChart.getData().add(slice);
                    }
                }
                
                // Update line chart - simplified timeline
                if (timelineLineChart != null) {
                    timelineLineChart.getData().clear();
                    javafx.scene.chart.XYChart.Series<String, Number> series = new javafx.scene.chart.XYChart.Series<>();
                    series.setName("Certificates");
                    
                    // Simple cumulative count (in real app, group by date)
                    series.getData().add(new javafx.scene.chart.XYChart.Data<>("Start", 0));
                    series.getData().add(new javafx.scene.chart.XYChart.Data<>("Current", counts[0]));
                    
                    timelineLineChart.getData().add(series);
                }
            });
        }, ex -> AlertUtil.showError("Load Statistics Failed", ex.getMessage()), 2, 1000L);
    }
    
    @FXML
    private void onExportStatsPdf() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Export Statistics Report");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Document", "*.pdf"));
        fc.setInitialFileName("statistics-report-" + java.time.LocalDate.now() + ".pdf");
        File out = fc.showSaveDialog(statsTotal.getScene().getWindow());
        if (out == null) return;

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                try (PDDocument doc = new PDDocument()) {
                    PDPage page = new PDPage(PDRectangle.A4);
                    doc.addPage(page);
                    
                    try (PDPageContentStream content = new PDPageContentStream(doc, page)) {
                        float margin = 50;
                        float yPosition = page.getMediaBox().getHeight() - margin;
                        float pageWidth = page.getMediaBox().getWidth();
                        
                        // Get user info
                        JsonNode user = Session.getCurrentUser();
                        String username = user != null ? user.path("username").asText("Student") : "Student";
                        String fullName = user != null ? user.path("fullName").asText(username) : username;
                        
                        // Title
                        content.setFont(PDType1Font.HELVETICA_BOLD, 24);
                        content.beginText();
                        content.newLineAtOffset(margin, yPosition);
                        content.showText("Certificate Statistics Report");
                        content.endText();
                        yPosition -= 30;
                        
                        // Student info
                        content.setFont(PDType1Font.HELVETICA, 12);
                        content.beginText();
                        content.newLineAtOffset(margin, yPosition);
                        content.showText("Student: " + fullName + " (" + username + ")");
                        content.endText();
                        yPosition -= 20;
                        
                        content.beginText();
                        content.newLineAtOffset(margin, yPosition);
                        content.showText("Generated: " + java.time.LocalDateTime.now().format(
                            java.time.format.DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' hh:mm a")
                        ));
                        content.endText();
                        yPosition -= 40;
                        
                        // Draw line
                        content.setLineWidth(2);
                        content.moveTo(margin, yPosition);
                        content.lineTo(pageWidth - margin, yPosition);
                        content.stroke();
                        yPosition -= 30;
                        
                        // Overall Statistics Section
                        content.setFont(PDType1Font.HELVETICA_BOLD, 16);
                        content.beginText();
                        content.newLineAtOffset(margin, yPosition);
                        content.showText("Overall Statistics");
                        content.endText();
                        yPosition -= 25;
                        
                        content.setFont(PDType1Font.HELVETICA, 12);
                        String[] stats = {
                            "Total Certificates: " + (statsTotal != null ? statsTotal.getText() : "0"),
                            "Approved: " + (statsApproved != null ? statsApproved.getText() : "0"),
                            "Pending: " + (statsPending != null ? statsPending.getText() : "0"),
                            "Rejected: " + (statsRejected != null ? statsRejected.getText() : "0"),
                            "Achievement Score: " + (achievementScore != null ? achievementScore.getText() : "0")
                        };
                        
                        for (String stat : stats) {
                            content.beginText();
                            content.newLineAtOffset(margin + 20, yPosition);
                            content.showText("• " + stat);
                            content.endText();
                            yPosition -= 20;
                        }
                        yPosition -= 20;
                        
                        // Category Breakdown Section
                        content.setFont(PDType1Font.HELVETICA_BOLD, 16);
                        content.beginText();
                        content.newLineAtOffset(margin, yPosition);
                        content.showText("Category Breakdown");
                        content.endText();
                        yPosition -= 25;
                        
                        content.setFont(PDType1Font.HELVETICA, 12);
                        if (categoryPieChart != null && categoryPieChart.getData() != null) {
                            for (javafx.scene.chart.PieChart.Data data : categoryPieChart.getData()) {
                                content.beginText();
                                content.newLineAtOffset(margin + 20, yPosition);
                                content.showText("• " + data.getName());
                                content.endText();
                                yPosition -= 20;
                                
                                if (yPosition < margin + 100) {
                                    // New page needed
                                    content.close();
                                    PDPage newPage = new PDPage(PDRectangle.A4);
                                    doc.addPage(newPage);
                                    try (PDPageContentStream newContent = new PDPageContentStream(doc, newPage)) {
                                        yPosition = newPage.getMediaBox().getHeight() - margin;
                                        newContent.setFont(PDType1Font.HELVETICA, 12);
                                    }
                                    return null;
                                }
                            }
                        } else {
                            content.beginText();
                            content.newLineAtOffset(margin + 20, yPosition);
                            content.showText("• No category data available");
                            content.endText();
                            yPosition -= 20;
                        }
                        yPosition -= 20;
                        
                        // Certificate Details Section
                        if (yPosition > margin + 150) {
                            content.setFont(PDType1Font.HELVETICA_BOLD, 16);
                            content.beginText();
                            content.newLineAtOffset(margin, yPosition);
                            content.showText("Certificate Details");
                            content.endText();
                            yPosition -= 25;
                            
                            content.setFont(PDType1Font.HELVETICA, 11);
                            
                            // Get certificate data
                            if (data != null && !data.isEmpty()) {
                                int count = 0;
                                for (CertificateRow cert : data) {
                                    if (count >= 15) break; // Limit to avoid page overflow
                                    
                                    String certInfo = String.format("• %s - %s (%s)", 
                                        cert.getTitle(), 
                                        cert.getCategory(), 
                                        cert.getStatus()
                                    );
                                    
                                    content.beginText();
                                    content.newLineAtOffset(margin + 10, yPosition);
                                    content.showText(certInfo);
                                    content.endText();
                                    yPosition -= 18;
                                    count++;
                                    
                                    if (yPosition < margin + 50) break;
                                }
                                
                                if (data.size() > 15) {
                                    yPosition -= 10;
                                    content.setFont(PDType1Font.HELVETICA_OBLIQUE, 10);
                                    content.beginText();
                                    content.newLineAtOffset(margin + 10, yPosition);
                                    content.showText("... and " + (data.size() - 15) + " more certificates");
                                    content.endText();
                                }
                            } else {
                                content.beginText();
                                content.newLineAtOffset(margin + 20, yPosition);
                                content.showText("• No certificates found");
                                content.endText();
                            }
                        }
                        
                        // Footer
                        content.setFont(PDType1Font.HELVETICA_OBLIQUE, 10);
                        content.beginText();
                        content.newLineAtOffset(margin, margin - 20);
                        content.showText("Generated by Student Certificate Management System");
                        content.endText();
                    }
                    
                    doc.save(out);
                    Platform.runLater(() -> {
                        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                        successAlert.setTitle("Export Successful");
                        successAlert.setHeaderText("Statistics Exported");
                        successAlert.setContentText("Statistics report has been saved to:\n" + out.getAbsolutePath());
                        successAlert.showAndWait();
                    });
                    
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                        errorAlert.setTitle("Export Failed");
                        errorAlert.setHeaderText("Failed to Export Statistics");
                        errorAlert.setContentText("Error: " + e.getMessage());
                        errorAlert.showAndWait();
                    });
                    e.printStackTrace();
                }
                return null;
            }
        };
        
        new Thread(task).start();
    }
}
