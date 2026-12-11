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
     *
     * @param playlist the playlist to save
     * @throws Exception if the playlist could not be saved
      */

    void insertPlaylist(Playlist playlist) throws Exception;

    /**
     * Adds a song to the end of a playlist.
     * The same song can be added more than once.
     *
     * @param playlist the playlist to add to
     * @param song the song to add
     * @throws Exception if the song could not be added
      */
    void addSongToPlaylist(Playlist playlist, Song song) throws Exception;

    /**
     * Returns all playlists from the database.
     * Returns an empty list if there are no playlists.
     * 
     * @return all playlists, or an empty list if there are none
     * @throws Exception if the playlists could not be read
      */
    List<Playlist> getPlaylists() throws Exception;

    /**
     * Returns playlists whose names contain the given text.
     * Returns an empty list if no playlists match.
     *
     * @param name the text to find in playlist names
     * @return matching playlists, or an empty list if none match
     * @throws Exception if the playlists could not be read
     */
    List<Playlist> getPlaylistByName(String name) throws Exception;

    /**
     * Returns playlists with at least one song of the given genre.
     * Returns an empty list if no playlists match.
     *
     * @param genre the genre to look for
     * @return matching playlists, or an empty list if none match
     * @throws Exception if the playlists could not be read
     */
    List<Playlist> getPlaylistsByGenre(Genre genre) throws Exception;

    /**
     * Returns all playlists that contain the given song.
     * Returns an empty list if no playlists contain it.
     *
     * @param song the song to look for
     * @return matching playlists, or an empty list if none contain the song
     * @throws Exception if the playlists could not be read
     */
    List<Playlist> getPlaylistsBySong(Song song) throws Exception;

    /**
     * Returns the songs in the given playlist in playlist order.
     * Includes a song each time it was added.
     * Returns an empty list if the playlist has no songs.
     *
     * @param playlist the playlist to read
     * @return its songs, or an empty list if the playlist is empty
     * @throws Exception if the songs could not be read
     */
    List<Song> getSongsOnPlaylist(Playlist playlist) throws Exception;


    /**
     * Saves changes to an existing playlist's name and description,
     * matched by its id. The songs on it are not changed.
     *
     * @param playlist the playlist with the new name and description
     * @throws Exception if the playlist could not be updated
     */
    void updatePlaylist(Playlist playlist) throws Exception;


    /**
     * Removes the entry at the given position from a playlist.
     * The songs after it move up one place. The song itself is not deleted.
     *
     * @param playlist the playlist to remove from
     * @param position the entry position, starting at 0
     * @throws Exception if the entry could not be removed
     */
    void removeSongFromPlaylist(Playlist playlist, int position) throws Exception;

    /**
     * Moves a song from one position to another.
     * The songs in between shift one place to fill the gap.
     *
     * @param playlist the playlist to change
     * @param fromPosition the current position, starting at 0
     * @param toPosition the new position, starting at 0
     * @throws Exception if the entry could not be moved
     */
    void moveSong(Playlist playlist, int fromPosition, int toPosition) throws Exception;

    /**
     *
     * Delete the playlist by id from database.
     * Does not delete songs from the library.
     *
     * @param id the id of the playlist to delete
     * @throws Exception if the playlist could not be deleted
     */
    void deletePlaylist(int id) throws Exception;

}
