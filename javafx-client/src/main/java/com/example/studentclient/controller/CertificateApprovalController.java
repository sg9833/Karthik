package com.example.studentclient.controller;

import com.example.studentclient.service.Session;
import com.example.studentclient.service.RestClient;
import com.example.studentclient.service.ApiException;
import com.example.studentclient.util.AlertUtil;
import com.example.studentclient.util.RequestHelper;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;

/**
 * Controller for certificate approval dialog. The dialog performs the API call itself and exposes isSubmitted().
 */
public class CertificateApprovalController {

    @FXML private Label studentLabel;
    @FXML private Label titleLabel;
    @FXML private Label categoryLabel;
    @FXML private Label dateLabel;
    @FXML private ImageView previewImage;
    @FXML private Label fileLabel;
    @FXML private RadioButton approveRadio;
    @FXML private RadioButton rejectRadio;
    @FXML private TextArea commentsArea;
    @FXML private Button submitButton;
    @FXML private Label errorLabel;

    private final RestClient client = Session.getClient();
    private String certificateId;
    private String fileUrl; // Store the file URL for downloads
    private boolean submitted = false;

    private final ToggleGroup toggle = new ToggleGroup();

    @FXML
    public void initialize() {
        approveRadio.setToggleGroup(toggle);
        rejectRadio.setToggleGroup(toggle);
        approveRadio.setSelected(true);
        errorLabel.setText("");
    }

    /**
     * Initialize dialog fields with improved image loading.
     */
    public void setData(String certificateId, String studentName, String title, String category, String date, String fileUrlOrName) {
        this.certificateId = certificateId;
        this.fileUrl = fileUrlOrName; // Store the file URL
        studentLabel.setText(studentName == null || studentName.isEmpty() ? "Unknown Student" : studentName);
        titleLabel.setText(title == null || title.isEmpty() ? "Untitled Certificate" : title);
        categoryLabel.setText(category == null || category.isEmpty() ? "Uncategorized" : category);
        dateLabel.setText(date == null || date.isEmpty() ? "Unknown Date" : formatDate(date));
        
        // Set file label
        if (fileUrlOrName == null || fileUrlOrName.isEmpty()) {
            fileLabel.setText("No file attached");
        } else {
            // Extract just the filename if it's a path or URL
            String fileName = fileUrlOrName;
            if (fileUrlOrName.contains("/")) {
                fileName = fileUrlOrName.substring(fileUrlOrName.lastIndexOf('/') + 1);
            }
            fileLabel.setText(fileName);
        }
        
        // Load certificate image preview with better error handling
        loadCertificatePreview(fileUrlOrName);
    }
    
    /**
     * Load certificate preview image with authentication support
     */
    private void loadCertificatePreview(String fileUrlOrName) {
        if (fileUrlOrName == null || fileUrlOrName.isEmpty()) {
            setPlaceholderImage("No certificate file available");
            return;
        }
        
        System.out.println("DEBUG: Attempting to load certificate preview from: " + fileUrlOrName);
        
        // If it's an HTTP URL, load with authentication in background thread
        if (fileUrlOrName.startsWith("http://") || fileUrlOrName.startsWith("https://")) {
            loadImageFromAuthenticatedUrl(fileUrlOrName);
        } 
        // Otherwise try local file system
        else {
            loadImageFromLocalFile(fileUrlOrName);
        }
    }
    
