package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.gui.control.SearchPopup;
import easvprojects.mytunes.gui.model.LibraryModel;
import easvprojects.mytunes.gui.model.PlayerModel;
import easvprojects.mytunes.gui.model.PlaylistModel;
import easvprojects.mytunes.gui.model.SearchModel;
import easvprojects.mytunes.gui.util.Alerts;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Controller for MainView.fxml, the main window.
 * <p>
 * The window is made of four parts, each with its own view and controller
 * (sidebar, song list, browse page, player bar). This controller connects them:
 * it decides which page is on screen, keeps the sidebar highlight in sync,
 * and owns the search popup and the keyboard shortcuts.
 * <p>
 * The parts only talk to each other through the {@link Navigator} interface,
 * which this class implements.
 */
public class MainController extends BaseController implements Navigator {

    private final LibraryModel library;
    private final PlaylistModel playlists;
    private final SearchModel search;
    private final PlayerModel player;

    @FXML private StackPane root;
    @FXML private BorderPane appLayout;

    // The included views (fx:include fx:id="songList") ...
    @FXML private Node songList;
    @FXML private Node browse;
    // ... and their controllers, injected by FXMLLoader as fx:id + "Controller"
    @FXML private SidebarController sidebarController;
    @FXML private SongListController songListController;
    @FXML private BrowseController browseController;
    @FXML private PlayerBarController playerBarController;

    private SearchPopup searchPopup;

    public MainController(LibraryModel library, PlaylistModel playlists, SearchModel search, PlayerModel player) {
        this.library = Objects.requireNonNull(library);
        this.playlists = Objects.requireNonNull(playlists);
        this.search = Objects.requireNonNull(search);
        this.player = Objects.requireNonNull(player);
    }

    @Override
    protected Node rootNode() {
        return root;
    }

    @FXML
    private void initialize() {
        // The included controllers are created before this runs; give them a way to reach the others
        sidebarController.init(this);
        songListController.init(this);
        browseController.init(this);
        playerBarController.init(this);

        setUpSearchPopup();
        setUpShortcuts();

        run("Could not load your library", () -> {
            library.loadCatalog();
            playlists.loadPlaylists();
        });
        showAllSongs();
    }

    // ================================================================ search popup and shortcuts

    private void setUpSearchPopup() {
        List<SearchPopup.QuickAction> quickActions = List.of(
                new SearchPopup.QuickAction("Add song", "add", "Ctrl N", this::addSong),
                new SearchPopup.QuickAction("New playlist", "playlist", "Ctrl Shift N", this::createPlaylist),
                new SearchPopup.QuickAction("Play / pause", "play", "Ctrl P", playerBarController::playPause),
                new SearchPopup.QuickAction("Browse artists", "artist", null, () -> showBrowse(BrowseKind.ARTISTS)),
                new SearchPopup.QuickAction("Browse albums", "album", null, () -> showBrowse(BrowseKind.ALBUMS)),
                new SearchPopup.QuickAction("Browse genres", "genre", null, () -> showBrowse(BrowseKind.GENRES)));

        searchPopup = new SearchPopup(search, appLayout, new SearchPopup.Listener() {
            @Override
            public void playSong(List<Song> songs, int index) {
                player.playQueue(new ArrayList<>(songs), index);
            }

            @Override
            public void openArtist(Artist artist) {
                showArtist(artist);
            }

            @Override
            public void openAlbum(Album album) {
                showAlbum(album);
            }

            @Override
            public void openPlaylist(Playlist playlist) {
                showPlaylist(playlist);
            }

            @Override
            public void showAllSongs(String query) {
                showSearchResults(query);
            }

            @Override
            public void searchFailed(Exception e) {
                Alerts.showError(window(), "Search failed", e);
            }
        }, quickActions);
        root.getChildren().add(searchPopup);
    }

