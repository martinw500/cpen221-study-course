package practice.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class TracksGradeTest {
    @Test
    void noLoops() throws Exception {
        String src = Files.readString(Path.of("src/main/java/practice/streams/Tracks.java")).replaceAll("(?s)/\\*.*?\\*/|//[^\\n]*", ""); // comments may mention "for"
        assertFalse(src.contains("for ") || src.contains("for(") || src.contains("while"));
        assertFalse(src.contains("forEach"));
    }

    @Test
    void missingGenreAndArtist() {
        List<Track> tracks = List.of(new Track("Solo", "Ada", "Pop", 10, 1, List.of()));
        assertEquals(List.of(), Tracks.titlesInGenre(tracks, "Jazz"));
        assertEquals(0, Tracks.totalPlays(tracks, "Bea"));
        assertEquals(Optional.empty(), Tracks.mostPlayedTitle(List.of()));
        assertTrue(Tracks.averageSeconds(tracks, "Bea").isEmpty());
        assertEquals(List.of(), Tracks.featuredInGenre(tracks, "Jazz"));
        assertEquals(List.of(), Tracks.genresWithAtLeast(tracks, 2));
    }

    @Test
    void distinctKeepsTheFirstGenreAndTheFirstFeature() {
        List<Track> tracks = List.of(
                new Track("A", "Z", "Pop", 1, 10, List.of("Bea", "Ada")),
                new Track("B", "Z", "Rock", 1, 10, List.of("Cy")),
                new Track("C", "Z", "Pop", 1, 10, List.of("Bea", "Cy")));
        assertEquals(List.of("Pop", "Rock"), Tracks.genresWithAtLeast(tracks, 10));
        assertEquals(List.of("Bea", "Ada", "Cy"), Tracks.featuredInGenre(tracks, "Pop"));
    }

    @Test
    void laterTrackWinsAPlayTie() {
        List<Track> tracks = List.of(
                new Track("First", "Z", "Pop", 1, 3, List.of()),
                new Track("Second", "Z", "Pop", 1, 3, List.of()));
        assertEquals(Optional.of("Second"), Tracks.mostPlayedTitle(tracks));
    }

    @Test
    void doesNotModifyTheInputList() {
        List<Track> tracks = new ArrayList<>();
        tracks.add(new Track("Solo", "Ada", "Pop", 12, 4, List.of("Bea")));
        Tracks.titlesInGenre(tracks, "Pop");
        Tracks.featuredInGenre(tracks, "Pop");
        assertEquals(1, tracks.size());
        assertEquals("Solo", tracks.get(0).getTitle());
    }

    @Test
    void averageOfOneTrackIsThatLength() {
        List<Track> tracks = List.of(new Track("Solo", "Ada", "Pop", 12, 4, List.of()));
        assertEquals(12.0, Tracks.averageSeconds(tracks, "Ada").getAsDouble(), 1e-9);
        assertEquals(List.of("Pop"), Tracks.genresWithAtLeast(tracks, 0));
        assertEquals(4, Tracks.totalPlays(tracks, "Ada"));
    }
}
