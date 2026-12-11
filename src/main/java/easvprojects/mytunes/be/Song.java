package easvprojects.mytunes.be;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

// Represents a song and stores all its information.
public class Song {
    private final int id; // Unique ID of the song.
    private final String name; // Name of the song.
    private final Artist artist; // Artist who performs the song.
    private final Album album; // Album the song belongs to.
    private final List<Genre> genres; // Genres associated with the song.
    private final Duration length; // Duration of the song.
    private final Path filePath; // Path to the audio file.

    // Creates a song with all its information.
    public Song(int id, String name, Artist artist, Album album, List<Genre> genres, Duration length, Path filePath) {
        this.id = id;
        this.name = name;
        this.artist = artist;
        this.album = album;
        this.genres = genres;
        this.length = length;
        this.filePath = filePath;
    }

    // Returns the song's ID.
    public int getId() {
        return id;
    }

    // Returns the song's name.
    public String getName() {
        return name;
    }

    // Returns the artist.
    public Artist getArtist() {
        return artist;
    }

    // Returns the album.
    public Album getAlbum() {
        return album;
    }

    // Returns the song's genres.
    public List<Genre> getGenres() {
        return genres;
    }

    // Returns the song's duration.
    public Duration getLength() {
        return length;
    }

    // Returns the audio file path.
    public Path getFilePath() {
        return filePath;
    }

}