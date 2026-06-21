package org.example;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public final class PostDataParser {

    private PostDataParser() {
    }

    public static List<PostData> parse(JsonArray posts) {
        List<PostData> postList = new ArrayList<>();

        for (JsonElement el : posts) {
            JsonObject post = el.getAsJsonObject();

            String message = post.has("message") ? post.get("message").getAsString() : "(metn yoxdur)";
            String createdTime = post.has("created_time") ? post.get("created_time").getAsString() : null;

            int likes = extractCount(post, "likes");
            int comments = extractCount(post, "comments");

            String postId = post.has("id") ? post.get("id").getAsString() : "";

            postList.add(new PostData(postId, message, createdTime, likes, comments));
        }

        return postList;
    }

    private static int extractCount(JsonObject post, String fieldName) {
        if (!post.has(fieldName)) return 0;

        JsonObject fieldObj = post.getAsJsonObject(fieldName);
        if (fieldObj.has("summary")) {
            return fieldObj.getAsJsonObject("summary").get("total_count").getAsInt();
        }
        return 0;
    }
}