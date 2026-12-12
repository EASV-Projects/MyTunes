package easvprojects.mytunes.be;

import java.util.ArrayList;
import java.util.List;

/**
 * This class holds its id, name, description and list of songs.
 */
public class Playlist {
    private final int id;
    private final String name;
    private final String description;
    private List<Song> songs = new ArrayList<>();

    /**
     * Makes a playlist with the data we give it.
     * Saves the id, name, description and song list in this object.
     * @param id the playlist id
     * @param name the playlist name
     * @param description the playlist description
     * @param songs the list of songs in playlist order
     */
    public Playlist(int id, String name, String description, List<Song> songs) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.songs = songs;
    }

    /**
     * Returns the playlist's ID.
     */
    public int getId() {
        return this.id;
    }

    /**
     * Returns the playlist's name.
     */
    public String getName() {
        return this.name;
    }

    /**
     * Returns the playlist's description.
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * Returns the songs in the playlist, in playlist order.
     */
    public List<Song> getSongs() {
        return this.songs;
    }

}
