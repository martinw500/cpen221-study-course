package practice.streams;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Same rules as the quiz coding question. Solve every method with lambdas and
 * streams only: no loops and no local variables. One return statement each is enough.
 */
public final class Tracks {
    private Tracks() { }

    /**
     * Titles of tracks whose genre equals {@code genre}, in list order.
     *
     * @param tracks non-null, no null elements
     */
    public static List<String> titlesInGenre(List<Track> tracks, String genre) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Total plays of tracks by {@code artist}. Zero when that artist has no tracks.
     */
    public static int totalPlays(List<Track> tracks, String artist) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Genres of tracks with at least {@code minPlays} plays. First time a genre
     * appears wins, later duplicates are dropped.
     */
    public static List<String> genresWithAtLeast(List<Track> tracks, int minPlays) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Title of the track with the most plays. On a tie, the later track wins.
     * Empty when {@code tracks} is empty.
     */
    public static Optional<String> mostPlayedTitle(List<Track> tracks) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Mean length in seconds of tracks by {@code artist}. Empty when that artist
     * has no tracks.
     */
    public static OptionalDouble averageSeconds(List<Track> tracks, String artist) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Featured artists on tracks in {@code genre}, flattened in encounter order.
     * The first time a name appears wins.
     */
    public static List<String> featuredInGenre(List<Track> tracks, String genre) {
        throw new UnsupportedOperationException("TODO");
    }
}
