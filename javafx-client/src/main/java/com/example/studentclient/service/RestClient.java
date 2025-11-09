package com.example.studentclient.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/**
 * Lightweight REST client using OkHttp + Jackson.
 *
 * - Supports GET/POST/PUT/DELETE
 * - Automatically attaches Bearer token when available
 * - Allows per-request Basic auth when needed
 * - login/register/getCurrentUser convenience methods
 */
public class RestClient {
    private final OkHttpClient client;
    private final ObjectMapper mapper;
    private final String baseUrl; // e.g. http://localhost:8080/api

    // Stored in memory after successful login
    private volatile String bearerToken;

    public RestClient(String baseUrl) {
        this(baseUrl, new OkHttpClient());
    }

    public RestClient(String baseUrl, OkHttpClient client) {
        this.baseUrl = baseUrl != null ? baseUrl.replaceAll("/+$", "") : "";
        this.client = client;
        this.mapper = new ObjectMapper();
    }

    public void setBearerToken(String token) {
        this.bearerToken = token;
    }

    public void clearToken() {
        this.bearerToken = null;
    }

    public String getToken() {
        return bearerToken;
    }

    // ---------------------- convenience API ----------------------
    public JsonNode login(String username, String password) throws ApiException {
        try {
            Map<String, String> payload = Map.of("username", username, "password", password);
            JsonNode resp = postJsonNode("/auth/login", payload);
            System.out.println("DEBUG: Login response: " + resp);
            // try common token fields
            if (resp != null) {
                // Check nested auth.token structure first (our API format)
                if (resp.has("auth") && resp.get("auth").has("token")) {
                    String token = resp.get("auth").get("token").asText();
                    System.out.println("DEBUG: Token found in auth.token: " + token.substring(0, Math.min(30, token.length())) + "...");
                    setBearerToken(token);
                }
                // Fallback to flat structure
                else if (resp.has("token")) {
                    String token = resp.get("token").asText();
                    System.out.println("DEBUG: Token found in token: " + token.substring(0, Math.min(30, token.length())) + "...");
                    setBearerToken(token);
                }
                else if (resp.has("accessToken")) {
                    String token = resp.get("accessToken").asText();
                    System.out.println("DEBUG: Token found in accessToken: " + token.substring(0, Math.min(30, token.length())) + "...");
                    setBearerToken(token);
                }
                else if (resp.has("jwt")) {
                    String token = resp.get("jwt").asText();
                    System.out.println("DEBUG: Token found in jwt: " + token.substring(0, Math.min(30, token.length())) + "...");
                    setBearerToken(token);
                }
                else {
                    System.err.println("ERROR: No token field found in login response!");
                }
            }
            System.out.println("DEBUG: Current bearer token after login: " + (bearerToken != null ? bearerToken.substring(0, Math.min(30, bearerToken.length())) + "..." : "NULL"));
            return resp;
        } catch (IOException e) {
            throw new ApiException(-1, "Network error during login: " + e.getMessage(), null);
        }
    }

    public JsonNode register(Object registerDto) throws ApiException {
        try {
            return postJsonNode("/auth/register", registerDto);
        } catch (IOException e) {
            throw new ApiException(-1, "Network error during register: " + e.getMessage(), null);
        }
    }

    public JsonNode getCurrentUser() throws ApiException {
        try {
            return getJsonNode("/auth/me");
        } catch (IOException e) {
            throw new ApiException(-1, "Network error during getCurrentUser: " + e.getMessage(), null);
        }
    }

    // Notifications
    public JsonNode getUnreadNotifications() throws ApiException {
        try {
            return getJsonNode("/notifications/unread");
        } catch (IOException e) {
            throw new ApiException(-1, "Network error fetching notifications: " + e.getMessage(), null);
        }
    }

    public JsonNode getAllNotifications() throws ApiException {
        try {
            return getJsonNode("/notifications");
        } catch (IOException e) {
            throw new ApiException(-1, "Network error fetching notifications: " + e.getMessage(), null);
        }
    }

    public void markNotificationRead(Long id) throws ApiException {
        try {
            postJsonNode("/notifications/" + id + "/read", java.util.Map.of());
        } catch (IOException e) {
            throw new ApiException(-1, "Network error marking notification read: " + e.getMessage(), null);
        }
    }

    // ---------------------- generic helpers ----------------------
    public JsonNode getJsonNode(String path) throws IOException, ApiException {
        Request request = buildRequest("GET", path, null, null, null);
        return executeJsonNode(request);
    }

    public JsonNode postJsonNode(String path, Object body) throws IOException, ApiException {
        RequestBody rb = RequestBody.create(mapper.writeValueAsBytes(body), MediaType.get("application/json; charset=utf-8"));
        Request request = buildRequest("POST", path, rb, null, null);
        return executeJsonNode(request);
    }

