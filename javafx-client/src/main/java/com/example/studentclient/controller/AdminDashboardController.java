package com.example.studentclient.controller;

import com.example.studentclient.service.Session;
import com.example.studentclient.service.RestClient;
import com.example.studentclient.service.ApiException;
import com.example.studentclient.util.RequestHelper;
import com.example.studentclient.util.AlertUtil;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.scene.layout.HBox;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminDashboardController {

    @FXML private TableView<JsonNode> usersTable;
    @FXML private TableColumn<JsonNode, String> colUserId;
    @FXML private TableColumn<JsonNode, String> colUsername;
    @FXML private TableColumn<JsonNode, String> colEmail;
    @FXML private TableColumn<JsonNode, String> colRole;
    @FXML private TableColumn<JsonNode, String> colActive;
    @FXML private TableColumn<JsonNode, Void> colUserActions;

    @FXML private TableView<JsonNode> certsTable;
    @FXML private TableColumn<JsonNode, String> colCertId;
    @FXML private TableColumn<JsonNode, String> colCertStudent;
    @FXML private TableColumn<JsonNode, String> colCertTitle;
    @FXML private TableColumn<JsonNode, String> colCertCategory;
    @FXML private TableColumn<JsonNode, String> colCertStatus;

    @FXML private Label totalUsersLabel;
    @FXML private Label totalCertsLabel;
    @FXML private Label repApproved;
    @FXML private Label repPending;
    @FXML private Label repRejected;

    @FXML private ListView<String> categoriesList;

    // New navigation elements
    @FXML private Label welcomeLabel;
    @FXML private Label overviewApproved;
    @FXML private Label overviewPending;
    @FXML private Label repTotalUsers;
    @FXML private Label repTotalCerts;
    @FXML private Label userCountLabel;
    @FXML private Label certCountLabel;
    
    // Navigation tabs
    @FXML private Button navOverview;
    @FXML private Button navUsers;
    @FXML private Button navCertificates;
    @FXML private Button navReports;
    @FXML private Button navCategories;
    
    // Page containers
    @FXML private ScrollPane overviewPage;
    @FXML private ScrollPane usersPage;
    @FXML private ScrollPane certificatesPage;
    @FXML private ScrollPane reportsPage;
    @FXML private ScrollPane categoriesPage;

    private final RestClient client = Session.getClient();

    private final ObservableList<JsonNode> usersData = FXCollections.observableArrayList();
    private final ObservableList<JsonNode> certsData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        System.out.println("AdminDashboardController.initialize() called");
        
        try {
            // Setup user table columns using JsonNode mapping via lambda
            colUserId.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().path("id").asText("")));
            colUsername.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().path("username").asText("")));
            colEmail.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().path("email").asText("")));
            colRole.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().path("role").asText("")));
            colActive.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(String.valueOf(c.getValue().path("active").asBoolean(false))));
            usersTable.setItems(usersData);

            colCertId.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().path("id").asText("")));
            colCertStudent.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().path("studentName").asText("")));
            colCertTitle.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().path("title").asText("")));
            colCertCategory.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().path("category").asText("")));
            colCertStatus.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().path("approvalStatus").asText(c.getValue().path("status").asText(""))));
            certsTable.setItems(certsData);

            setupUserActionsColumn();
            
            System.out.println("Table setup complete, showing overview page");
            
            // Initialize navigation - show overview page by default (no async needed)
            showPage(overviewPage);
            setActiveTab(navOverview);
            
            System.out.println("Starting data load in background");
            
            // Load data in background WITHOUT modal dialogs
            loadAllInBackground();
            
        } catch (Exception e) {
            System.err.println("ERROR in AdminDashboardController.initialize(): " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadAllInBackground() {
        // Simple background load without any UI blocking
        new Thread(() -> {
            try {
                System.out.println("Background thread started for data loading");
                
                // Load users
                try {
                    JsonNode users = client.getJsonNode("/admin/users");
                    Platform.runLater(() -> {
                        usersData.clear();
                        if (users != null && users.isArray()) {
                            for (JsonNode u : users) usersData.add(u);
                        }
                        System.out.println("Users loaded: " + usersData.size());
                    });
                } catch (Exception e) {
                    System.err.println("Failed to load users: " + e.getMessage());
                }
                
                // Load certificates
                try {
                    JsonNode certs = client.getJsonNode("/admin/certificates");
                    Platform.runLater(() -> {
                        certsData.clear();
                        if (certs != null && certs.isArray()) {
                            for (JsonNode c : certs) certsData.add(c);
                        }
                        System.out.println("Certificates loaded: " + certsData.size());
                    });
                } catch (Exception e) {
                    System.err.println("Failed to load certificates: " + e.getMessage());
                }
                
                // Load categories
                try {
                    JsonNode cats = client.getJsonNode("/admin/categories");
                    Platform.runLater(() -> {
                        List<String> items = new ArrayList<>();
                        if (cats != null && cats.isArray()) {
                            for (JsonNode s : cats) items.add(s.asText());
                        }
                        if (categoriesList != null) {
                            categoriesList.getItems().setAll(items);
                        }
                        System.out.println("Categories loaded: " + items.size());
                    });
                } catch (Exception e) {
                    System.err.println("Failed to load categories: " + e.getMessage());
                }
                
                // Load report
                try {
                    JsonNode report = client.getJsonNode("/admin/reports/summary");
                    Platform.runLater(() -> {
                        if (report != null) {
                            updateReportUI(report);
                            System.out.println("Report loaded successfully");
                        }
                    });
                } catch (Exception e) {
                    System.err.println("Failed to load report: " + e.getMessage());
                }
                
                System.out.println("Background data loading completed");
                
            } catch (Exception e) {
                System.err.println("ERROR in background loading: " + e.getMessage());
                e.printStackTrace();
            }
        }, "AdminDataLoader").start();
    }

    private void setupUserActionsColumn() {
        colUserActions.setCellFactory(tc -> new TableCell<>() {
            private final Button toggleBtn = new Button();
            private final ComboBox<String> roleBox = new ComboBox<>();
            private final HBox box = new HBox(8, toggleBtn, roleBox);
                    {
                // Style the toggle button - EXACT height matching
                toggleBtn.setMinWidth(80);
                toggleBtn.setPrefWidth(80);
                toggleBtn.setMaxWidth(80);
                toggleBtn.setMinHeight(28);
                toggleBtn.setPrefHeight(28);
                toggleBtn.setMaxHeight(28);
                toggleBtn.setStyle("-fx-font-size: 10px; -fx-padding: 0;");
                
                // Setup modern ComboBox for roles - EXACT height matching and wider for full text
                roleBox.getItems().addAll("STUDENT", "TEACHER", "ADMIN");
                roleBox.setMinWidth(120);
                roleBox.setPrefWidth(120);
                roleBox.setMaxWidth(120);
                roleBox.setMinHeight(28);
                roleBox.setPrefHeight(28);
                roleBox.setMaxHeight(28);
                // Direct inline styling for visibility and height control
                roleBox.setStyle(
                    "-fx-font-size: 10px; " +
                    "-fx-background-color: white; " +
                    "-fx-border-color: #d1d5db; " +
                    "-fx-border-radius: 6; " +
                    "-fx-background-radius: 6; " +
                    "-fx-padding: 2 8; " +
                    "-fx-text-fill: #1f2937;"
                );
                roleBox.setPromptText("Role");
                
                // Align both controls vertically centered
                box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                
                // Toggle active/inactive - NO MODAL DIALOG
                toggleBtn.setOnAction(e -> {
                    JsonNode n = getTableView().getItems().get(getIndex());
                    long id = n.path("id").asLong();
                    boolean active = n.path("active").asBoolean(true);
                    
                    // Non-blocking update
                    new Thread(() -> {
                        try {
                            client.postJsonNode("/admin/users/" + id + "/active", Map.of("active", !active));
                            Platform.runLater(() -> loadUsers());
                        } catch (Exception ex) {
                            Platform.runLater(() -> AlertUtil.showError("Update failed", ex.getMessage()));
                        }
                    }, "ToggleUserActive").start();
                });

                // Change role - NO MODAL DIALOG
                roleBox.setOnAction(e -> {
                    if (e.getSource() != roleBox) return; // Prevent duplicate events
                    JsonNode n = getTableView().getItems().get(getIndex());
                    long id = n.path("id").asLong();
                    String newRole = roleBox.getValue();
                    if (newRole == null || newRole.equals(n.path("role").asText(""))) return;
                    
                    // Non-blocking update
                    new Thread(() -> {
                        try {
                            client.putJsonNode("/admin/users/" + id + "/role", Map.of("role", newRole));
                            Platform.runLater(() -> loadUsers());
                        } catch (Exception ex) {
                            Platform.runLater(() -> AlertUtil.showError("Set role failed", ex.getMessage()));
                        }
                    }, "ChangeUserRole").start();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    JsonNode n = getTableView().getItems().get(getIndex());
                    boolean active = n.path("active").asBoolean(true);
                    
                    // Set text and style based on status with EXACT height control
                    if (active) {
                        toggleBtn.setText("Deactivate");
                        // Red color for deactivate action - matching height
                        toggleBtn.setStyle("-fx-font-size: 10px; -fx-padding: 0; " +
                                         "-fx-min-height: 28px; -fx-pref-height: 28px; -fx-max-height: 28px; " +
                                         "-fx-background-color: #ef4444; " +
                                         "-fx-text-fill: white; " +
                                         "-fx-background-radius: 6; " +
                                         "-fx-cursor: hand;");
                    } else {
                        toggleBtn.setText("Activate");
                        // Green color for activate action - matching height
                        toggleBtn.setStyle("-fx-font-size: 10px; -fx-padding: 0; " +
                                         "-fx-min-height: 28px; -fx-pref-height: 28px; -fx-max-height: 28px; " +
                                         "-fx-background-color: #10b981; " +
                                         "-fx-text-fill: white; " +
                                         "-fx-background-radius: 6; " +
                                         "-fx-cursor: hand;");
                    }
                    
                    roleBox.setValue(n.path("role").asText("STUDENT"));
                    setGraphic(box);
                }
            }
        });
    }



    private void loadUsers() {
        // Non-blocking load - no modal dialog
        new Thread(() -> {
            try {
                JsonNode users = client.getJsonNode("/admin/users");
                Platform.runLater(() -> {
                    usersData.clear();
                    if (users != null && users.isArray()) {
                        for (JsonNode u : users) usersData.add(u);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertUtil.showError("Load users failed", e.getMessage()));
            }
        }, "LoadUsers").start();
    }

    private void loadCertificates() {
        // Non-blocking load - no modal dialog
        new Thread(() -> {
            try {
                JsonNode certs = client.getJsonNode("/admin/certificates");
                Platform.runLater(() -> {
                    certsData.clear();
                    if (certs != null && certs.isArray()) {
                        for (JsonNode c : certs) certsData.add(c);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertUtil.showError("Load certificates failed", e.getMessage()));
            }
        }, "LoadCerts").start();
    }

    private void loadCategories() {
        // Non-blocking load - no modal dialog
        new Thread(() -> {
            try {
                JsonNode cats = client.getJsonNode("/admin/categories");
                Platform.runLater(() -> {
                    List<String> items = new ArrayList<>();
                    if (cats != null && cats.isArray()) {
                        for (JsonNode s : cats) items.add(s.asText());
                    }
                    if (categoriesList != null) {
                        categoriesList.getItems().setAll(items);
                    }
                });
            } catch (Exception e) {
                // Silent fail for categories
                System.err.println("Failed to load categories: " + e.getMessage());
            }
        }, "LoadCategories").start();
    }
    
    private void updateReportUI(JsonNode n) {
        String users = String.valueOf(n.path("totalUsers").asLong(0));
        String certs = String.valueOf(n.path("totalCertificates").asLong(0));
        String approved = String.valueOf(n.path("approved").asLong(0));
        String pending = String.valueOf(n.path("pending").asLong(0));
        String rejected = String.valueOf(n.path("rejected").asLong(0));
        
        totalUsersLabel.setText(users);
        totalCertsLabel.setText(certs);
        repApproved.setText(approved);
        repPending.setText(pending);
        repRejected.setText(rejected);
        
        // Update report page labels
        if (repTotalUsers != null) repTotalUsers.setText(users);
        if (repTotalCerts != null) repTotalCerts.setText(certs);
        
        // Update overview stats
        if (overviewApproved != null) overviewApproved.setText(approved);
        if (overviewPending != null) overviewPending.setText(pending);
    }

    @FXML
    private void deleteCategory() {
        String sel = categoriesList.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        
        // Non-blocking delete - no modal dialog
        new Thread(() -> {
            try {
                client.deleteJsonNode("/admin/categories/" + java.net.URLEncoder.encode(sel, java.nio.charset.StandardCharsets.UTF_8));
                Platform.runLater(() -> {
                    loadCategories();
                    loadCertificates();
                });
            } catch (Exception e) {
                Platform.runLater(() -> AlertUtil.showError("Delete failed", e.getMessage()));
            }
        }, "DeleteCategory").start();
    }

    @FXML
    private void loadReport() {
        // Non-blocking load - no modal dialog
        new Thread(() -> {
            try {
                // Try multiple endpoints to get report data
                JsonNode report = null;
                
                try {
                    report = client.getJsonNode("/admin/reports/summary");
                } catch (Exception e) {
                    System.out.println("Primary report endpoint failed, trying alternative...");
                    // If the summary endpoint doesn't exist, build report from available data
                    try {
                        // Get data from existing endpoints
                        JsonNode users = client.getJsonNode("/admin/users");
                        JsonNode certs = client.getJsonNode("/admin/certificates");
                        
                        // Build a simple report from available data
                        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        com.fasterxml.jackson.databind.node.ObjectNode reportNode = mapper.createObjectNode();
                        
                        if (users != null && users.isArray()) {
                            int totalUsers = users.size();
                            int students = 0, teachers = 0, admins = 0;
                            for (JsonNode u : users) {
                                String role = u.path("role").asText("");
                                if (role.equals("STUDENT")) students++;
                                else if (role.equals("TEACHER")) teachers++;
                                else if (role.equals("ADMIN")) admins++;
                            }
                            reportNode.put("totalUsers", totalUsers);
                            reportNode.put("students", students);
                            reportNode.put("teachers", teachers);
                            reportNode.put("admins", admins);
                        }
                        
                        if (certs != null && certs.isArray()) {
                            int totalCerts = certs.size();
                            int approved = 0, pending = 0, rejected = 0;
                            for (JsonNode c : certs) {
                                String status = c.path("approvalStatus").asText(c.path("status").asText(""));
                                if (status.equals("APPROVED")) approved++;
                                else if (status.equals("PENDING")) pending++;
                                else if (status.equals("REJECTED")) rejected++;
                            }
                            reportNode.put("totalCertificates", totalCerts);
                            reportNode.put("approved", approved);
                            reportNode.put("pending", pending);
                            reportNode.put("rejected", rejected);
                        }
                        
                        report = reportNode;
                    } catch (Exception ex2) {
                        System.err.println("Failed to build report from alternative data: " + ex2.getMessage());
                    }
                }
                
                JsonNode finalReport = report;
                Platform.runLater(() -> {
                    if (finalReport != null) {
                        updateReportUI(finalReport);
                    } else {
                        // Show message that reports are being calculated from current data
                        if (repTotalUsers != null) repTotalUsers.setText(String.valueOf(usersData.size()));
                        if (repTotalCerts != null) repTotalCerts.setText(String.valueOf(certsData.size()));
                        
                        // Calculate from loaded data
                        int approved = 0, pending = 0, rejected = 0;
                        for (JsonNode c : certsData) {
                            String status = c.path("approvalStatus").asText(c.path("status").asText(""));
                            if (status.equals("APPROVED")) approved++;
                            else if (status.equals("PENDING")) pending++;
                            else if (status.equals("REJECTED")) rejected++;
                        }
                        if (repApproved != null) repApproved.setText(String.valueOf(approved));
                        if (repPending != null) repPending.setText(String.valueOf(pending));
                        if (repRejected != null) repRejected.setText(String.valueOf(rejected));
                    }
                });
            } catch (Exception e) {
                System.err.println("Error loading report: " + e.getMessage());
                // Don't show error popup - just use current data
                Platform.runLater(() -> {
                    if (repTotalUsers != null) repTotalUsers.setText(String.valueOf(usersData.size()));
                    if (repTotalCerts != null) repTotalCerts.setText(String.valueOf(certsData.size()));
                });
            }
        }, "LoadReport").start();
    }

    @FXML
    private void onBackClicked() {
        try { com.example.studentclient.ui.SceneManager.getInstance().goBack(); } catch (IOException e) { new Alert(Alert.AlertType.WARNING, "Cannot go back: " + e.getMessage()).show(); }
    }

    @FXML
    private void onLogoutClicked() { com.example.studentclient.service.UserSession.logout(); }

    // Navigation methods for modern dashboard
    @FXML
    private void onNavOverviewClicked() {
        showPage(overviewPage);
        setActiveTab(navOverview);
        updateOverviewStats();
    }

    @FXML
    private void onNavUsersClicked() {
        showPage(usersPage);
        setActiveTab(navUsers);
        updateUserCount();
    }

    @FXML
    private void onNavCertificatesClicked() {
        showPage(certificatesPage);
        setActiveTab(navCertificates);
        updateCertCount();
    }

    @FXML
    private void onNavReportsClicked() {
        showPage(reportsPage);
        setActiveTab(navReports);
        loadReport();
    }

    @FXML
    private void onNavCategoriesClicked() {
        showPage(categoriesPage);
        setActiveTab(navCategories);
    }

    private void showPage(javafx.scene.Node page) {
        if (overviewPage != null) { overviewPage.setVisible(false); overviewPage.setManaged(false); }
        if (usersPage != null) { usersPage.setVisible(false); usersPage.setManaged(false); }
        if (certificatesPage != null) { certificatesPage.setVisible(false); certificatesPage.setManaged(false); }
        if (reportsPage != null) { reportsPage.setVisible(false); reportsPage.setManaged(false); }
        if (categoriesPage != null) { categoriesPage.setVisible(false); categoriesPage.setManaged(false); }
        
        if (page != null) {
            page.setVisible(true);
            page.setManaged(true);
        }
    }

    private void setActiveTab(Button activeTab) {
        if (navOverview != null) navOverview.getStyleClass().remove("nav-tab-active");
        if (navUsers != null) navUsers.getStyleClass().remove("nav-tab-active");
        if (navCertificates != null) navCertificates.getStyleClass().remove("nav-tab-active");
        if (navReports != null) navReports.getStyleClass().remove("nav-tab-active");
        if (navCategories != null) navCategories.getStyleClass().remove("nav-tab-active");
        
        if (activeTab != null && !activeTab.getStyleClass().contains("nav-tab-active")) {
            activeTab.getStyleClass().add("nav-tab-active");
        }
    }

    private void updateOverviewStats() {
        if (overviewApproved != null) overviewApproved.setText(repApproved.getText());
        if (overviewPending != null) overviewPending.setText(repPending.getText());
    }

    private void updateUserCount() {
        if (userCountLabel != null) {
            userCountLabel.setText("Total: " + usersData.size());
        }
    }

    private void updateCertCount() {
        if (certCountLabel != null) {
            certCountLabel.setText("Total: " + certsData.size());
        }
    }
    
    @FXML
    private void onAddUser() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/fxml/add_user_dialog.fxml")
            );
            javafx.scene.Parent root = loader.load();
            
            // Get controller and set callback
            AddUserDialogController controller = loader.getController();
            controller.setOnSuccessCallback(() -> {
                // Reload users list after successful addition
                loadUsers();
            });
            
            // Create and show dialog
            javafx.stage.Stage dialogStage = new javafx.stage.Stage();
            dialogStage.setTitle("Add New User");
            dialogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            dialogStage.setScene(new javafx.scene.Scene(root, 500, 650));
            dialogStage.setResizable(false);
            dialogStage.showAndWait();
            
        } catch (Exception e) {
            System.err.println("Error opening Add User dialog: " + e.getMessage());
            e.printStackTrace();
            AlertUtil.showError("Error", "Failed to open Add User dialog: " + e.getMessage());
        }
    }
}