    /**
     * Load image from authenticated API endpoint using RestClient's token
     */
    private void loadImageFromAuthenticatedUrl(String url) {
        System.out.println("DEBUG: Loading image from authenticated URL: " + url);
        
        // Load in background thread to avoid blocking UI
        new Thread(() -> {
            try {
                RestClient client = Session.getClient();
                String token = client.getToken();
                
                if (token == null || token.isEmpty()) {
                    Platform.runLater(() -> setPlaceholderImage("Authentication required - please login again"));
                    return;
                }
                
                System.out.println("DEBUG: Making authenticated request with token");
                
                // Use OkHttp to download file with Bearer token
                okhttp3.OkHttpClient httpClient = new okhttp3.OkHttpClient();
                okhttp3.Request request = new okhttp3.Request.Builder()
                        .url(url)
                        .addHeader("Authorization", "Bearer " + token)
                        .build();
                
                try (okhttp3.Response response = httpClient.newCall(request).execute()) {
                    System.out.println("DEBUG: Response code: " + response.code());
                    
                    if (!response.isSuccessful()) {
                        Platform.runLater(() -> setPlaceholderImage("Failed to load file - HTTP " + response.code()));
                        return;
                    }
                    
                    // Check content type
                    String contentType = response.header("Content-Type", "");
                    System.out.println("DEBUG: Content-Type: " + contentType);
                    
                    // Read file bytes
                    byte[] fileBytes = response.body().bytes();
                    System.out.println("DEBUG: Downloaded " + fileBytes.length + " bytes");
                    
                    // Check if it's a PDF
                    if (contentType.toLowerCase().contains("pdf")) {
                        System.out.println("DEBUG: File is a PDF - cannot preview directly");
                        Platform.runLater(() -> {
                            setPlaceholderImage("📄 PDF Document\n\n" +
                                    "Size: " + formatFileSize(fileBytes.length) + "\n\n" +
                                    "PDF files cannot be previewed inline.\n" +
                                    "Click 'View Full Size' to open in system viewer.");
                        });
                        return;
                    }
                    
                    // Try to create Image from bytes (for PNG, JPG, etc.)
                    java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(fileBytes);
                    Image img = new Image(bis);
                    
                    Platform.runLater(() -> {
                        if (img.isError()) {
                            System.out.println("DEBUG: Image creation error - file might not be a valid image format");
                            setPlaceholderImage("❌ Unable to display file\n\n" +
                                    "The file format is not supported for preview.\n" +
                                    "Click 'View Full Size' to open externally.");
                        } else {
                            previewImage.setImage(img);
                            System.out.println("DEBUG: Image loaded successfully! Width: " + img.getWidth() + ", Height: " + img.getHeight());
                        }
                    });
                }
            } catch (Exception e) {
                System.out.println("DEBUG: Exception while loading authenticated file: " + e.getMessage());
                e.printStackTrace();
                Platform.runLater(() -> setPlaceholderImage("Error loading file: " + e.getMessage()));
            }
        }).start();
    }
    
