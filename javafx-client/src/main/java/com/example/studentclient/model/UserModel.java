package com.example.studentclient.model;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * JavaFX-friendly User model for TableView / binding.
 */
public class UserModel {
    private final StringProperty id = new SimpleStringProperty(this, "id", "");
    private final StringProperty username = new SimpleStringProperty(this, "username", "");
    private final StringProperty name = new SimpleStringProperty(this, "name", "");
    private final StringProperty email = new SimpleStringProperty(this, "email", "");
    private final StringProperty role = new SimpleStringProperty(this, "role", "");

    public UserModel() {}

    public UserModel(String id, String username, String name, String email, String role) {
        this.id.set(id);
        this.username.set(username);
        this.name.set(name);
        this.email.set(email);
        this.role.set(role);
    }

    public static UserModel fromJson(JsonNode n) {
        if (n == null || n.isNull()) return null;
        String id = n.has("id") ? n.get("id").asText("") : n.path("userId").asText("");
        String username = n.has("username") ? n.get("username").asText("") : n.path("email").asText("");
        String name = n.has("name") ? n.get("name").asText("") : n.path("fullName").asText("");
        String email = n.has("email") ? n.get("email").asText("") : "";
        String role = "";
        if (n.has("role")) role = n.get("role").asText("");
        else if (n.has("roles") && n.get("roles").isArray() && n.get("roles").size() > 0) {
            JsonNode r = n.get("roles").get(0);
            role = r.isTextual() ? r.asText("") : r.path("name").asText("");
        }
        return new UserModel(id, username, name, email, role);
    }

    // property getters
    public StringProperty idProperty() { return id; }
    public StringProperty usernameProperty() { return username; }
    public StringProperty nameProperty() { return name; }
    public StringProperty emailProperty() { return email; }
    public StringProperty roleProperty() { return role; }

    // value getters/setters
    public String getId() { return id.get(); }
    public void setId(String v) { id.set(v); }

    public String getUsername() { return username.get(); }
    public void setUsername(String v) { username.set(v); }

    public String getName() { return name.get(); }
    public void setName(String v) { name.set(v); }

    public String getEmail() { return email.get(); }
    public void setEmail(String v) { email.set(v); }

    public String getRole() { return role.get(); }
    public void setRole(String v) { role.set(v); }
}
