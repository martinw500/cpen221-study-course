package practice.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class TracksSmokeTest {
    private List<Track> sample() {
        return List.of(
                new Track("Alpha", "Ada", "Pop", 180, 10, List.of("Bea")),
                new Track("Beta", "Bea", "Rock", 200, 50, List.of("Ada", "Cy")),
                new Track("Gamma", "Ada", "Pop", 240, 50, List.of()),
                new Track("Delta", "Cy", "Jazz", 100, 0, List.of("Bea")),
                new Track("Epsilon", "Bea", "Pop", 300, 7, List.of("Ada")));
    }

    @Test
    void titlesInGenre() {
        assertEquals(List.of("Alpha", "Gamma", "Epsilon"), Tracks.titlesInGenre(sample(), "Pop"));
    }

    @Test
    void totalPlays() {
        assertEquals(60, Tracks.totalPlays(sample(), "Ada"));
    }

    @Test
    void genresWithAtLeast() {
        assertEquals(List.of("Rock", "Pop"), Tracks.genresWithAtLeast(sample(), 50));
    }

    @Test
    void mostPlayedTitleBreaksTiesTowardTheLaterTrack() {
        assertEquals(Optional.of("Gamma"), Tracks.mostPlayedTitle(sample()));
    }

    @Test
    void averageSeconds() {
        var avg = Tracks.averageSeconds(sample(), "Bea");
        assertTrue(avg.isPresent());
        assertEquals(250.0, avg.getAsDouble(), 1e-9);
    }

    @Test
    void featuredInGenre() {
        assertEquals(List.of("Bea", "Ada"), Tracks.featuredInGenre(sample(), "Pop"));
    }
}
