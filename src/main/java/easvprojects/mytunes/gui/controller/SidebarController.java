package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.gui.model.PlaylistModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;

/**
 * Controller for SidebarView.fxml: the library buttons (songs, artists, albums,
 * genres) and the playlists, including creating, editing and deleting playlists.
 */
public class SidebarController extends BaseController {
    private final PlaylistModel playlistModel;
    private Navigator navigator;

    @FXML
    private ListView<Playlist> playlistList;
    @FXML
    private VBox root;
    @FXML
    private ToggleButton navSongs;
    @FXML
    private ToggleButton navArtists;
    @FXML
    private ToggleButton navAlbums;
    @FXML
    private ToggleButton navGenres;
    @FXML
    private Button newPlaylistButton;

    public SidebarController(PlaylistModel playlistModel){
        this.playlistModel = playlistModel;
    }
    public void setNavigator(Navigator navigator){
        this.navigator = navigator;
    }

    public void initialize(){
        playlistList.setItems(playlistModel.getPlaylists());
        run("Could not load playlists", () -> playlistModel.loadPlaylists());
    }

    @Override
    protected Node rootNode(){
        return root;
    }

    public void onShowSongs(ActionEvent actionEvent) {
        navigator.showAllSongs();
    }

    public void onShowArtists(ActionEvent actionEvent) {
        navigator.showBrowse(BrowseKind.ARTISTS);
    }

    public void onShowAlbums(ActionEvent actionEvent) {
        navigator.showBrowse(BrowseKind.ALBUMS);
    }

    public void onShowGenres(ActionEvent actionEvent) {
        navigator.showBrowse(BrowseKind.GENRES);
    }

    public void onNewPlaylist(ActionEvent actionEvent) {
        navigator.createPlaylist();
    }
}
