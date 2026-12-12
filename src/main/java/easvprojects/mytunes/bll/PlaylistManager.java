package easvprojects.mytunes.bll;

import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.dal.IDBConnector;
import easvprojects.mytunes.dal.IPlaylistDAO;
import easvprojects.mytunes.dal.db.PlaylistDAO;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks playlist data and uses the DAO to read and save playlists.
 */
public class PlaylistManager {

    private final IPlaylistDAO playlistDAO;

    /**
     * Creates a manager and a PlaylistDAO with the given database connector.
     *
     * @param db the database connector
     */
    public PlaylistManager(IDBConnector db) {
        this.playlistDAO = new PlaylistDAO(db);
    }

    /**
     * Creates a manager with the given DAO.
     *
     * @param playlistDAO the DAO used for playlist data
     */
    public PlaylistManager(IPlaylistDAO playlistDAO) {
        this.playlistDAO = playlistDAO;
    }

    /**
     * Checks that the name is not empty and saves a new, empty playlist.
     * Removes spaces from the start and end of the name and description.
     * Uses an empty description if none is given.
     *
     * @param name the playlist name
     * @param description the playlist description, or null for empty text
     * @throws IllegalArgumentException if the name is null or blank
     * @throws Exception if the playlist could not be saved
     */
    public void createPlaylist(String name, String description) throws Exception {
        String validName = Validation.requireText(name, "Playlist name");
        String validDescription = description == null ? "" : description.trim();
        playlistDAO.insertPlaylist(new Playlist(0, validName, validDescription, new ArrayList<>()));
    }

    /**
     * Checks that the playlist and song are not null.
     * Adds the song to the end of the playlist.
     *
     * @param playlist the playlist to add to
     * @param song the song to add
     * @throws IllegalArgumentException if the playlist or song is null
     * @throws Exception if the song could not be added
     */
    public void addSongToPlaylist(Playlist playlist, Song song) throws Exception {
        Validation.requireNonNull(playlist, "Playlist");
        Validation.requireNonNull(song, "Song");
        playlistDAO.addSongToPlaylist(playlist, song);
    }

    /**
     * Returns every playlist.
     *
     * @return all playlists, or an empty list if there are none
     * @throws Exception if the playlists could not be read
     */
    public List<Playlist> getAllPlaylists() throws Exception {
        return playlistDAO.getPlaylists();
    }

    /**
     * Returns the playlists whose name contains {@code query}.
     * A blank query returns every playlist.
     *
     * @param query the text to find in playlist names
     * @return matching playlists, or all playlists if the query is blank
     * @throws Exception if the playlists could not be read
     */
    public List<Playlist> searchPlaylists(String query) throws Exception {
        if (Validation.isBlank(query)) {
            return getAllPlaylists();
        }
        return playlistDAO.getPlaylistByName(query.trim());
    }

    /**
     * Returns the playlists that contain at least one song of the given genre.
     *
     * @param genre the genre to look for
     * @return matching playlists, or an empty list if none match
     * @throws IllegalArgumentException if the genre is null
     * @throws Exception if the playlists could not be read
     */
    public List<Playlist> getPlaylistsByGenre(Genre genre) throws Exception {
        Validation.requireNonNull(genre, "Genre");
        return playlistDAO.getPlaylistsByGenre(genre);
    }

    /**
     * Returns the playlists that contain the given song.
     *
     * @param song the song to look for
     * @return playlists containing the song, or an empty list if none match
     * @throws IllegalArgumentException if the song is null
     * @throws Exception if the playlists could not be read
     */
    public List<Playlist> getPlaylistsBySong(Song song) throws Exception {
        Validation.requireNonNull(song, "Song");
        return playlistDAO.getPlaylistsBySong(song);
    }

