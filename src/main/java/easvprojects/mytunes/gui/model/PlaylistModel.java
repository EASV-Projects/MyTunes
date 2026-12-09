package easvprojects.mytunes.gui.model;

import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.bll.IPlaylistManager;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Comparator;

/**
 * GUI model for playlists: the list in the sidebar, the playlist that is open,
 * and the songs on it (in playlist order).
 */
public class PlaylistModel {

    private final IPlaylistManager playlistManager;

    private final ObservableList<Playlist> playlists = FXCollections.observableArrayList();
    private final ObjectProperty<Playlist> openPlaylist = new SimpleObjectProperty<>();
    private final ObservableList<Song> songsOnOpenPlaylist = FXCollections.observableArrayList();

    public PlaylistModel(IPlaylistManager playlistManager) {
        this.playlistManager = playlistManager;
    }

    // ------------------------------------------------------------ state

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }

    private static String trimOrEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    public ObservableList<Playlist> getPlaylists() {
        return playlists;
    }

    public ObjectProperty<Playlist> openPlaylistProperty() {
        return openPlaylist;
    }

    // ------------------------------------------------------------ loading / opening

    public Playlist getOpenPlaylist() {
        return openPlaylist.get();
    }

    public ObservableList<Song> getSongsOnOpenPlaylist() {
        return songsOnOpenPlaylist;
    }

    /**
     * Reloads the playlists in the sidebar. If a playlist is open, it is swapped
     * for its freshly loaded copy so its name, song count etc. stay current.
     */
    public void loadPlaylists() throws Exception {
        playlists.setAll(playlistManager.getAllPlaylists());
        Playlist open = getOpenPlaylist();
        if (open != null) {
            Playlist fresh = findById(open.getId());
            if (fresh == null) {
                close();               // it no longer exists
            } else {
                openPlaylist.set(fresh);
            }
        }
    }

    // ------------------------------------------------------------ playlists

    /**
     * Opens a playlist and loads its songs. Passing null closes the open playlist.
     */
    public void open(Playlist playlist) throws Exception {
        if (playlist == null) {
            close();
            return;
        }
        openPlaylist.set(playlist);
        reloadOpenSongs();
    }

    public void close() {
        openPlaylist.set(null);
        songsOnOpenPlaylist.clear();
    }

    /**
     * Creates a playlist and returns it as saved (with its real id).
     */
    public Playlist createPlaylist(String name, String description) throws Exception {
        playlistManager.createPlaylist(trim(name), trimOrEmpty(description));
        loadPlaylists();
        // The newest playlist has the highest id
        return playlists.stream().max(Comparator.comparingInt(Playlist::getId)).orElseThrow();
    }

    // ------------------------------------------------------------ songs on a playlist

    /**
     * Saves a new name and description for a playlist and returns the updated playlist.
     */
    public Playlist updatePlaylist(Playlist playlist, String name, String description) throws Exception {
        playlistManager.updatePlaylist(
                new Playlist(playlist.getId(), trim(name), trimOrEmpty(description), playlist.getSongs()));
        loadPlaylists();               // also refreshes the open playlist if it was this one
        return findById(playlist.getId());
    }

    public void deletePlaylist(Playlist playlist) throws Exception {
        playlistManager.deletePlaylist(playlist);
        if (isOpen(playlist)) {
            close();
        }
        loadPlaylists();
    }

    public void addSong(Playlist playlist, Song song) throws Exception {
        playlistManager.addSongToPlaylist(playlist, song);
        afterSongsChanged(playlist, true);
    }

    public void removeSongAt(Playlist playlist, int position) throws Exception {
        playlistManager.removeSongFromPlaylist(playlist, position);
        afterSongsChanged(playlist, true);
    }

    /**
     * Moves a song to a new position, e.g. after drag and drop.
     */
    public void moveSong(Playlist playlist, int fromPosition, int toPosition) throws Exception {
        playlistManager.moveSong(playlist, fromPosition, toPosition);
        afterSongsChanged(playlist, false);
    }

    // ------------------------------------------------------------ helpers

    public void moveSongUp(Playlist playlist, int position) throws Exception {
        playlistManager.moveSongUp(playlist, position);
        afterSongsChanged(playlist, false);
    }

    public void moveSongDown(Playlist playlist, int position) throws Exception {
        playlistManager.moveSongDown(playlist, position);
        afterSongsChanged(playlist, false);
    }

    /**
     * Refreshes what a song change affects. Adding or removing changes the
     * sidebar (song count / total time); reordering only changes the song list.
     */
    private void afterSongsChanged(Playlist playlist, boolean sidebarChanged) throws Exception {
        if (sidebarChanged) {
            loadPlaylists();
        }
        if (isOpen(playlist)) {
            reloadOpenSongs();
        }
    }

    private void reloadOpenSongs() throws Exception {
        Playlist playlist = getOpenPlaylist();
        if (playlist == null) {
            songsOnOpenPlaylist.clear();
        } else {
            songsOnOpenPlaylist.setAll(playlistManager.getSongsOnPlaylist(playlist));
        }
    }

    private boolean isOpen(Playlist playlist) {
        return playlist != null && getOpenPlaylist() != null && getOpenPlaylist().getId() == playlist.getId();
    }

    private Playlist findById(int id) {
        return playlists.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }
}