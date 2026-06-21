package org.example;

import java.time.DayOfWeek;
import java.time.OffsetDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Post siyahisindan terminalda gosterilecek hesabat hazirlayir.
 */
public class PostReportGenerator {

    public void printReport(List<PostData> posts) {
        System.out.println("==================================================");
        System.out.println("           POST PERFORMANS ANALIZI HESABATI");
        System.out.println("==================================================\n");

        printAllPosts(posts);

        List<PostData> sortedByEngagement = sortByEngagement(posts);
        printTopPosts(sortedByEngagement);

        Map<DayOfWeek, Integer> likesByDay = new EnumMap<>(DayOfWeek.class);
        Map<DayOfWeek, Integer> postCountByDay = new EnumMap<>(DayOfWeek.class);
        aggregateByDay(posts, likesByDay, postCountByDay);

        DayOfWeek bestDay = printDayStats(likesByDay, postCountByDay);
        double bestAvg = bestDay != null
                ? (double) likesByDay.get(bestDay) / postCountByDay.get(bestDay)
                : -1;

        printSummary(posts, sortedByEngagement, bestDay, bestAvg);

        System.out.println("\n==================================================");
    }

    private void printAllPosts(List<PostData> posts) {
        System.out.println("--- Butun postlar ---\n");
        for (PostData p : posts) {
            System.out.println(p.summaryLine());
        }
    }

    private List<PostData> sortByEngagement(List<PostData> posts) {
        List<PostData> sorted = new ArrayList<>(posts);
        sorted.sort(Comparator.comparingInt(PostData::engagement).reversed());
        return sorted;
    }

    private void printTopPosts(List<PostData> sortedByEngagement) {
        System.out.println("\n--- Top 3: En yuksek engagement-li postlar ---\n");
        int topCount = Math.min(3, sortedByEngagement.size());
        for (int i = 0; i < topCount; i++) {
            PostData p = sortedByEngagement.get(i);
            System.out.println((i + 1) + ". " + p.summaryLine());
        }
    }

    private void aggregateByDay(List<PostData> posts,
                                Map<DayOfWeek, Integer> likesByDay,
                                Map<DayOfWeek, Integer> postCountByDay) {
        for (PostData p : posts) {
            if (p.createdTime() == null) continue;
            try {
                DayOfWeek day = OffsetDateTime.parse(p.createdTime()).getDayOfWeek();
                likesByDay.merge(day, p.likes(), Integer::sum);
                postCountByDay.merge(day, 1, Integer::sum);
            } catch (Exception ignored) {
                // tarix parse olunmadi, bu postu statistikaya qatma
            }
        }
    }

    private DayOfWeek printDayStats(Map<DayOfWeek, Integer> likesByDay, Map<DayOfWeek, Integer> postCountByDay) {
        System.out.println("\n--- Gunler uzre like statistikasi ---\n");

        DayOfWeek bestDay = null;
        double bestAvg = -1;

        for (DayOfWeek day : DayOfWeek.values()) {
            int totalLikes = likesByDay.getOrDefault(day, 0);
            int count = postCountByDay.getOrDefault(day, 0);
            if (count == 0) continue;

            double avg = (double) totalLikes / count;
            String dayName = day.getDisplayName(TextStyle.FULL, new Locale("az"));
            System.out.printf("%-12s | post sayi: %-3d | cemi like: %-5d | orta like: %.1f%n",
                    dayName, count, totalLikes, avg);

            if (avg > bestAvg) {
                bestAvg = avg;
                bestDay = day;
            }
        }

        return bestDay;
    }

    private void printSummary(List<PostData> posts, List<PostData> sortedByEngagement,
                              DayOfWeek bestDay, double bestAvg) {
        System.out.println("\n--- Qisa netice ---\n");

        double overallAvgLikes = posts.stream().mapToInt(PostData::likes).average().orElse(0);
        double overallAvgComments = posts.stream().mapToInt(PostData::comments).average().orElse(0);

        System.out.printf("- Analiz edilen post sayi: %d%n", posts.size());
        System.out.printf("- Postlarin orta like sayi: %.1f%n", overallAvgLikes);
        System.out.printf("- Postlarin orta serh sayi: %.1f%n", overallAvgComments);

        if (bestDay != null) {
            String bestDayName = bestDay.getDisplayName(TextStyle.FULL, new Locale("az"));
            System.out.printf("- En yuksek orta like toplayan gun: %s (orta %.1f like)%n", bestDayName, bestAvg);
        }

        if (!sortedByEngagement.isEmpty()) {
            PostData best = sortedByEngagement.get(0);
            System.out.printf("- En yuksek engagement-li tek post: \"%s\" (%d like, %d serh)%n",
                    TextUtils.truncate(best.message(), 60), best.likes(), best.comments());
        }
    }
}