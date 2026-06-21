package org.example;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Meta Graph API ile elaqe saxlayan client.
 */
public class MetaGraphApiClient {

    private static final String API_VERSION = "v19.0";
    private static final String BASE_URL = "https://graph.facebook.com/" + API_VERSION;

    private final HttpClient httpClient;

    public MetaGraphApiClient() {
        this.httpClient = HttpClient.newHttpClient();
    }

    public JsonArray fetchPosts(String pageId, String accessToken, int limit) throws IOException, InterruptedException {
        String fields = "id,message,created_time,"
                + "likes.summary(true).limit(0),"
                + "comments.summary(true).limit(0)";

        String url = BASE_URL + "/" + pageId + "/feed"
                + "?fields=" + fields
                + "&limit=" + limit
                + "&access_token=" + accessToken;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();

        if (root.has("error")) {
            JsonObject error = root.getAsJsonObject("error");
            String msg = error.has("message") ? error.get("message").getAsString() : "Naməlum xeta";
            System.err.println("Graph API xetasi: " + msg);
            return null;
        }

        return root.has("data") ? root.getAsJsonArray("data") : null;
    }
}