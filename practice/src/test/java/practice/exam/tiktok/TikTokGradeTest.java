package practice.exam.tiktok;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Grading tests: each method has its own tests. */
@Tag("grade")
class TikTokGradeTest {
    static final LocalDateTime T = LocalDateTime.of(2026, 11, 20, 12, 0);
    static final List<TikTokVideo> VIDEOS = TikTokSmokeTest.videos;
    static final TikTokVideo vid1 = TikTokSmokeTest.vid1;
    static final TikTokVideo vid2 = TikTokSmokeTest.vid2;
    static final TikTokVideo vid3 = TikTokSmokeTest.vid3;
    static final TikTokVideo vid4 = TikTokSmokeTest.vid4;

    static TikTokVideo v(String id, String user, int likes, int shares, int comments, int views) {
        return new TikTokVideo(id, user, likes, shares, comments, views, T);
    }

    static List<TikTokVideo> keep(List<TikTokVideo> videos, Predicate<TikTokVideo> p) {
        return videos.stream().filter(p).toList();
    }

    // ---- the rule: no loops ----

    @Test
    void rule_noLoops() throws Exception {
        String src = Files.readString(Path.of("src/main/java/practice/exam/tiktok/TikTokHelper.java"))
                .replaceAll("(?s)/\\*.*?\\*/|//[^\\n]*|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'", " ");
        Matcher m = Pattern.compile("\\b(for|while|do)\\b|\\bforEach(Ordered)?\\s*\\(").matcher(src);
        boolean found = m.find();
        assertFalse(found, () -> "TikTokHelper.java uses a loop (" + m.group() + "): use lambdas and streams only");
    }

    // ---- Method 1: filterVideosByLikes ----

    @Test
    void method1_example() {
        assertEquals(List.of(vid1, vid3), keep(VIDEOS, TikTokHelper.filterVideosByLikes(100)));
    }

    @Test
    void method1_atLeastIncludesTheBoundary() {
        assertEquals(List.of(vid1, vid3), keep(VIDEOS, TikTokHelper.filterVideosByLikes(150)));
        assertEquals(List.of(vid3), keep(VIDEOS, TikTokHelper.filterVideosByLikes(151)));
        assertEquals(VIDEOS, keep(VIDEOS, TikTokHelper.filterVideosByLikes(0)));
    }

    @Test
    void method1_onlyLikesCount() {
        TikTokVideo manyShares = v("s", "u", 10, 500, 500, 99999);
        assertFalse(TikTokHelper.filterVideosByLikes(11).test(manyShares));
        assertTrue(TikTokHelper.filterVideosByLikes(10).test(manyShares));
    }

    // ---- Method 2: filterVideosByUser ----

    @Test
    void method2_example() {
        assertEquals(List.of(vid1, vid3), keep(VIDEOS, TikTokHelper.filterVideosByUser("user1")));
        assertEquals(List.of(vid4), keep(VIDEOS, TikTokHelper.filterVideosByUser("user3")));
    }

    @Test
    void method2_noSuchUser() {
        assertEquals(List.of(), keep(VIDEOS, TikTokHelper.filterVideosByUser("user9")));
    }

    @Test
    void method2_comparesContentsNotReferences() {
        String name = new String("user1");
        assertEquals(List.of(vid1, vid3), keep(VIDEOS, TikTokHelper.filterVideosByUser(name)));
    }

    // ---- Method 3: filterVideosByEngagement ----

    @Test
    void method3_example() {
        assertEquals(List.of(vid1, vid2, vid3), keep(VIDEOS, TikTokHelper.filterVideosByEngagement(100)));
    }

    @Test
    void method3_atLeastIncludesTheBoundary() {
        assertEquals(List.of(vid1, vid3), keep(VIDEOS, TikTokHelper.filterVideosByEngagement(230)));
        assertEquals(List.of(vid3), keep(VIDEOS, TikTokHelper.filterVideosByEngagement(231)));
    }

