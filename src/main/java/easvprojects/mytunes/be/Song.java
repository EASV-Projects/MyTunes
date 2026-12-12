package easvprojects.mytunes.be;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/**
 * Represents a song and stores all its information.
 */
public class Song {
    private final int id;
    private final String name;
    private final Artist artist;
    private final Album album;
    private final List<Genre> genres;
    private final Duration length;
    private final Path filePath;

    /**
     * Creates a song with all its information.
     *
     * @param id       the song id
     * @param name     the song name
     * @param artist   the artist who performs the song
     * @param album    the album the song belongs to
     * @param genres   the genres associated with the song
     * @param length   the length of the song
     * @param filePath the path to the audio file
     */
    public Song(int id, String name, Artist artist, Album album, List<Genre> genres, Duration length, Path filePath) {
        this.id = id;
        this.name = name;
        this.artist = artist;
        this.album = album;
        this.genres = genres;
        this.length = length;
        this.filePath = filePath;
    }

    /**
     * Returns the song's ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the song's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the artist.
     */
    public Artist getArtist() {
        return artist;
    }

    /**
     * Returns the album.
     */
    public Album getAlbum() {
        return album;
    }

    /**
     * Returns the song's genres.
     */
    public List<Genre> getGenres() {
        return genres;
    }

    /**
     * Returns the song's duration.
     */
    public Duration getLength() {
        return length;
    }

    /**
     * Returns the audio file path.
     */
    public Path getFilePath() {
        return filePath;
    }

}