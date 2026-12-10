package easvprojects.mytunes.dal;

import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.be.Song;

import java.util.List;

/**
 * Lists the actions we can do with playlists in the database.
 * Songs have an order in each playlist.
 * The same song can be in a playlist more than once.
 * A position tells us where a song is in the list.
 */
public interface IPlaylistDAO {

    /**
     * Saves a new, empty playlist in the database.
     * The database creates the id, so the given playlist's id is not used.
     */

    void insertPlaylist(Playlist playlist) throws Exception;

    /**
     * Adds a song to the end of a playlist.
     * The same song can be added more than once.
     */
    void addSongToPlaylist(Playlist playlist, Song song) throws Exception;

    /**
     * Returns all playlists from the database.
     * Returns an empty list if there are no playlists.
     */
    List<Playlist> getPlaylists() throws Exception;

    /**
     * Returns playlists whose names contain the given text.
     * Returns an empty list if no playlists match.
     */
    List<Playlist> getPlaylistByName(String name) throws Exception;

    /**
     * Returns playlists with at least one song of the given genre.
     * Returns an empty list if no playlists match.
     */
    List<Playlist> getPlaylistsByGenre(Genre genre) throws Exception;

    /**
     * Returns all playlists that contain the given song.
     * Returns an empty list if no playlists contain it.
     */
    List<Playlist> getPlaylistsBySong(Song song) throws Exception;

    /**
     * Returns the songs in the given playlist in playlist order.
     * Includes a song each time it was added.
     * Returns an empty list if the playlist has no songs.
     */
    List<Song> getSongsOnPlaylist(Playlist playlist) throws Exception;


    /**
     * Saves changes to an existing playlist's name and description,
     * matched by its id. The songs on it are not changed.
     */
    void updatePlaylist(Playlist playlist) throws Exception;


    /**
     * Removes the entry at the given position from a playlist.
     * The songs after it move up one place. The song itself is not deleted.
     */
    void removeSongFromPlaylist(Playlist playlist, int position) throws Exception;

    /**
     * Moves a song from one position to another.
     * The songs in between shift one place to fill the gap.
     */
    void moveSong(Playlist playlist, int fromPosition, int toPosition) throws Exception;

    /**
     *
     * Delete the playlist by id from database.
     * Does not delete songs from the library.
     */
    void deletePlaylist(int id) throws Exception;

}
