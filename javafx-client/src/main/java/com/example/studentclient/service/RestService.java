package com.example.studentclient.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.IOException;

public class RestService {
    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String baseUrl;

    public RestService(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String login(String username, String password) throws IOException {
        // placeholder: build JSON body and POST to /api/auth/login
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        String json = mapper.writeValueAsString(new LoginRequest(username, password));
        RequestBody body = RequestBody.create(json, JSON);
        Request request = new Request.Builder().url(baseUrl + "/api/auth/login").post(body).build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);
            return response.body() != null ? response.body().string() : null;
        }
    }

    private record LoginRequest(String username, String password) {}
}
