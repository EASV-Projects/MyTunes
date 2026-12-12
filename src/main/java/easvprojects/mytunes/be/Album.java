package easvprojects.mytunes.be;

import java.util.List;

/**
 * Represents an album and stores its information: id, name, genres and songs.
 */
public class Album {
    private final int id;
    private final String name;
    private final List<Genre> genres;
    private final List<Song> songs;

    /**
     * Creates an album with all its information.
     *
     * @param id    the album id
     * @param name  the album name
     * @param genre the genres of the album
     * @param songs the songs on the album
     */
    public Album(int id, String name, List<Genre> genre, List<Song> songs) {
        this.id = id;
        this.name = name;
        this.genres = genre;
        this.songs = songs;
    }

    /**
     * Returns the album's ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the album's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the album's genres.
     */
    public List<Genre> getGenres() {
        return genres;
    }

    /**
     * Returns the songs on the album.
     */
    public List<Song> getSongs() {
        return songs;
    }

}