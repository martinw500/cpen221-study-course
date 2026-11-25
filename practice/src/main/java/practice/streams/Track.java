package practice.streams;

import java.util.List;

/** An immutable track. Provided. Do not change this class. */
public final class Track {
    private final String title;
    private final String artist;
    private final String genre;
    private final int seconds;
    private final int plays;
    private final List<String> features;

    public Track(String title, String artist, String genre, int seconds, int plays, List<String> features) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.seconds = seconds;
        this.plays = plays;
        this.features = List.copyOf(features);
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getGenre() {
        return genre;
    }

    public int getSeconds() {
        return seconds;
    }

    public int getPlays() {
        return plays;
    }

    public List<String> getFeatures() {
        return features;
    }
}
