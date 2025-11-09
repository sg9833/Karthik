package com.example.studentclient.model;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Represents a connection/edge between two certificates in the achievement graph.
 */
public class AchievementConnectionModel {
    private final StringProperty id = new SimpleStringProperty(this, "id", "");
    private final StringProperty fromId = new SimpleStringProperty(this, "fromId", "");
    private final StringProperty toId = new SimpleStringProperty(this, "toId", "");
    private final StringProperty type = new SimpleStringProperty(this, "type", "");

    public AchievementConnectionModel() {}

    public AchievementConnectionModel(String id, String fromId, String toId, String type) {
        this.id.set(id);
        this.fromId.set(fromId);
        this.toId.set(toId);
        this.type.set(type);
    }

    public static AchievementConnectionModel fromJson(JsonNode n) {
        if (n == null || n.isNull()) return null;
        String id = n.has("id") ? n.get("id").asText("") : "";
        String from = n.has("from") ? n.get("from").asText("") : n.path("source").asText("");
        String to = n.has("to") ? n.get("to").asText("") : n.path("target").asText("");
        String type = n.has("type") ? n.get("type").asText("") : n.path("label").asText("");
        return new AchievementConnectionModel(id, from, to, type);
    }

    public StringProperty idProperty() { return id; }
    public StringProperty fromIdProperty() { return fromId; }
    public StringProperty toIdProperty() { return toId; }
    public StringProperty typeProperty() { return type; }

    public String getId() { return id.get(); }
    public void setId(String v) { id.set(v); }

    public String getFromId() { return fromId.get(); }
    public void setFromId(String v) { fromId.set(v); }

    public String getToId() { return toId.get(); }
    public void setToId(String v) { toId.set(v); }

    public String getType() { return type.get(); }
    public void setType(String v) { type.set(v); }
}
