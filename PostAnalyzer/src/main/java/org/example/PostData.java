package org.example;

public record PostData(
        String id,
        String message,
        String createdTime,
        int likes,
        int comments
) {

    int engagement() {
        return likes + comments;
    }

    String summaryLine() {
        String shortMsg = TextUtils.truncate(
                message == null ? "(metn yoxdur)" : message.replace("\n", " "), 50);
        return String.format("[%s] \"%s\" | Like: %d | Serh: %d | Engagement: %d",
                createdTime == null ? "tarix yoxdur" : createdTime, shortMsg, likes, comments, engagement());
    }
}