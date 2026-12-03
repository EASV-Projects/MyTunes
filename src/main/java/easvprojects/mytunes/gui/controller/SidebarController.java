package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.gui.model.PlaylistModel;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

/**
 * Controller for SidebarView.fxml: the library buttons (songs, artists, albums,
 * genres) and the playlists, including creating, editing and deleting playlists.
 */
public class SidebarController extends BaseController {
    private final PlaylistModel playlistModel;

    @FXML
    private ListView<Playlist> playlistList;

    @FXML
    private void initialize(){
        playlistList.setItems(playlistModel.getPlaylists());
        run("Could not load playlists", () -> playlistModel.loadPlaylists());
        playlistList.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldPlaylist, newPlaylist) ->{

        }
    }

    public SidebarController(PlaylistModel playlistModel){
        this.playlistModel = playlistModel;
    }

}
