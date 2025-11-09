package com.example.studentclient.service;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Lightweight in-memory session holder for JavaFX client.
 * Holds the RestClient and the current user JSON.
 */
public class Session {
    private static final RestClient client = new RestClient("http://localhost:8080/api");
    private static JsonNode currentUser;

    public static RestClient getClient() {
        return client;
    }

    public static JsonNode getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(JsonNode user) {
        currentUser = user;
    }
}
