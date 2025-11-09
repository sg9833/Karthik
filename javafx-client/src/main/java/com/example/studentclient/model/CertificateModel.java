package com.example.studentclient.model;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * JavaFX-friendly Certificate model for TableView / binding.
 */
public class CertificateModel {
    private final StringProperty id = new SimpleStringProperty(this, "id", "");
    private final StringProperty title = new SimpleStringProperty(this, "title", "");
    private final StringProperty category = new SimpleStringProperty(this, "category", "");
    private final StringProperty uploadedAt = new SimpleStringProperty(this, "uploadedAt", "");
    private final StringProperty status = new SimpleStringProperty(this, "status", "");
    private final StringProperty fileName = new SimpleStringProperty(this, "fileName", "");
    private final StringProperty studentId = new SimpleStringProperty(this, "studentId", "");

    public CertificateModel() {}

    public CertificateModel(String id, String title, String category, String uploadedAt, String status, String fileName, String studentId) {
        this.id.set(id);
        this.title.set(title);
        this.category.set(category);
        this.uploadedAt.set(uploadedAt);
        this.status.set(status);
        this.fileName.set(fileName);
        this.studentId.set(studentId);
    }

    public static CertificateModel fromJson(JsonNode n) {
        if (n == null || n.isNull()) return null;
        String id = n.has("id") ? n.get("id").asText("") : n.path("certificateId").asText("");
        String title = n.path("title").asText("");
        String category = n.path("category").asText("");
        String uploadedAt = n.has("uploadedAt") ? n.get("uploadedAt").asText("") : n.path("createdAt").asText("");
        String status = n.has("approvalStatus") ? n.get("approvalStatus").asText("") : n.path("status").asText("");
        String fileName = n.has("fileName") ? n.get("fileName").asText("") : n.path("fileDownloadUrl").asText("");
        String studentId = n.path("student").path("id").asText(n.path("studentId").asText(""));
        return new CertificateModel(id, title, category, uploadedAt, status, fileName, studentId);
    }

    // property getters
    public StringProperty idProperty() { return id; }
    public StringProperty titleProperty() { return title; }
    public StringProperty categoryProperty() { return category; }
    public StringProperty uploadedAtProperty() { return uploadedAt; }
    public StringProperty statusProperty() { return status; }
    public StringProperty fileNameProperty() { return fileName; }
    public StringProperty studentIdProperty() { return studentId; }

    // value getters/setters
    public String getId() { return id.get(); }
    public void setId(String v) { id.set(v); }

    public String getTitle() { return title.get(); }
    public void setTitle(String v) { title.set(v); }

    public String getCategory() { return category.get(); }
    public void setCategory(String v) { category.set(v); }

    public String getUploadedAt() { return uploadedAt.get(); }
    public void setUploadedAt(String v) { uploadedAt.set(v); }

    public String getStatus() { return status.get(); }
    public void setStatus(String v) { status.set(v); }

    public String getFileName() { return fileName.get(); }
    public void setFileName(String v) { fileName.set(v); }

    public String getStudentId() { return studentId.get(); }
    public void setStudentId(String v) { studentId.set(v); }
}