    /**
     * Format file size in human-readable format
     */
    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char pre = "KMGTPE".charAt(exp - 1);
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }
    
    /**
     * Load image from local file system
     */
    private void loadImageFromLocalFile(String fileUrlOrName) {
        System.out.println("DEBUG: Trying to load from local file system");
        
        try {
            // Try multiple possible paths
            String[] possiblePaths = {
                fileUrlOrName,
                "uploads/certificates/" + fileUrlOrName,
                "uploads/" + fileUrlOrName,
                System.getProperty("user.dir") + "/uploads/certificates/" + fileUrlOrName,
                System.getProperty("user.dir") + "/" + fileUrlOrName
            };
            
            for (String path : possiblePaths) {
                File f = new File(path);
                System.out.println("DEBUG: Checking path: " + f.getAbsolutePath() + " - exists: " + f.exists());
                if (f.exists()) {
                    Image img = new Image(f.toURI().toString());
                    if (!img.isError()) {
                        previewImage.setImage(img);
                        System.out.println("DEBUG: Successfully loaded file from: " + f.getAbsolutePath());
                        return;
                    }
                }
            }
            
            System.out.println("DEBUG: Could not find image file in any location");
            setPlaceholderImage("Certificate file not found - please ensure it was uploaded correctly");
        } catch (Exception e) {
            System.out.println("DEBUG: Exception while loading local image: " + e.getMessage());
            e.printStackTrace();
            setPlaceholderImage("Error loading image: " + e.getMessage());
        }
    }
    
    /**
     * Set a placeholder when image cannot be loaded
     */
    private void setPlaceholderImage(String message) {
        // Create a simple placeholder (you could enhance this with a generated image)
        previewImage.setImage(null);
        // The message will be shown in the UI
        Platform.runLater(() -> {
            if (previewImage.getImage() == null) {
                fileLabel.setText(fileLabel.getText() + "\n" + message);
            }
        });
    }
    
    /**
     * Format date string to be more readable
     */
    private String formatDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return "Unknown Date";
        
        try {
            // Try parsing ISO datetime format
            java.time.LocalDateTime dateTime = java.time.LocalDateTime.parse(dateStr, 
                java.time.format.DateTimeFormatter.ISO_DATE_TIME);
            return dateTime.format(java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a"));
        } catch (Exception e) {
            try {
                // Try parsing just date
                java.time.LocalDate date = java.time.LocalDate.parse(dateStr, 
                    java.time.format.DateTimeFormatter.ISO_DATE);
                return date.format(java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy"));
            } catch (Exception e2) {
                // Return as-is if parsing fails
                return dateStr;
            }
        }
    }

    @FXML
    private void onViewFile() {
        if (certificateId == null || certificateId.isEmpty()) {
            AlertUtil.showWarning("No File", "No certificate ID available");
            return;
        }
        
        if (fileUrl == null || fileUrl.isEmpty()) {
            AlertUtil.showWarning("No File", "No file URL available for this certificate");
            return;
        }
        
        // Download and open file in background thread
        new Thread(() -> {
            try {
                System.out.println("DEBUG: Opening file from URL: " + fileUrl);
                
                RestClient client = Session.getClient();
                String token = client.getToken();
                
                if (token == null || token.isEmpty()) {
                    Platform.runLater(() -> {
                        AlertUtil.showError("Authentication Error", "Please login again");
                    });
                    return;
                }
                
                // Use the stored file URL (already has full API path)
                String apiUrl = fileUrl;
                System.out.println("DEBUG: Downloading file from: " + apiUrl);
                
                // Download file with authentication
                okhttp3.OkHttpClient httpClient = new okhttp3.OkHttpClient();
                okhttp3.Request request = new okhttp3.Request.Builder()
                        .url(apiUrl)
                        .addHeader("Authorization", "Bearer " + token)
                        .build();
                
                try (okhttp3.Response response = httpClient.newCall(request).execute()) {
                    System.out.println("DEBUG: Download response code: " + response.code());
                    
                    if (!response.isSuccessful()) {
                        Platform.runLater(() -> {
                            AlertUtil.showError("Download Failed", "HTTP " + response.code());
                            fileLabel.setText("Download failed: HTTP " + response.code());
                        });
                        return;
                    }
                    
                    // Get content type and filename
                    String contentType = response.header("Content-Type", "application/octet-stream");
                    String extension = contentType.contains("pdf") ? ".pdf" : 
                                     contentType.contains("png") ? ".png" : 
                                     contentType.contains("jpeg") || contentType.contains("jpg") ? ".jpg" : "";
                    
                    // Save to temp file
                    File tempFile = File.createTempFile("certificate_" + certificateId, extension);
                    tempFile.deleteOnExit();
                    
                    byte[] fileBytes = response.body().bytes();
                    java.nio.file.Files.write(tempFile.toPath(), fileBytes);
                    
                    System.out.println("DEBUG: File saved to: " + tempFile.getAbsolutePath());
                    System.out.println("DEBUG: File size: " + fileBytes.length + " bytes");
                    
                    // Open file with system default application
                    Platform.runLater(() -> {
                        try {
                            java.awt.Desktop.getDesktop().open(tempFile);
                            fileLabel.setText("File opened successfully");
                        } catch (Exception e) {
                            System.out.println("DEBUG: Failed to open file: " + e.getMessage());
                            AlertUtil.showError("Open Failed", "Could not open file: " + e.getMessage());
                        }
                    });
                }
            } catch (Exception e) {
                System.out.println("DEBUG: Exception during file download: " + e.getMessage());
                e.printStackTrace();
                Platform.runLater(() -> {
                    AlertUtil.showError("Error", "Failed to download/open file: " + e.getMessage());
                    fileLabel.setText("Error: " + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void onCancel() {
        Stage s = (Stage) submitButton.getScene().getWindow();
        s.close();
    }

    @FXML
    private void onSubmit() {
        if (certificateId == null) { errorLabel.setText("Internal error: certificate id missing"); return; }
        boolean approve = approveRadio.isSelected();
        String comments = commentsArea.getText();
        submitButton.setDisable(true);
        errorLabel.setText("Submitting...");

        RequestHelper.runWithRetry(() -> {
            if (approve) {
                return client.postJsonNode("/certificates/" + certificateId + "/approve", java.util.Map.of("comments", comments == null ? "" : comments));
            } else {
                return client.postJsonNode("/certificates/" + certificateId + "/reject", java.util.Map.of("comments", comments == null ? "" : comments));
            }
        }, resp -> {
            submitted = true;
            AlertUtil.showInfo("Success", (approve ? "Approved" : "Rejected") + " successfully");
            Stage s = (Stage) submitButton.getScene().getWindow();
            s.close();
            submitButton.setDisable(false);
        }, ex -> {
            String msg = ex.getMessage();
            errorLabel.setText("Submission failed: " + (msg == null ? "Unknown" : msg));
            AlertUtil.showError("Submission failed", msg == null ? "Unknown error" : msg);
            submitButton.setDisable(false);
        }, 2, 1000L);
    }

    public boolean isSubmitted() { return submitted; }
}