    @Test
    void method3_viewsDoNotCount() {
        TikTokVideo viral = v("x", "u", 1, 1, 1, 1_000_000);
        assertTrue(TikTokHelper.filterVideosByEngagement(3).test(viral));
        assertFalse(TikTokHelper.filterVideosByEngagement(4).test(viral));
    }

    @Test
    void method3_composition() {
        Predicate<TikTokVideo> both = TikTokHelper.filterVideosByLikes(100)
                .and(TikTokHelper.filterVideosByEngagement(260));
        assertEquals(List.of(vid3), keep(VIDEOS, both));
    }

    // ---- Method 4: rankByEngagement ----

    @Test
    void method4_example() {
        assertEquals(List.of(vid3, vid1, vid2, vid4), TikTokHelper.rankByEngagement(VIDEOS));
    }

    @Test
    void method4_sumNotViewsNotLikes() {
        TikTokVideo a = v("a", "u", 100, 0, 0, 1);       // 100
        TikTokVideo b = v("b", "u", 10, 200, 0, 2);      // 210
        TikTokVideo c = v("c", "u", 50, 0, 100, 99999);  // 150
        assertEquals(List.of(b, c, a), TikTokHelper.rankByEngagement(List.of(a, b, c)));
    }

    @Test
    void method4_tiesKeepListOrder() {
        TikTokVideo a = v("a", "u", 10, 0, 0, 1);
        TikTokVideo b = v("b", "u", 0, 10, 0, 2);
        TikTokVideo c = v("c", "u", 0, 0, 10, 3);
        TikTokVideo d = v("d", "u", 30, 0, 0, 0);
        assertEquals(List.of(d, a, b, c), TikTokHelper.rankByEngagement(List.of(a, b, c, d)));
        assertEquals(List.of(), TikTokHelper.rankByEngagement(List.of()));
    }

    @Test
    void method4_doesNotChangeTheList() {
        List<TikTokVideo> list = new ArrayList<>(VIDEOS);
        TikTokHelper.rankByEngagement(list);
        assertEquals(VIDEOS, list);
    }

    // ---- Method 5: totalEngagement ----

    @Test
    void method5_example() {
        assertEquals(728, TikTokHelper.totalEngagement(VIDEOS));
    }

    @Test
    void method5_emptyAndViews() {
        assertEquals(0, TikTokHelper.totalEngagement(List.of()));
        assertEquals(6, TikTokHelper.totalEngagement(List.of(v("a", "u", 1, 2, 3, 1000))));
    }

    // ---- Method 6: mostActiveUploader ----

    @Test
    void method6_example() {
        assertEquals(Optional.of("user1"), TikTokHelper.mostActiveUploader(VIDEOS));
    }

    @Test
    void method6_countsVideosNotLikes() {
        List<TikTokVideo> list = List.of(v("1", "big", 1000, 0, 0, 0), v("2", "small", 1, 0, 0, 0),
                v("3", "small", 1, 0, 0, 0));
        assertEquals(Optional.of("small"), TikTokHelper.mostActiveUploader(list));
    }

    @Test
    void method6_tieGoesToTheAlphabeticallyFirst() {
        List<TikTokVideo> list = List.of(v("1", "zed", 0, 0, 0, 0), v("2", "amy", 0, 0, 0, 0),
                v("3", "kai", 0, 0, 0, 0), v("4", "zed", 0, 0, 0, 0), v("5", "kai", 0, 0, 0, 0),
                v("6", "amy", 0, 0, 0, 0), v("7", "bob", 0, 0, 0, 0));
        assertEquals(Optional.of("amy"), TikTokHelper.mostActiveUploader(list));
        List<TikTokVideo> two = List.of(v("1", "user9", 0, 0, 0, 0), v("2", "user10", 0, 0, 0, 0));
        assertEquals(Optional.of("user10"), TikTokHelper.mostActiveUploader(two));
    }

    @Test
    void method6_empty() {
        assertEquals(Optional.empty(), TikTokHelper.mostActiveUploader(List.of()));
    }
}
