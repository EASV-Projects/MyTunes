package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.gui.dialog.PlaylistDialog;
import easvprojects.mytunes.gui.model.PlaylistModel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/**
 * Controller for SidebarView.fxml: the library buttons (songs, artists, albums,
 * genres) and the playlists, including creating, editing and deleting playlists.
 */
public class SidebarController extends BaseController {

    private final PlaylistModel playlists;
    private Navigator navigator;

    // Stops navigation while changing the highlight.
    private boolean highlighting;

    @FXML
    private VBox root;
    @FXML
    private ToggleGroup navGroup;
    @FXML
    private ToggleButton navSongs;
    @FXML
    private ToggleButton navArtists;
    @FXML
    private ToggleButton navAlbums;
    @FXML
    private ToggleButton navGenres;
    @FXML
    private ListView<Playlist> playlistList;

    public SidebarController(PlaylistModel playlists) {
        this.playlists = playlists;
    }

    /**
     * Called by MainController once all views are loaded.
     *
     * @param navigator the object used to switch pages
     */
    void init(Navigator navigator) {
        this.navigator = navigator;
    }
    /**
     * Sets up the playlist list.
     */
    @FXML
    private void initialize() {
        playlistList.setItems(playlists.getPlaylists());
        playlistList.setPlaceholder(new Label("No playlists yet"));
        playlistList.setCellFactory(list -> new PlaylistCell());
        playlistList.getSelectionModel().selectedItemProperty().addListener((obs, oldPlaylist, playlist) -> {
            if (playlist != null && !highlighting) {
                navigator.showPlaylist(playlist);
            }
        });
    }

    /**
     * Returns the sidebar root.
     *
     * @return the sidebar root node
     */
    @Override
    protected Node rootNode() {
        return root;
    }


    // ================================================================ navigation buttons

    @FXML
    private void onShowSongs() {
        navigator.showAllSongs();
    }

    @FXML
    private void onShowArtists() {
        navigator.showBrowse(BrowseKind.ARTISTS);
    }

    @FXML
    private void onShowAlbums() {
        navigator.showBrowse(BrowseKind.ALBUMS);
    }

    @FXML
    private void onShowGenres() {
        navigator.showBrowse(BrowseKind.GENRES);
    }

    @FXML
    private void onNewPlaylist() {
        createPlaylist();
    }

    // ================================================================ highlighting (called by MainController)
    void highlightSongs() {
        highlight(navSongs, null);
    }

    void highlightBrowse(BrowseKind kind) {
        highlight(switch (kind) {
            case ARTISTS -> navArtists;
            case ALBUMS -> navAlbums;
            case GENRES -> navGenres;
        }, null);
    }

    void highlightPlaylist(Playlist playlist) {
        highlight(null, playlist);
    }

    /**
     * Nothing in the sidebar is highlighted, e.g. for search results or an artist page.
     */
    void clearHighlight() {
        highlight(null, null);
    }

    private void highlight(ToggleButton navButton, Playlist playlist) {
        highlighting = true;
        try {
            if (navButton == null) {
                navGroup.selectToggle(null);
            } else {
                navButton.setSelected(true);   // also keeps it selected when clicked again
            }
            if (playlist == null) {
                playlistList.getSelectionModel().clearSelection();
            } else {
                playlists.getPlaylists().stream()
                        .filter(p -> p.getId() == playlist.getId())
                        .findFirst()
                        .ifPresent(p -> playlistList.getSelectionModel().select(p));
            }
        } finally {
            highlighting = false;
        }
    }

    // ================================================================ playlists

    /**
     * Asks for a new playlist and opens it. Returns the new playlist, or null if cancelled.
     *
     * @return the created playlist, or null if the dialog was not saved
     */
    Playlist createPlaylist() {
        Playlist[] created = new Playlist[1];
        boolean saved = new PlaylistDialog(window(), null,
                form -> created[0] = playlists.createPlaylist(form.name(), form.description())).showAndSave();
        if (!saved) {
            return null;
        }
        navigator.showPlaylist(created[0]);
        return created[0];
    }

    void editPlaylist(Playlist playlist) {
        boolean wasOpen = navigator.isShowing(playlist);
        Playlist[] updated = new Playlist[1];
        boolean saved = new PlaylistDialog(window(), playlist,
                form -> updated[0] = playlists.updatePlaylist(playlist, form.name(), form.description())).showAndSave();
        if (saved && updated[0] != null && wasOpen) {
            navigator.showPlaylist(updated[0]);   // show the new name
        }
    }

    void deletePlaylist(Playlist playlist) {
        if (confirmDelete(playlist.getName(), "The songs on it are not deleted.")) {
            boolean wasOpen = navigator.isShowing(playlist);
            run("Could not delete the playlist", () -> playlists.deletePlaylist(playlist));
            if (wasOpen) {
                navigator.showAllSongs();
            }
        }
    }

    /**
     * A playlist in the sidebar, with a right-click menu.
     */
    private class PlaylistCell extends ListCell<Playlist> {
        private final ContextMenu menu = new ContextMenu();

        /**
         * Adds edit and delete actions.
         */
        PlaylistCell() {
            MenuItem edit = new MenuItem("Edit…");
            edit.setOnAction(e -> editPlaylist(getItem()));
            MenuItem delete = new MenuItem("Delete");
            delete.getStyleClass().add("danger");
            delete.setOnAction(e -> deletePlaylist(getItem()));
            menu.getItems().addAll(edit, delete);
        }
        /**
         * Updates the name and menu when this cell is reused.
         *
         * @param playlist the playlist to show in this cell
         * @param empty true if the cell is empty
         */
        @Override
        protected void updateItem(Playlist playlist, boolean empty) {
            super.updateItem(playlist, empty);
            setText(empty || playlist == null ? null : playlist.getName().toUpperCase());
            setContextMenu(empty ? null : menu);
        }
    }
}
