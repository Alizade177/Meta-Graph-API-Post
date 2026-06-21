//
//package org.example;
//
//import com.google.gson.JsonArray;
//import com.google.gson.JsonElement;
//import com.google.gson.JsonObject;
//import com.google.gson.JsonParser;
//import io.github.cdimascio.dotenv.Dotenv;
//import io.github.cdimascio.dotenv.DotenvException;
//
//import java.io.IOException;
//import java.net.URI;
//import java.net.http.HttpClient;
//import java.net.http.HttpRequest;
//import java.net.http.HttpResponse;
//import java.time.DayOfWeek;
//import java.time.OffsetDateTime;
//import java.time.format.TextStyle;
//import java.util.ArrayList;
//import java.util.Comparator;
//import java.util.EnumMap;
//import java.util.List;
//import java.util.Locale;
//import java.util.Map;
//
///**
// * Meta Graph API Post Performans Analizi
// *
// * Bu proqram verilmis Facebook/Instagram test hesabinin son postlarini
// * Meta Graph API vasitesile ceker, her postun like ve serh sayini analiz edir,
// * en yuksek engagement-li postlari ve gun uzre statistikani terminalda gosterir.
// */
//public class Main {
//
//    private static final int POST_LIMIT = 20;
//
//    public static void main(String[] args) throws IOException, InterruptedException {
//
//        System.out.println("Current dir = " + System.getProperty("user.dir"));
//
//
//        Dotenv dotenv = loadDotenv();
//
//        String accessToken = getEnvVar(dotenv, "META_ACCESS_TOKEN");
//        String pageId = getEnvVar(dotenv, "META_PAGE_ID");
//
//        if (accessToken == null || accessToken.isBlank() || pageId == null || pageId.isBlank()) {
//            System.err.println("XETA: META_ACCESS_TOKEN ve ya META_PAGE_ID tapilmadi.");
//            System.err.println("Zehmet olmasa .env faylinda bu deyerleri tenzimleyin (bax: .env.example).");
//            System.err.println("Axtarilan yer: " + System.getProperty("user.dir") + "\\.env");
//            return;
//        }
//
//
//        System.out.println("Meta Graph API-dan postlar cekilir...\n");
//        JsonArray posts = fetchPosts(pageId, accessToken, POST_LIMIT);
//
//        if (posts == null || posts.isEmpty()) {
//            System.out.println("Hec bir post tapilmadi. Token, Page ID veya icazeleri yoxlayin.");
//            return;
//        }
//
//        System.out.println("Cemi " + posts.size() + " post tapildi.\n");
//
//
//        List<PostData> postList = new ArrayList<>();
//        for (JsonElement el : posts) {
//            JsonObject post = el.getAsJsonObject();
//
//            String message = post.has("message") ? post.get("message").getAsString() : "(metn yoxdur)";
//            String createdTime = post.has("created_time") ? post.get("created_time").getAsString() : null;
//
//            int likes = 0;
//            if (post.has("likes")) {
//                JsonObject likesObj = post.getAsJsonObject("likes");
//                if (likesObj.has("summary")) {
//                    likes = likesObj.getAsJsonObject("summary").get("total_count").getAsInt();
//                }
//            }
//
//            int comments = 0;
//            if (post.has("comments")) {
//                JsonObject commentsObj = post.getAsJsonObject("comments");
//                if (commentsObj.has("summary")) {
//                    comments = commentsObj.getAsJsonObject("summary").get("total_count").getAsInt();
//                }
//            }
//
//            String postId = post.has("id") ? post.get("id").getAsString() : "";
//
//            postList.add(new PostData(postId, message, createdTime, likes, comments));
//        }
//
//
//        printReport(postList);
//    }
//
//
//    private static Dotenv loadDotenv() {
//        String[] candidateDirs = {
//                System.getProperty("user.dir"),
//                System.getProperty("user.dir") + "/..",
//        };
//
//        for (String dir : candidateDirs) {
//            try {
//                Dotenv dotenv = Dotenv.configure()
//                        .directory(dir)
//                        .ignoreIfMissing()
//                        .load();
//
//
//                if (dotenv.get("META_ACCESS_TOKEN") != null) {
//                    System.out.println(".env tapildi: " + dir);
//                    return dotenv;
//                }
//            } catch (DotenvException ignored) {
//
//            }
//        }
//
//
//        return Dotenv.configure().ignoreIfMissing().load();
//    }
//
//
//    private static String getEnvVar(Dotenv dotenv, String key) {
//        String value = dotenv.get(key);
//        if (value == null || value.isBlank()) {
//            value = System.getenv(key);
//        }
//        return value;
//    }
//
//
//    private static JsonArray fetchPosts(String pageId, String accessToken, int limit) throws IOException, InterruptedException {
//        String fields = "id,message,created_time,"
//                + "likes.summary(true).limit(0),"
//                + "comments.summary(true).limit(0)";
//
//        String url = "https://graph.facebook.com/v19.0/" + pageId + "/feed"
//                + "?fields=" + fields
//                + "&limit=" + limit
//                + "&access_token=" + accessToken;
//
//        HttpClient client = HttpClient.newHttpClient();
//        HttpRequest request = HttpRequest.newBuilder()
//                .uri(URI.create(url))
//                .GET()
//                .build();
//
//        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
//
//        JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
//
//        if (root.has("error")) {
//            JsonObject error = root.getAsJsonObject("error");
//            String msg = error.has("message") ? error.get("message").getAsString() : "Naməlum xeta";
//            System.err.println("Graph API xetasi: " + msg);
//            return null;
//        }
//
//        return root.has("data") ? root.getAsJsonArray("data") : null;
//    }
//
//
//    private static void printReport(List<PostData> posts) {
//        System.out.println("==================================================");
//        System.out.println("           POST PERFORMANS ANALIZI HESABATI");
//        System.out.println("==================================================\n");
//
//        // Butun postlarin siyahisi
//        System.out.println("--- Butun postlar ---\n");
//        for (PostData p : posts) {
//            System.out.println(p.summaryLine());
//        }
//
//
//        List<PostData> sortedByEngagement = new ArrayList<>(posts);
//        sortedByEngagement.sort(Comparator.comparingInt(PostData::engagement).reversed());
//
//        System.out.println("\n--- Top 3: En yuksek engagement-li postlar ---\n");
//        int topCount = Math.min(3, sortedByEngagement.size());
//        for (int i = 0; i < topCount; i++) {
//            PostData p = sortedByEngagement.get(i);
//            System.out.println((i + 1) + ". " + p.summaryLine());
//        }
//
//
//        Map<DayOfWeek, Integer> likesByDay = new EnumMap<>(DayOfWeek.class);
//        Map<DayOfWeek, Integer> postCountByDay = new EnumMap<>(DayOfWeek.class);
//
//        for (PostData p : posts) {
//            if (p.createdTime == null) continue;
//            try {
//                DayOfWeek day = OffsetDateTime.parse(p.createdTime).getDayOfWeek();
//                likesByDay.merge(day, p.likes, Integer::sum);
//                postCountByDay.merge(day, 1, Integer::sum);
//            } catch (Exception ignored) {
//
//            }
//        }
//
//        System.out.println("\n--- Gunler uzre like statistikasi ---\n");
//        DayOfWeek bestDay = null;
//        double bestAvg = -1;
//
//        for (DayOfWeek day : DayOfWeek.values()) {
//            int totalLikes = likesByDay.getOrDefault(day, 0);
//            int count = postCountByDay.getOrDefault(day, 0);
//            if (count == 0) continue;
//
//            double avg = (double) totalLikes / count;
//            String dayName = day.getDisplayName(TextStyle.FULL, new Locale("az"));
//            System.out.printf("%-12s | post sayi: %-3d | cemi like: %-5d | orta like: %.1f%n",
//                    dayName, count, totalLikes, avg);
//
//            if (avg > bestAvg) {
//                bestAvg = avg;
//                bestDay = day;
//            }
//        }
//
//
//        System.out.println("\n--- Qisa netice ---\n");
//
//        double overallAvgLikes = posts.stream().mapToInt(p -> p.likes).average().orElse(0);
//        double overallAvgComments = posts.stream().mapToInt(p -> p.comments).average().orElse(0);
//
//        System.out.printf("- Analiz edilen post sayi: %d%n", posts.size());
//        System.out.printf("- Postlarin orta like sayi: %.1f%n", overallAvgLikes);
//        System.out.printf("- Postlarin orta serh sayi: %.1f%n", overallAvgComments);
//
//        if (bestDay != null) {
//            String bestDayName = bestDay.getDisplayName(TextStyle.FULL, new Locale("az"));
//            System.out.printf("- En yuksek orta like toplayan gun: %s (orta %.1f like)%n", bestDayName, bestAvg);
//        }
//
//        if (!sortedByEngagement.isEmpty()) {
//            PostData best = sortedByEngagement.get(0);
//            System.out.printf("- En yuksek engagement-li tek post: \"%s\" (%d like, %d serh)%n",
//                    truncate(best.message, 60), best.likes, best.comments);
//        }
//
//        System.out.println("\n==================================================");
//    }
//
//    private static String truncate(String text, int maxLen) {
//        if (text == null) return "";
//        return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
//    }
//
//
//    private static class PostData {
//        final String id;
//        final String message;
//        final String createdTime;
//        final int likes;
//        final int comments;
//
//        PostData(String id, String message, String createdTime, int likes, int comments) {
//            this.id = id;
//            this.message = message;
//            this.createdTime = createdTime;
//            this.likes = likes;
//            this.comments = comments;
//        }
//
//        int engagement() {
//            return likes + comments;
//        }
//
//        String summaryLine() {
//            String shortMsg = truncate(message == null ? "(metn yoxdur)" : message.replace("\n", " "), 50);
//            return String.format("[%s] \"%s\" | Like: %d | Serh: %d | Engagement: %d",
//                    createdTime == null ? "tarix yoxdur" : createdTime, shortMsg, likes, comments, engagement());
//        }
//    }
//}

