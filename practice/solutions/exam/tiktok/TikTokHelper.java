package practice.exam.tiktok;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Lab 8: TikTok analysis with lambdas and streams.
 *
 * <p>Methods 1 to 3 are the lab's own task: each returns a function (a {@link Predicate}),
 * which the caller then passes to {@code filter}, for example
 * {@code videos.stream().filter(TikTokHelper.filterVideosByLikes(100))}. Write each as a
 * lambda. Methods 4 to 6 are the analyses from the lab handout's examples, made into
 * methods.
 *
 * <p>Rules: lambdas and streams only, with no loops. The grading tests include one that
 * reads this file and fails if it finds the keyword {@code for}, {@code while} or
 * {@code do}, or a call to {@code forEach}, outside comments. Do not change any method
 * signature, and do not change {@link TikTokVideo}.
 *
 * <p>The <b>engagement</b> of a video is likes + shares + comments. Views do not count.
 *
 * <p>The lab's tests never use a video exactly at a threshold, so they leave open whether,
 * say, exactly 100 likes passes {@code filterVideosByLikes(100)}. This version says it does:
 * methods 1 and 3 use "at least".
 *
 * <p>The examples use the four videos from the lab's {@code LambdaTester}:
 * <pre>
 *            uploader likes shares comments  views  engagement
 *     vid1   user1     150    50      30     5000     230
 *     vid2   user2      90    20      10     3000     120
 *     vid3   user1     200    70      50    10000     320
 *     vid4   user3      50     5       3     1000      58
 * </pre>
 * No argument is null, and no list has null elements.
 */
public final class TikTokHelper {
    private TikTokHelper() { }

    /**
     * Method 1. A test that is true for a video with at least {@code minLikes} likes.
     * Example: filtering the four videos with filterVideosByLikes(100) keeps [vid1, vid3].
     */
    public static Predicate<TikTokVideo> filterVideosByLikes(int minLikes) {
        return video -> video.getLikes() >= minLikes;
    }

    /**
     * Method 2. A test that is true for a video uploaded by {@code user}.
     * Example: filtering with filterVideosByUser("user1") keeps [vid1, vid3].
     */
    public static Predicate<TikTokVideo> filterVideosByUser(String user) {
        return video -> video.getUploader().equals(user);
    }

    /**
     * Method 3. A test that is true for a video whose engagement is at least
     * {@code minEngagement}. Example: filtering with filterVideosByEngagement(100) keeps
     * [vid1, vid2, vid3]. Combined with method 1,
     * filterVideosByLikes(100).and(filterVideosByEngagement(260)) keeps [vid3].
     */
    public static Predicate<TikTokVideo> filterVideosByEngagement(int minEngagement) {
        return video -> video.getLikes() + video.getShares() + video.getComments() >= minEngagement;
    }

    /**
     * Method 4. The videos ranked by engagement, highest engagement first. Videos with
     * equal engagement keep their order from the list. Returns a new list; {@code videos}
     * is not changed. Example: [vid3, vid1, vid2, vid4].
     */
    public static List<TikTokVideo> rankByEngagement(List<TikTokVideo> videos) {
        return videos.stream()
                .sorted(Comparator.comparingInt(
                        (TikTokVideo v) -> v.getLikes() + v.getShares() + v.getComments()).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Method 5. The total engagement of all the videos; 0 for an empty list.
     * Example: 230 + 120 + 320 + 58 = 728.
     */
    public static int totalEngagement(List<TikTokVideo> videos) {
        return videos.stream()
                .mapToInt(v -> v.getLikes() + v.getShares() + v.getComments())
                .sum();
    }

    /**
     * Method 6. The uploader with the most videos in the list. If several uploaders tie
     * for the most, the one whose name comes first in String order ({@code compareTo}, so
     * "user10" comes before "user9"). An empty Optional for an empty list.
     * Example: Optional[user1] (2 videos).
     */
    public static Optional<String> mostActiveUploader(List<TikTokVideo> videos) {
        return videos.stream()
                .collect(Collectors.groupingBy(TikTokVideo::getUploader, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .reduce((a, b) -> b.getValue() > a.getValue() ? b : a)
                .map(Map.Entry::getKey);
    }
}
