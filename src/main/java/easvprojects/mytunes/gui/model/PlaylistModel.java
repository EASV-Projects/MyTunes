package easvprojects.mytunes.gui.model;

import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.bll.PlaylistManager;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Comparator;

/**
 * Hold playlists for the sidebar and songs for the open playlist.
 * Use the manager to read and save playlist data.
 */
public class PlaylistModel {

    private final PlaylistManager playlistManager;

    private final ObservableList<Playlist> playlists = FXCollections.observableArrayList();
    private final ObjectProperty<Playlist> openPlaylist = new SimpleObjectProperty<>();
    private final ObservableList<Song> songsOnOpenPlaylist = FXCollections.observableArrayList();

    // Create the model with the given playlist manager.
    public PlaylistModel(PlaylistManager playlistManager) {
        this.playlistManager = playlistManager;
    }

    // Remove spaces at the start and end. Keeps null if no text is given.
    private static String trim(String s) {
        return s == null ? null : s.trim();
    }

    // Remove spaces at the start and end. Uses empty text instead of null.
    private static String trimOrEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    public ObservableList<Playlist> getPlaylists() {
        return playlists;
    }

    public ObjectProperty<Playlist> openPlaylistProperty() {
        return openPlaylist;
    }

    public Playlist getOpenPlaylist() {
        return openPlaylist.get();
    }

    public ObservableList<Song> getSongsOnOpenPlaylist() {
        return songsOnOpenPlaylist;
    }

    /**
     * Reload playlists for the sidebar and updates the open playlist data.
     * Closes the open playlist if it is no longer in the list.
     */
    public void loadPlaylists() throws Exception {
        playlists.setAll(playlistManager.getAllPlaylists());
        Playlist open = getOpenPlaylist();
        if (open != null) {
            Playlist fresh = findById(open.getId());
            if (fresh == null) {
                close();
            } else {
                openPlaylist.set(fresh);
            }
        }
    }

    /**
     * Open the given playlist and load songs.
     * Close the current playlist if the given playlist is null.
     */
    public void open(Playlist playlist) throws Exception {
        if (playlist == null) {
            close();
            return;
        }
        openPlaylist.set(playlist);
        reloadOpenSongs();
    }

    // Clear the open playlist and songs.
    public void close() {
        openPlaylist.set(null);
        songsOnOpenPlaylist.clear();
    }

    /**
     * Create a playlist, reload the list and return the one with the highest id.
     */
    public Playlist createPlaylist(String name, String description) throws Exception {
        playlistManager.createPlaylist(trim(name), trimOrEmpty(description));
        loadPlaylists();
        // Picks the highest id as the new playlist.
        return playlists.stream().max(Comparator.comparingInt(Playlist::getId)).orElseThrow();
    }

    /**
     * Save the new name and description with the same playlist id.
     * Reload the list and return the updated playlist.
     */
    public Playlist updatePlaylist(Playlist playlist, String name, String description) throws Exception {
        playlistManager.updatePlaylist(
                new Playlist(playlist.getId(), trim(name), trimOrEmpty(description), playlist.getSongs()));
        loadPlaylists();
        return findById(playlist.getId());
    }

    // Delete the playlist through the manager and reload the list.
    // Also close it if it was open.
    public void deletePlaylist(Playlist playlist) throws Exception {
        playlistManager.deletePlaylist(playlist);
        if (isOpen(playlist)) {
            close();
        }
        loadPlaylists();
    }

    // Add a song and refresh the sidebar and open song list.
    public void addSong(Playlist playlist, Song song) throws Exception {
        playlistManager.addSongToPlaylist(playlist, song);
        afterSongsChanged(playlist, true);
    }

    // Remove the song at the given position and refresh the shown data.
    public void removeSongAt(Playlist playlist, int position) throws Exception {
        playlistManager.removeSongFromPlaylist(playlist, position);
        afterSongsChanged(playlist, true);
    }

    /**
     * Move a song to a new position and reload the open song list.
     */
    public void moveSong(Playlist playlist, int fromPosition, int toPosition) throws Exception {
        playlistManager.moveSong(playlist, fromPosition, toPosition);
        afterSongsChanged(playlist, false);
    }

    // Move a song one place towards the start and reload the open song list.
    public void moveSongUp(Playlist playlist, int position) throws Exception {
        playlistManager.moveSongUp(playlist, position);
        afterSongsChanged(playlist, false);
    }

    // Move a song one place towards the end and reload the open song list.
    public void moveSongDown(Playlist playlist, int position) throws Exception {
        playlistManager.moveSongDown(playlist, position);
        afterSongsChanged(playlist, false);
    }

    /**
     * Reloads the sidebar when songs are added or removed.
     * Also reload the songs if this playlist is open.
     * Moving songs only needs to reload the song list.
     */
    private void afterSongsChanged(Playlist playlist, boolean sidebarChanged) throws Exception {
        if (sidebarChanged) {
            loadPlaylists();
        }
        if (isOpen(playlist)) {
            reloadOpenSongs();
        }
    }

    // Reload songs for the open playlist, or clear the list if none is open.
    private void reloadOpenSongs() throws Exception {
        Playlist playlist = getOpenPlaylist();
        if (playlist == null) {
            songsOnOpenPlaylist.clear();
        } else {
            songsOnOpenPlaylist.setAll(playlistManager.getSongsOnPlaylist(playlist));
        }
    }

    // Check the playlist id to see if this playlist is open.
    private boolean isOpen(Playlist playlist) {
        return playlist != null && getOpenPlaylist() != null && getOpenPlaylist().getId() == playlist.getId();
    }

    // Find a playlist in the loaded list by id. Return null if it is not found.
    private Playlist findById(int id) {
        return playlists.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }
}