    /**
     * Returns the songs on a playlist in playlist order.
     *
     * @param playlist the playlist to read
     * @return its songs in order, or an empty list if it is empty
     * @throws IllegalArgumentException if the playlist is null
     * @throws Exception if the songs could not be read
     */
    public List<Song> getSongsOnPlaylist(Playlist playlist) throws Exception {
        Validation.requireNonNull(playlist, "Playlist");
        return playlistDAO.getSongsOnPlaylist(playlist);
    }

    /**
     * Saves changes to an existing playlist's name and description.
     * The songs on it are not changed.
     *
     * @param playlist the playlist with its new name and description
     * @throws IllegalArgumentException if the playlist is null or its name is null or blank
     * @throws Exception if the playlist could not be updated
     */
    public void updatePlaylist(Playlist playlist) throws Exception {
        Validation.requireNonNull(playlist, "Playlist");
        Validation.requireText(playlist.getName(), "Playlist name");
        playlistDAO.updatePlaylist(playlist);
    }

    /**
     * Moves the entry at {@code fromPosition} to {@code toPosition}.
     * Moving an entry to where it already is does nothing.
     *
     * @param playlist the playlist to change
     * @param fromPosition the current position, starting at 0
     * @param toPosition the new position, starting at 0
     * @throws IllegalArgumentException if the playlist is null or either position is invalid
     * @throws Exception if the songs could not be read or moved
     */
    public void moveSong(Playlist playlist, int fromPosition, int toPosition) throws Exception {
        Validation.requireNonNull(playlist, "Playlist");
        int playlistSize = getSongsOnPlaylist(playlist).size();
        Validation.requireValidPosition(fromPosition, playlistSize);
        Validation.requireValidPosition(toPosition, playlistSize);
        if (fromPosition == toPosition) {
            return;
        }
        playlistDAO.moveSong(playlist, fromPosition, toPosition);
    }

    /**
     * Moves the entry at {@code position} one place towards the start.
     * Does nothing if it is already first.
     *
     * @param playlist the playlist to change
     * @param position the current position, starting at 0
     * @throws IllegalArgumentException if position is not 0 and the playlist is null or the move positions are invalid
     * @throws Exception if the songs could not be read or moved
     */
    public void moveSongUp(Playlist playlist, int position) throws Exception {
        if (position == 0) {
            return;
        }
        this.moveSong(playlist, position, position - 1);
    }

    /**
     * Moves the entry at {@code position} one place towards the end.
     * Does nothing if it is already last.
     *
     * @param playlist the playlist to change
     * @param position the current position, starting at 0
     * @throws IllegalArgumentException if the playlist is null or the position is invalid
     * @throws Exception if the songs could not be read or moved
     */
    public void moveSongDown(Playlist playlist, int position) throws Exception {
        int playlistSize = getSongsOnPlaylist(playlist).size();
        Validation.requireValidPosition(position, playlistSize);
        if (position + 1 == playlistSize) {
            return;
        }
        this.moveSong(playlist, position, position + 1);
    }

    /**
     * Removes the entry at {@code position} from a playlist.
     * The song itself is not deleted.
     *
     * @param playlist the playlist to remove from
     * @param position the entry position, starting at 0
     * @throws IllegalArgumentException if the playlist is null or the position is invalid
     * @throws Exception if the songs could not be read or the entry could not be removed
     */

    public void removeSongFromPlaylist(Playlist playlist, int position) throws Exception {
        Validation.requireNonNull(playlist, "Playlist");
        Validation.requireValidPosition(position, playlistDAO.getSongsOnPlaylist(playlist).size());
        playlistDAO.removeSongFromPlaylist(playlist, position);
    }

    /**
     * Checks that the playlist is not null.
     * Uses its id to delete it through the DAO.
     * Keeps its songs in the library.
     *
     * @param playlist the playlist to delete
     * @throws IllegalArgumentException if the playlist is null
     * @throws Exception if the playlist could not be deleted
     */
    public void deletePlaylist(Playlist playlist) throws Exception {
        Validation.requireNonNull(playlist, "Playlist");
        playlistDAO.deletePlaylist(playlist.getId());
    }
}
