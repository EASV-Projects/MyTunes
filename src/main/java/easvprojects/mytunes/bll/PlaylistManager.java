package easvprojects.mytunes.bll;

import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.dal.IDBConnector;
import easvprojects.mytunes.dal.IPlaylistDAO;
import easvprojects.mytunes.dal.db.PlaylistDAO;

import java.util.ArrayList;
import java.util.List;

public class PlaylistManager {

    private final IPlaylistDAO playlistDAO;

    /**
     * Creates a manager and a PlaylistDAO with the given database connector.
     */
    public PlaylistManager(IDBConnector db) {
        this.playlistDAO = new PlaylistDAO(db);
    }

    // Creates a manager with the given DAO.
    public PlaylistManager(IPlaylistDAO playlistDAO) {
        this.playlistDAO = playlistDAO;
    }

    /**
     * Checks that the name is not empty and saves a new, empty playlist.
     * Removes spaces from the start and end of the name and description.
     * Uses an empty description if none is given.
     */
    public void createPlaylist(String name, String description) throws Exception {
        String validName = Validation.requireText(name, "Playlist name");
        String validDescription = description == null ? "" : description.trim();
        playlistDAO.insertPlaylist(new Playlist(0, validName, validDescription, new ArrayList<>()));
    }

    /**
     * Checks that the playlist and song are not null.
     * Adds the song to the end of the playlist.
     */
    public void addSongToPlaylist(Playlist playlist, Song song) throws Exception {
        Validation.requireNonNull(playlist, "Playlist");
        Validation.requireNonNull(song, "Song");
        playlistDAO.addSongToPlaylist(playlist, song);
    }

    /**
     * Returns every playlist.
     */
    public List<Playlist> getAllPlaylists() throws Exception {
        return playlistDAO.getPlaylists();
    }

    /**
     * Returns the playlists whose name contains {@code query}.
     * A blank query returns every playlist.
     */
    public List<Playlist> searchPlaylists(String query) throws Exception {
        if (Validation.isBlank(query)) {
            return getAllPlaylists();
        }
        return playlistDAO.getPlaylistByName(query.trim());
    }

    /**
     * Returns the playlists that contain at least one song of the given genre.
     */
    public List<Playlist> getPlaylistsByGenre(Genre genre) throws Exception {
        Validation.requireNonNull(genre, "Genre");
        return playlistDAO.getPlaylistsByGenre(genre);
    }

    /**
     * Returns the playlists that contain the given song.
     */
    public List<Playlist> getPlaylistsBySong(Song song) throws Exception {
        Validation.requireNonNull(song, "Song");
        return playlistDAO.getPlaylistsBySong(song);
    }

    /**
     * Returns the songs on a playlist in playlist order.
     */
    public List<Song> getSongsOnPlaylist(Playlist playlist) throws Exception {
        Validation.requireNonNull(playlist, "Playlist");
        return playlistDAO.getSongsOnPlaylist(playlist);
    }

    /**
     * Saves changes to an existing playlist's name and description.
     * The songs on it are not changed.
     */
    public void updatePlaylist(Playlist playlist) throws Exception {
        Validation.requireNonNull(playlist, "Playlist");
        Validation.requireText(playlist.getName(), "Playlist name");
        playlistDAO.updatePlaylist(playlist);
    }

    /**
     * Moves the entry at {@code fromPosition} to {@code toPosition}.
     * Moving an entry to where it already is does nothing.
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
     */
    public void deletePlaylist(Playlist playlist) throws Exception {
        Validation.requireNonNull(playlist, "Playlist");
        playlistDAO.deletePlaylist(playlist.getId());
    }
}
