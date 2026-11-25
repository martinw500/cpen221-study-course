package practice.streams;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

public final class Tracks {
    private Tracks() { }

    public static List<String> titlesInGenre(List<Track> tracks, String genre) {
        return tracks.stream()
                .filter(t -> t.getGenre().equals(genre))
                .map(Track::getTitle)
                .toList();
    }

    public static int totalPlays(List<Track> tracks, String artist) {
        return tracks.stream()
                .filter(t -> t.getArtist().equals(artist))
                .mapToInt(Track::getPlays)
                .sum();
    }

    public static List<String> genresWithAtLeast(List<Track> tracks, int minPlays) {
        return tracks.stream()
                .filter(t -> t.getPlays() >= minPlays)
                .map(Track::getGenre)
                .distinct()
                .toList();
    }

    public static Optional<String> mostPlayedTitle(List<Track> tracks) {
        return tracks.stream()
                .reduce((a, b) -> b.getPlays() >= a.getPlays() ? b : a)
                .map(Track::getTitle);
    }

    public static OptionalDouble averageSeconds(List<Track> tracks, String artist) {
        return tracks.stream()
                .filter(t -> t.getArtist().equals(artist))
                .mapToInt(Track::getSeconds)
                .average();
    }

    public static List<String> featuredInGenre(List<Track> tracks, String genre) {
        return tracks.stream()
                .filter(t -> t.getGenre().equals(genre))
                .flatMap(t -> t.getFeatures().stream())
                .distinct()
                .toList();
    }
}