    public JsonNode putJsonNode(String path, Object body) throws IOException, ApiException {
        RequestBody rb = RequestBody.create(mapper.writeValueAsBytes(body), MediaType.get("application/json; charset=utf-8"));
        Request request = buildRequest("PUT", path, rb, null, null);
        return executeJsonNode(request);
    }

    public JsonNode deleteJsonNode(String path) throws IOException, ApiException {
        Request request = buildRequest("DELETE", path, null, null, null);
        return executeJsonNode(request);
    }

    /**
     * Upload a multipart/form-data request (useful for file uploads with metadata).
     * fields -> simple string form fields
     * file -> the file to send
     * fileFieldName -> the form field name for the file (e.g. "file")
     */
    public JsonNode postMultipart(String path, java.util.Map<String, String> fields, File file, String fileFieldName) throws IOException, ApiException {
        MultipartBody.Builder mb = new MultipartBody.Builder().setType(MultipartBody.FORM);
        if (fields != null) {
            fields.forEach(mb::addFormDataPart);
        }
        if (file != null && file.exists()) {
            String mime = guessMimeType(file.getName());
            RequestBody fileBody = RequestBody.create(file, MediaType.parse(mime));
            mb.addFormDataPart(fileFieldName == null ? "file" : fileFieldName, file.getName(), fileBody);
        }

        RequestBody requestBody = mb.build();
        Request.Builder rb = new Request.Builder().url(normalizePath(path)).post(requestBody);
        // attach Authorization if present
        if (bearerToken != null) rb.header("Authorization", "Bearer " + bearerToken);
        rb.header("Accept", "application/json");
        Request request = rb.build();
        return executeJsonNode(request);
    }

    /**
     * Convenience: upload certificate metadata and file to the server. Adjust endpoint path if needed.
     */
    public JsonNode uploadCertificate(java.util.Map<String, String> metadata, File file) throws IOException, ApiException {
        return postMultipart("/certificates/upload", metadata, file, "file");
    }

    /**
     * POST with Basic Auth (per-request) — does not store a bearer token.
     */
    public JsonNode postWithBasicAuth(String path, Object body, String basicUsername, String basicPassword) throws IOException, ApiException {
        RequestBody rb = RequestBody.create(mapper.writeValueAsBytes(body), MediaType.get("application/json; charset=utf-8"));
        Request request = buildRequest("POST", path, rb, null, basicHeader(basicUsername, basicPassword));
        return executeJsonNode(request);
    }

    // ---------------------- internal plumbing ----------------------
    private Request buildRequest(String method, String path, RequestBody body, Map<String, String> headers, String basicAuthHeader) {
        String url = normalizePath(path);
        Request.Builder b = new Request.Builder().url(url);
        // attach method
        switch (method.toUpperCase()) {
            case "GET": b.get(); break;
            case "POST": b.post(body); break;
            case "PUT": b.put(body); break;
            case "DELETE": b.delete(); break;
            default: b.method(method.toUpperCase(), body); break;
        }
        // common headers
        b.header("Accept", "application/json");
        b.header("Content-Type", "application/json");
        // bearer token if present
        if (bearerToken != null && (basicAuthHeader == null || basicAuthHeader.isEmpty())) {
            b.header("Authorization", "Bearer " + bearerToken);
        }
        if (basicAuthHeader != null && !basicAuthHeader.isEmpty()) {
            b.header("Authorization", basicAuthHeader);
        }
        if (headers != null) {
            headers.forEach(b::header);
        }
        return b.build();
    }

    private String normalizePath(String path) {
        if (path == null) path = "";
        if (path.startsWith("http://") || path.startsWith("https://")) return path;
        String p = path.startsWith("/") ? path : "/" + path;
        return baseUrl + p;
    }

    private JsonNode executeJsonNode(Request request) throws IOException, ApiException {
        try (Response resp = client.newCall(request).execute()) {
            String body = resp.body() != null ? resp.body().string() : null;
            if (resp.isSuccessful()) {
                if (body == null || body.isBlank()) return null;
                return mapper.readTree(body);
            } else {
                String message = String.format("HTTP %d: %s", resp.code(), extractErrorMessage(body));
                throw new ApiException(resp.code(), message, body);
            }
        }
    }

    private static String extractErrorMessage(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) return "(empty response)";
        // Try to extract common fields (message, error)
        try {
            ObjectMapper m = new ObjectMapper();
            JsonNode n = m.readTree(responseBody);
            if (n.has("message")) return n.get("message").asText();
            if (n.has("error")) return n.get("error").asText();
            // fallback to the whole body
        } catch (Exception ignored) {
        }
        return responseBody;
    }

    private static String basicHeader(String username, String password) {
        if (username == null) return null;
        String token = username + ":" + (password == null ? "" : password);
        return "Basic " + Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
    }

    private static String guessMimeType(String filename) {
        String fn = filename == null ? "" : filename.toLowerCase();
        if (fn.endsWith(".pdf")) return "application/pdf";
        if (fn.endsWith(".png")) return "image/png";
        if (fn.endsWith(".jpg") || fn.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }
}
