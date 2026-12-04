package easvprojects.mytunes.gui.model;

import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.bll.PlaylistManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


/**
 * GUI model for playlists: the list in the sidebar, the playlist that is open,
 * and the songs on it (in playlist order).
 */
public class PlaylistModel {
    private final ObservableList<Playlist> allPlaylists = FXCollections.observableArrayList();
    private final ObservableList<Song> playlistSongs = FXCollections.observableArrayList();
    private final PlaylistManager playlistManager;
    private Playlist currentPlaylist;

    public PlaylistModel(PlaylistManager playlistManager){
        this.playlistManager = playlistManager;
    }


    public ObservableList<Playlist> getPlaylists(){
        return allPlaylists;
    }

    public ObservableList<Song>  getCurrentSongs(){
        return this.playlistSongs;
    }

    public void loadPlaylists() throws Exception{
        allPlaylists.setAll(playlistManager.getAllPlaylists());
    }

    public void setCurrentPlaylist(Playlist playlist) throws Exception{
        this.currentPlaylist = playlist;
        playlistSongs.setAll(playlistManager.getSongsOnPlaylist(playlist));
    }

    public void createPlaylist(String name, String description) throws Exception{
        playlistManager.createPlaylist(name,description);
        loadPlaylists();
    }

    public void updatePlaylistName(Playlist playlist, String newName, String newDescription) throws Exception{
        Playlist updatedPlaylist = new Playlist(playlist.getId(), newName, newDescription, playlist.getSongs());
        playlistManager.updatePlaylist(updatedPlaylist);
        loadPlaylists();
    }

    private void refreshSongsIfCurrentPlaylist(Playlist playlist) throws Exception {
        if (currentPlaylist != null && currentPlaylist.getId() == playlist.getId()) {
            playlistSongs.setAll(playlistManager.getSongsOnPlaylist(playlist));
        }
    }

    public void deletePlaylist(Playlist playlist) throws Exception{
        playlistManager.deletePlaylist(playlist);
        loadPlaylists();
        if (currentPlaylist != null && currentPlaylist.getId() == playlist.getId()){
            currentPlaylist = null;
            playlistSongs.clear();
        }
    }
    public void addSong(Song song, Playlist playlist) throws Exception{
        playlistManager.addSongToPlaylist(playlist, song);
        loadPlaylists();
        refreshSongsIfCurrentPlaylist(playlist);
        }

    public void removeSongFromPlaylist(Playlist playlist, int position) throws Exception{
        playlistManager.removeSongFromPlaylist(playlist, position);
        loadPlaylists();
        refreshSongsIfCurrentPlaylist(playlist);
    }

    public void moveSong(Playlist playlist, int fromPosition, int toPosition) throws Exception{
        playlistManager.moveSong(playlist, fromPosition, toPosition);
        refreshSongsIfCurrentPlaylist(playlist);
    }

    public void moveSongUp(Playlist playlist, int position) throws Exception{
        playlistManager.moveSongUp(playlist, position);
        refreshSongsIfCurrentPlaylist(playlist);
    }

    public void moveSongDown(Playlist playlist, int position) throws Exception{
        playlistManager.moveSongDown(playlist, position);
        refreshSongsIfCurrentPlaylist(playlist);
    }

}