package org.example;

import com.google.gson.JsonArray;

import java.io.IOException;
import java.util.List;

public class Main {

    private static final int POST_LIMIT = 20;

    public static void main(String[] args) throws IOException, InterruptedException {
        System.out.println("Current dir = " + System.getProperty("user.dir"));

        EnvConfig config = new EnvConfig();
        String accessToken = config.get("META_ACCESS_TOKEN");
        String pageId = config.get("META_PAGE_ID");

        if (accessToken == null || accessToken.isBlank() || pageId == null || pageId.isBlank()) {
            System.err.println("XETA: META_ACCESS_TOKEN ve ya META_PAGE_ID tapilmadi.");
            System.err.println("Zehmet olmasa .env faylinda bu deyerleri tenzimleyin (bax: .env.example).");
            System.err.println("Axtarilan yer: " + System.getProperty("user.dir") + "\\.env");
            return;
        }

        System.out.println("Meta Graph API-dan postlar cekilir...\n");

        MetaGraphApiClient apiClient = new MetaGraphApiClient();
        JsonArray posts = apiClient.fetchPosts(pageId, accessToken, POST_LIMIT);

        if (posts == null || posts.isEmpty()) {
            System.out.println("Hec bir post tapilmadi. Token, Page ID veya icazeleri yoxlayin.");
            return;
        }

        System.out.println("Cemi " + posts.size() + " post tapildi.\n");

        List<PostData> postList = PostDataParser.parse(posts);

        new PostReportGenerator().printReport(postList);
    }
}