    /** Keyboard shortcuts for the whole window. They need the scene, which exists a bit later. */
    private void setUpShortcuts() {
        root.sceneProperty().addListener((obs, oldScene, scene) -> {
            if (scene == null) {
                return;
            }
            var accelerators = scene.getAccelerators();
            accelerators.put(new KeyCodeCombination(KeyCode.K, KeyCombination.SHORTCUT_DOWN), this::onOpenSearch);
            accelerators.put(new KeyCodeCombination(KeyCode.F, KeyCombination.SHORTCUT_DOWN), this::onOpenSearch);
            accelerators.put(new KeyCodeCombination(KeyCode.N, KeyCombination.SHORTCUT_DOWN), this::addSong);
            accelerators.put(new KeyCodeCombination(KeyCode.N, KeyCombination.SHORTCUT_DOWN,
                    KeyCombination.SHIFT_DOWN), this::createPlaylist);
            accelerators.put(new KeyCodeCombination(KeyCode.P, KeyCombination.SHORTCUT_DOWN),
                    playerBarController::playPause);
        });
    }

    @FXML
    private void onOpenSearch() {
        searchPopup.show();
    }

    private void addSong() {
        songListController.addSong();
    }

    // ================================================================ Navigator: switching pages

    @Override
    public void showAllSongs() {
        sidebarController.highlightSongs();
        songListController.showAllSongs();
        showSongPage();
    }

    @Override
    public void showPlaylist(Playlist playlist) {
        sidebarController.highlightPlaylist(playlist);
        songListController.showPlaylist(playlist);
        showSongPage();
    }

    @Override
    public void showArtist(Artist artist) {
        sidebarController.clearHighlight();
        songListController.showArtist(artist);
        showSongPage();
    }

    @Override
    public void showAlbum(Album album) {
        sidebarController.clearHighlight();
        songListController.showAlbum(album);
        showSongPage();
    }

    @Override
    public void showGenre(Genre genre) {
        sidebarController.clearHighlight();
        songListController.showGenre(genre);
        showSongPage();
    }

    @Override
    public void showBrowse(BrowseKind kind) {
        sidebarController.highlightBrowse(kind);
        browseController.show(kind);
        songList.setVisible(false);
        browse.setVisible(true);
    }

    /** Shows every song matching {@code query} (title, artist or album) in the song list. */
    @Override
    public void showSearchResults(String query) {
        sidebarController.clearHighlight();
        songListController.showSearchResults(query,
                () -> library.showSongs(search.search(query, SearchModel.Category.SONGS).songs()));
        showSongPage();
    }

    @Override
    public boolean isShowing(Object item) {
        return songList.isVisible() && songListController.isShowing(item);
    }

    private void showSongPage() {
        songList.setVisible(true);
        browse.setVisible(false);
    }

    // ================================================================ Navigator: actions handled by a part

    @Override
    public Playlist createPlaylist() {
        return sidebarController.createPlaylist();
    }

    @Override
    public void editPlaylist(Playlist playlist) {
        sidebarController.editPlaylist(playlist);
    }

    @Override
    public void deletePlaylist(Playlist playlist) {
        sidebarController.deletePlaylist(playlist);
    }

    @Override
    public void editCatalogItem(Object item) {
        browseController.editItem(item);
    }

    @Override
    public void deleteCatalogItem(Object item) {
        browseController.deleteItem(item);
    }

    @Override
    public void playSongList() {
        songListController.playSelectedOrFirst();
    }

    // ================================================================ Navigator: something changed

    /** Songs changed: reload the album song counts and the page on screen. */
    @Override
    public void songsChanged() {
        run("Could not refresh the library", library::loadCatalog);
        refreshVisiblePage();
    }

    /** An artist, album or genre was renamed: show the new name wherever it is on screen. */
    @Override
    public void catalogChanged() {
        if (browse.isVisible()) {
            browseController.refresh();
            return;
        }
        // The renamed item is open on the song page: show it again under its new name
        Object subject = songListController.getSubject();
        if (subject instanceof Artist artist) {
            library.getArtists().stream().filter(a -> a.getId() == artist.getId()).findFirst().ifPresent(this::showArtist);
        } else if (subject instanceof Album album) {
            library.getAlbums().stream().filter(a -> a.getId() == album.getId()).findFirst().ifPresent(this::showAlbum);
        } else if (subject instanceof Genre genre) {
            library.getGenres().stream().filter(g -> g.getId() == genre.getId()).findFirst().ifPresent(this::showGenre);
        } else {
            songListController.reload();
        }
    }

    private void refreshVisiblePage() {
        if (browse.isVisible()) {
            browseController.refresh();
        } else {
            songListController.reload();
        }
    }
}
