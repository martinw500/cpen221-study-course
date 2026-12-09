package practice.exam.tiktok;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Quick tests. The first four are the lab's own LambdaTester tests; the last three are the
 * examples for methods 4 to 6.
 */
@Tag("smoke")
class TikTokSmokeTest {
    static TikTokVideo vid1 = new TikTokVideo("vid1", "user1", 150, 50, 30, 5000,
            LocalDateTime.now().minusDays(2));
    static TikTokVideo vid2 = new TikTokVideo("vid2", "user2", 90, 20, 10, 3000,
            LocalDateTime.now().minusDays(5));
    static TikTokVideo vid3 = new TikTokVideo("vid3", "user1", 200, 70, 50, 10000,
            LocalDateTime.now().minusDays(3));
    static TikTokVideo vid4 = new TikTokVideo("vid4", "user3", 50, 5, 3, 1000,
            LocalDateTime.now().minusDays(1));
    static List<TikTokVideo> videos = List.of(vid1, vid2, vid3, vid4);

    static List<TikTokVideo> filterVideos(List<TikTokVideo> videos, Predicate<TikTokVideo> condition) {
        return videos.stream()
                .filter(condition)
                .collect(Collectors.toList());
    }

    @Test
    void testLambdaLikes() {
        Predicate<TikTokVideo> condition = TikTokHelper.filterVideosByLikes(100);
        assertEquals(List.of(vid1, vid3), filterVideos(videos, condition));
    }

    @Test
    void testLambdaUser() {
        Predicate<TikTokVideo> condition = TikTokHelper.filterVideosByUser("user1");
        assertEquals(List.of(vid1, vid3), filterVideos(videos, condition));
    }

    @Test
    void testLambdaEngagement() {
        Predicate<TikTokVideo> condition = TikTokHelper.filterVideosByEngagement(100);
        assertEquals(List.of(vid1, vid2, vid3), filterVideos(videos, condition));
    }

    @Test
    void testLambdaComposition() {
        Predicate<TikTokVideo> conditionLikes = TikTokHelper.filterVideosByLikes(100);
        Predicate<TikTokVideo> conditionEngagement = TikTokHelper.filterVideosByEngagement(260);
        assertEquals(List.of(vid3), filterVideos(videos, conditionLikes.and(conditionEngagement)));
    }

    @Test
    void method4_rankByEngagement() {
        assertEquals(List.of(vid3, vid1, vid2, vid4), TikTokHelper.rankByEngagement(videos));
    }

    @Test
    void method5_totalEngagement() {
        assertEquals(728, TikTokHelper.totalEngagement(videos));
    }

    @Test
    void method6_mostActiveUploader() {
        assertEquals(Optional.of("user1"), TikTokHelper.mostActiveUploader(videos));
    }
}
