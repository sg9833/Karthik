package com.example.studentclient.controller;

import com.example.studentclient.service.Session;
import com.example.studentclient.service.RestClient;
import com.example.studentclient.service.ApiException;
import com.example.studentclient.util.RequestHelper;
import com.example.studentclient.util.AlertUtil;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.SnapshotParameters;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class StatisticsController {

    @FXML
    private Label totalUploadedLabel;
    @FXML
    private Label approvedLabel;
    @FXML
    private Label pendingLabel;
    @FXML
    private Label rejectedLabel;
    @FXML
    private Label scoreLabel;

    @FXML
    private PieChart categoryPie;

    @FXML
    private LineChart<String, Number> timelineChart;

    private final RestClient client = Session.getClient();

    @FXML
    public void initialize() {
        loadStatistics();
    }

    private void loadStatistics() {
        RequestHelper.runWithRetry(() -> {
            JsonNode user = Session.getCurrentUser();
            if (user == null) return null;
            String id = user.has("id") ? user.get("id").asText() : user.path("userId").asText("");
            if (id.isBlank()) return null;
            return client.getJsonNode("/certificates/student/" + id);
        }, resp -> {
            if (resp == null) return;
            // resp is array of certificates
            int total = 0; int approved = 0; int pending = 0; int rejected = 0; int score = 0;
            Map<String, Integer> byCategory = new HashMap<>();
            Map<String, Integer> byDate = new HashMap<>();

            Iterator<JsonNode> iter = resp.elements();
            while (iter.hasNext()) {
                JsonNode c = iter.next();
                total++;
                String status = c.path("approvalStatus").asText(c.path("status").asText("PENDING"));
                if ("APPROVED".equalsIgnoreCase(status) || "ACCEPTED".equalsIgnoreCase(status)) { approved++; score += 3; }
                else if ("REJECTED".equalsIgnoreCase(status)) { rejected++; score -= 1; }
                else { pending++; score += 1; }

                String cat = c.path("category").asText("Uncategorized");
                byCategory.put(cat, byCategory.getOrDefault(cat, 0) + 1);

                String dateStr = c.path("uploadedAt").asText(c.path("createdAt").asText(""));
                String day = "unknown";
                if (dateStr != null && !dateStr.isBlank()) {
                    try {
                        LocalDate d = LocalDate.parse(dateStr.substring(0,10));
                        day = d.toString();
                    } catch (Exception ex) {
                        day = dateStr.length()>=10 ? dateStr.substring(0,10) : dateStr;
                    }
                }
                byDate.put(day, byDate.getOrDefault(day, 0) + 1);
            }

            final int fTotal = total, fApproved = approved, fPending = pending, fRejected = rejected, fScore = score;
            final Map<String, Integer> fByCategory = byCategory;
            final Map<String, Integer> fByDate = byDate;

            // update UI (this callback runs on FX thread)
            totalUploadedLabel.setText(String.valueOf(fTotal));
            approvedLabel.setText(String.valueOf(fApproved));
            pendingLabel.setText(String.valueOf(fPending));
            rejectedLabel.setText(String.valueOf(fRejected));
            scoreLabel.setText(String.valueOf(fScore));

            categoryPie.getData().clear();
            fByCategory.forEach((k,v) -> categoryPie.getData().add(new PieChart.Data(k, v)));

            timelineChart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Certificates");
            fByDate.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e -> series.getData().add(new XYChart.Data<>(e.getKey(), e.getValue())));
            timelineChart.getData().add(series);

        }, ex -> AlertUtil.showError("Failed to load stats", ex.getMessage()), 2, 1000L);
    }

    @FXML
    private void onBackClicked() {
        try { com.example.studentclient.ui.SceneManager.getInstance().goBack(); }
        catch (IOException e) { new Alert(Alert.AlertType.WARNING, "Cannot go back: " + e.getMessage()).show(); }
    }

    @FXML
    private void onExportPdfClicked() {
        // snapshot the center pane (charts + totals)
        Pane root = (Pane) categoryPie.getParent().getParent(); // VBox center
        WritableImage img = root.snapshot(new SnapshotParameters(), null);
        BufferedImage bimg = SwingFXUtils.fromFXImage(img, null);

        Task<Void> t = new Task<>() {
            @Override
            protected Void call() throws Exception {
                File out = new File(System.getProperty("user.home"), "certificate-stats.pdf");
                try (PDDocument doc = new PDDocument()) {
                    PDPage page = new PDPage(new PDRectangle(bimg.getWidth(), bimg.getHeight()));
                    doc.addPage(page);
                    org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject pdImage = LosslessFactory.createFromImage(doc, bimg);
                    try (var content = doc.getPage(0).getContents()) {
                        // we will use PDPageContentStream instead
                    }
                    try (var cs = new org.apache.pdfbox.pdmodel.PDPageContentStream(doc, page)) {
                        cs.drawImage(pdImage, 0, 0, bimg.getWidth(), bimg.getHeight());
                    }
                    doc.save(out);
                }
                return null;
            }
        };
        t.setOnSucceeded(ev -> Platform.runLater(() -> new Alert(Alert.AlertType.INFORMATION, "Exported statistics to: " + System.getProperty("user.home") + "/certificate-stats.pdf").show()));
        t.setOnFailed(ev -> Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, "Export failed: " + t.getException().getMessage()).show()));
        new Thread(t).start();
    }
}
