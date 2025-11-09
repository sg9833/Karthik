package com.example.studentclient.controller;

import com.example.studentclient.service.Session;
import com.example.studentclient.service.RestClient;
import com.example.studentclient.service.ApiException;
import com.example.studentclient.util.RequestHelper;
import com.example.studentclient.util.AlertUtil;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseButton;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Renders an achievement graph on a Canvas. Supports timeline (chronological left->right), clickable nodes,
 * pan and zoom, and different colors for approval status.
 */
public class AchievementGraphController {

    @FXML private ScrollPane scrollPane;
    @FXML private Canvas graphCanvas;
    @FXML private Slider zoomSlider;
    @FXML private Button onFit;

    private final RestClient client = Session.getClient();

    private final List<NodeItem> nodes = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();

    // transform state
    private double offsetX = 0;
    private double offsetY = 0;
    private double scale = 1.0;

    private double lastMouseX, lastMouseY;

    private final DateTimeFormatter[] PARSERS = new DateTimeFormatter[] { DateTimeFormatter.ISO_LOCAL_DATE, DateTimeFormatter.ofPattern("yyyy-MM-dd"), DateTimeFormatter.ISO_OFFSET_DATE_TIME };

    @FXML
    public void initialize() {
        // make canvas resize with scrollpane viewport
        scrollPane.viewportBoundsProperty().addListener((obs, oldB, newB) -> {
            graphCanvas.setWidth(Math.max(graphCanvas.getWidth(), newB.getWidth()));
            graphCanvas.setHeight(Math.max(graphCanvas.getHeight(), newB.getHeight()));
            draw();
        });

        // mouse drag for panning
        graphCanvas.setOnMousePressed(e -> {
            lastMouseX = e.getX(); lastMouseY = e.getY();
        });
        graphCanvas.setOnMouseDragged(e -> {
            if (e.getButton() == MouseButton.MIDDLE || e.isPrimaryButtonDown()) {
                double dx = e.getX() - lastMouseX;
                double dy = e.getY() - lastMouseY;
                offsetX += dx;
                offsetY += dy;
                lastMouseX = e.getX(); lastMouseY = e.getY();
                draw();
            }
        });

        // click to detect node
        graphCanvas.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 1) {
                double gx = (e.getX() - offsetX) / scale;
                double gy = (e.getY() - offsetY) / scale;
                NodeItem hit = findNodeAt(gx, gy);
                if (hit != null) showNodeDetails(hit);
            }
        });

        // scroll to zoom
        graphCanvas.addEventFilter(ScrollEvent.SCROLL, e -> {
            if (e.isControlDown()) {
                double oldScale = scale;
                double factor = e.getDeltaY() > 0 ? 1.1 : 0.9;
                scale = clamp(scale * factor, 0.2, 3.0);
                // keep focus under mouse
                double mx = e.getX(); double my = e.getY();
                offsetX = mx - (mx - offsetX) * (scale / oldScale);
                offsetY = my - (my - offsetY) * (scale / oldScale);
                zoomSlider.setValue(scale);
                draw();
                e.consume();
            }
        });

        zoomSlider.valueProperty().addListener((obs, o, n) -> {
            double newScale = n.doubleValue();
            // adjust offset so view is centered roughly
            double centerX = graphCanvas.getWidth() / 2;
            double centerY = graphCanvas.getHeight() / 2;
            double oldScale = scale;
            scale = newScale;
            offsetX = centerX - (centerX - offsetX) * (scale / oldScale);
            offsetY = centerY - (centerY - offsetY) * (scale / oldScale);
            draw();
        });
    }

    public void loadGraphForStudent(String studentId) {
        RequestHelper.runWithRetry(() -> client.getJsonNode("/certificates/graph/" + studentId), graph -> {
            parseAndLayout(graph);
            draw();
        }, ex -> AlertUtil.showError("Failed to load graph", ex.getMessage()), 2, 1000L);
    }

    /**
     * Accepts a graph JSON and lays out nodes in a chronological timeline left->right.
     */
    public void setGraph(JsonNode graph) {
        parseAndLayout(graph);
        draw();
    }

    private void parseAndLayout(JsonNode graph) {
        nodes.clear(); edges.clear();
        if (graph == null) return;
        List<JsonNode> nodeArray = new ArrayList<>();
        if (graph.has("nodes") && graph.get("nodes").isArray()) graph.get("nodes").forEach(nodeArray::add);
        else if (graph.isArray()) graph.forEach(nodeArray::add);
        for (JsonNode n : nodeArray) {
            String id = n.has("id") ? n.get("id").asText() : n.path("certificateId").asText();
            String title = n.path("title").asText(n.path("name").asText(""));
            String dateStr = n.path("achievementDate").asText(n.path("uploadedAt").asText(n.path("createdAt").asText("")));
            String status = n.path("approvalStatus").asText(n.path("status").asText("PENDING"));
            NodeItem ni = new NodeItem(id, title, dateStr, status);
            nodes.add(ni);
        }
        // edges
        if (graph.has("edges") && graph.get("edges").isArray()) {
            for (JsonNode e : graph.get("edges")) {
                String from = e.has("from") ? e.get("from").asText() : e.path("source").asText();
                String to = e.has("to") ? e.get("to").asText() : e.path("target").asText();
                edges.add(new Edge(from, to));
            }
        }

        // sort nodes by date and compute x positions
        nodes.sort(Comparator.comparing(NodeItem::getParsedDate, Comparator.nullsLast(Comparator.naturalOrder())));
        double x = 80;
        double xStep = 180; // horizontal spacing
        Map<String, Integer> dateRowCount = new HashMap<>();
        for (NodeItem ni : nodes) {
            // row offset to avoid overlap for same date
            String key = ni.getDate() == null ? UUID.randomUUID().toString() : ni.getDate();
            int row = dateRowCount.getOrDefault(key, 0);
            dateRowCount.put(key, row + 1);
            double yBase = graphCanvas.getHeight() / 2.0;
            double y = yBase + (row - 0.5 * (dateRowCount.get(key)-1)) * 80; // stagger vertically
            ni.x = x; ni.y = y;
            x += xStep;
        }
        // ensure canvas width fits
        graphCanvas.setWidth(Math.max(graphCanvas.getWidth(), x + 200));
    }

    private void draw() {
        GraphicsContext g = graphCanvas.getGraphicsContext2D();
        g.setTransform(1,0,0,1,0,0); // reset transform
        g.clearRect(0,0,graphCanvas.getWidth(), graphCanvas.getHeight());
        g.save();
        g.translate(offsetX, offsetY);
        g.scale(scale, scale);

        // draw edges
        g.setLineWidth(2);
        g.setStroke(Color.GRAY);
        for (Edge e : edges) {
            NodeItem a = findNodeById(e.from);
            NodeItem b = findNodeById(e.to);
            if (a != null && b != null) {
                g.strokeLine(a.x, a.y, b.x, b.y);
            }
        }

        // draw nodes
        for (NodeItem n : nodes) {
            Color fill = switch (n.status.toUpperCase()) {
                case "APPROVED", "APPROVED_BY_TEACHER" -> Color.web("#2ecc71");
                case "REJECTED" -> Color.web("#e74c3c");
                default -> Color.web("#f39c12");
            };
            double r = 24;
            g.setFill(fill);
            g.fillOval(n.x - r, n.y - r, r * 2, r * 2);
            g.setFill(Color.WHITE);
            g.fillText(shorten(n.title, 18), n.x - 30, n.y - 30);
            g.fillText(n.getDateShort(), n.x - 30, n.y + 40);
        }

        g.restore();
    }

    private String shorten(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max-1) + "…";
    }

    private NodeItem findNodeAt(double x, double y) {
        for (NodeItem n : nodes) {
            double dx = x - n.x; double dy = y - n.y;
            if (Math.hypot(dx, dy) <= 24) return n;
        }
        return null;
    }

    private NodeItem findNodeById(String id) {
        for (NodeItem n : nodes) if (Objects.equals(n.id, id)) return n; return null;
    }

    private void showNodeDetails(NodeItem n) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Certificate");
        a.setHeaderText(n.title);
        a.setContentText("Date: " + n.getDateShort() + "\nStatus: " + n.status + "\nId: " + n.id);
        a.showAndWait();
    }

    @FXML
    private void onFit() {
        // simple fit to width: scale so all nodes fit in viewport
        double contentWidth = graphCanvas.getWidth();
        double viewportWidth = scrollPane.getViewportBounds().getWidth();
        if (viewportWidth <= 0) return;
        double target = viewportWidth / contentWidth;
        scale = clamp(target, 0.2, 3.0);
        zoomSlider.setValue(scale);
        offsetX = 0; offsetY = 0;
        draw();
    }

    private static double clamp(double v, double a, double b) { return Math.max(a, Math.min(b, v)); }

    private class NodeItem {
        String id;
        String title;
        String date; // original string
        String status;
        double x, y;

        NodeItem(String id, String title, String date, String status) {
            this.id = id; this.title = title; this.date = date; this.status = status == null ? "PENDING" : status;
        }

        LocalDate getParsedDate() {
            if (date == null || date.isBlank()) return null;
            for (DateTimeFormatter f : PARSERS) {
                try { return LocalDate.parse(date.substring(0, Math.min(date.length(), 10)), f); } catch (Exception ignored) {}
            }
            return null;
        }

        String getDate() {
            return date;
        }

        String getDateShort() {
            LocalDate d = getParsedDate(); return d == null ? "" : d.toString();
        }
    }

    private static class Edge { String from, to; Edge(String f, String t){from=f;to=t;} }
}
