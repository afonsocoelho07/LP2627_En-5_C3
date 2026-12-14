package com.upt.lp.perdidosachadosclient.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiService {

    private static final String BASE_URL = "http://localhost:8080";

    private final HttpClient client = HttpClient.newHttpClient();

    public String get(String path)
            throws IOException, InterruptedException {
        return enviar("GET", path, null);
    }

    public String post(String path, String json)
            throws IOException, InterruptedException {
        return enviar("POST", path, json);
    }

    public String put(String path, String json)
            throws IOException, InterruptedException {
        return enviar("PUT", path, json);
    }

    public String patch(String path, String json)
            throws IOException, InterruptedException {
        return enviar("PATCH", path, json);
    }

    public String delete(String path)
            throws IOException, InterruptedException {
        return enviar("DELETE", path, null);
    }

    private String enviar(String metodo, String path, String json)
            throws IOException, InterruptedException {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json");

        if (json != null) {
            builder.header("Content-Type", "application/json");
            builder.method(metodo,
                    HttpRequest.BodyPublishers.ofString(json));
        } else {
            builder.method(metodo,
                    HttpRequest.BodyPublishers.noBody());
        }

        HttpResponse<String> response = client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200
                || response.statusCode() >= 300) {

            throw new IOException(
                    "Erro HTTP " + response.statusCode());
        }

        return response.body();
    }
}