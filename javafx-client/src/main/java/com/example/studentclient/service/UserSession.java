package com.example.studentclient.service;

import com.example.studentclient.ui.SceneManager;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Platform;

import java.io.IOException;

/**
 * Helper for checking current user's role and performing logout.
 */
public class UserSession {

    public static JsonNode getCurrentUser() {
        return Session.getCurrentUser();
    }

    public static boolean isAdmin() {
        JsonNode me = getCurrentUser();
        if (me == null) return false;
        // Check for ADMIN role
        if (me.has("role")) {
            String r = me.get("role").asText("").toUpperCase();
            if (r.contains("ADMIN")) return true;
        }
        if (me.has("roles")) {
            for (JsonNode n : me.get("roles")) {
                if (n.isTextual()) {
                    if (n.asText("").toUpperCase().contains("ADMIN")) return true;
                } else if (n.has("name")) {
                    if (n.get("name").asText("").toUpperCase().contains("ADMIN")) return true;
                }
            }
        }
        return false;
    }

    public static boolean isTeacher() {
        JsonNode me = getCurrentUser();
        if (me == null) return false;
        // common shapes: role: "TEACHER" | roles: ["TEACHER"] | roles: [{"name":"ROLE_TEACHER"}]
        if (me.has("role")) {
            String r = me.get("role").asText("").toUpperCase();
            if (r.contains("TEACHER")) return true;
        }
        if (me.has("roles")) {
            for (JsonNode n : me.get("roles")) {
                if (n.isTextual()) {
                    if (n.asText("").toUpperCase().contains("TEACHER")) return true;
                } else if (n.has("name")) {
                    if (n.get("name").asText("").toUpperCase().contains("TEACHER")) return true;
                }
            }
        }
        return false;
    }

    public static boolean isStudent() {
        JsonNode me = getCurrentUser();
        if (me == null) return false;
        if (me.has("role")) {
            String r = me.get("role").asText("").toUpperCase();
            if (r.contains("STUDENT")) return true;
        }
        if (me.has("roles")) {
            for (JsonNode n : me.get("roles")) {
                if (n.isTextual()) {
                    if (n.asText("").toUpperCase().contains("STUDENT")) return true;
                } else if (n.has("name")) {
                    if (n.get("name").asText("").toUpperCase().contains("STUDENT")) return true;
                }
            }
        }
        // fallback: if not a teacher, treat as student
        return !isTeacher();
    }

    public static void logout() {
        // clear token and user
        Session.getClient().clearToken();
        Session.setCurrentUser(null);
        // navigate back to login on JavaFX thread
        Platform.runLater(() -> {
            try {
                SceneManager.getInstance().logout();
            } catch (IOException e) {
                // best effort: print stacktrace
                e.printStackTrace();
            }
        });
    }
}
