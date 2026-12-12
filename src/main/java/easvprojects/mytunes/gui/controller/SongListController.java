package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.*;
import easvprojects.mytunes.gui.dialog.SongDialog;
import easvprojects.mytunes.gui.model.LibraryModel;
import easvprojects.mytunes.gui.model.PlayerModel;
import easvprojects.mytunes.gui.model.PlaylistModel;
import easvprojects.mytunes.gui.util.Avatars;
import easvprojects.mytunes.util.TimeFormatter;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Controller for SongListView.fxml: the page with the hero banner and the song table.
 * <p>
 * The same page shows all songs, search results, an artist / album / genre, or a playlist.
 * It also handles adding, editing and deleting songs, and reordering a playlist.
 */
public class SongListController extends BaseController {

    private final LibraryModel library;
    private final PlaylistModel playlists;
    private final PlayerModel player;
    private Navigator navigator;

    /**
     * Reloads the songs on the page (all songs, a search, a playlist...).
     */
    private Action songLoader = () -> {
    };
    /**
     * The artist, album, genre or playlist the page is about, or null.
     */
    private Object subject;

    @FXML
    private VBox root;
    @FXML
    private StackPane heroPane;
    @FXML
    private Label heroKicker;
    @FXML
    private Label heroTitle;
    @FXML
    private Label heroSubtitle;
    @FXML
    private Button heroPlayButton;
    @FXML
    private Button addSongButton;
    @FXML
    private Button heroEditButton;
    @FXML
    private Button heroDeleteButton;
    @FXML
    private Region heroIcon;
    @FXML
    private Label songListHeading;
    @FXML
    private Label songListCaption;
    @FXML
    private HBox playlistToolbar;
    @FXML
    private Button moveUpButton;
    @FXML
    private Button moveDownButton;
    @FXML
    private Button removeFromPlaylistButton;
    @FXML
    private TableView<Song> songTable;
    @FXML
    private TableColumn<Song, Song> colIndex;
    @FXML
    private TableColumn<Song, String> colTitle;
    @FXML
    private TableColumn<Song, String> colArtist;
    @FXML
    private TableColumn<Song, String> colAlbum;
    @FXML
    private TableColumn<Song, String> colGenre;
    @FXML
    private TableColumn<Song, String> colTime;

    /**
     * Creates the controller with the models it needs.
     *
     * @param library   the model for library data
     * @param playlists the model for playlist data
     * @param player    the model for music playback
     */
    public SongListController(LibraryModel library, PlaylistModel playlists, PlayerModel player) {
        this.library = library;
        this.playlists = playlists;
        this.player = player;
    }

    /**
     * Returns the id of the given item, or null if it has no id.
     */
    private static Integer idOf(Object item) {
        if (item instanceof Playlist p) return p.getId();
        if (item instanceof Artist a) return a.getId();
        if (item instanceof Album a) return a.getId();
        if (item instanceof Genre g) return g.getId();
        return null;
    }

    /**
     * Fixes a column to the given width so it can no longer be resized.
     */
    private static void fixWidth(TableColumn<?, ?> column, double width) {
        column.setMinWidth(width);
        column.setPrefWidth(width);
        column.setMaxWidth(width);
        column.setResizable(false);
    }

    /**
     * Wraps text in a read-only string wrapper, turning null into an empty string.
     */
    private static ReadOnlyStringWrapper text(String value) {
        return new ReadOnlyStringWrapper(value == null ? "" : value);
    }

    /**
     * Returns the song's genre names as one "a, b" text, or an empty string.
     */
    private static String genreNames(Song song) {
        if (song.getGenres() == null) {
            return "";
        }
        return song.getGenres().stream().map(Genre::getName).collect(Collectors.joining(", "));
    }

    /** what the page shows (called by MainController). */

    /**
     * Called by MainController once all views are loaded.
     *
     * @param navigator the object used to switch pages
     */
    void init(Navigator navigator) {
        this.navigator = navigator;
    }

    @Override
    /**
     * Returns the root node of the song list page.
     */
    protected Node rootNode() {
        return root;
    }

    @FXML
    /**
     * Builds the song table and keeps the page summary up to date.
     */
    private void initialize() {
        setUpTable();

        ListChangeListener<Song> songsChanged = change -> updateSummary();
        library.getSongs().addListener(songsChanged);
        playlists.getSongsOnOpenPlaylist().addListener(songsChanged);
    }

    /**
     * Sets up the table's columns, rows, right-click menu and playlist toolbar.
     */
    private void setUpTable() {
        songTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        songTable.setPlaceholder(new Label("No songs here yet"));

        fixWidth(colIndex, 56);
        fixWidth(colTime, 80);

        colIndex.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        colIndex.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Song song, boolean empty) {
                super.updateItem(song, empty);
                setText(empty ? null : String.valueOf(getIndex() + 1));
            }
        });
        colTitle.setCellValueFactory(cell -> text(cell.getValue().getName()));
        colArtist.setCellValueFactory(cell -> text(cell.getValue().getArtist() == null ? "" : cell.getValue().getArtist().getName()));
        colAlbum.setCellValueFactory(cell -> text(cell.getValue().getAlbum() == null ? "" : cell.getValue().getAlbum().getName()));
        colGenre.setCellValueFactory(cell -> text(genreNames(cell.getValue())));
        colTime.setCellValueFactory(cell -> text(TimeFormatter.format(cell.getValue().getLength())));

        songTable.setRowFactory(table -> new SongRow());
        player.currentSongProperty().addListener((obs, oldSong, newSong) -> songTable.refresh());

        // One context menu for the table, rebuilt for the selected song on every right-click.
        // It is filled before show(): ContextMenu.show() does nothing while the menu is empty,
        // so filling it in setOnShowing would mean it never opens.
        ContextMenu menu = new ContextMenu();
        songTable.setOnContextMenuRequested(e -> {
            buildSongMenu(menu);
            if (!menu.getItems().isEmpty()) {
                menu.show(songTable, e.getScreenX(), e.getScreenY());
            }
            e.consume();
        });

        // The playlist buttons need a selected song, and can't move past either end
        ReadOnlyIntegerProperty selected = songTable.getSelectionModel().selectedIndexProperty();
        var songCount = Bindings.size(playlists.getSongsOnOpenPlaylist());
        moveUpButton.disableProperty().bind(selected.lessThanOrEqualTo(0));
        moveDownButton.disableProperty().bind(selected.lessThan(0).or(selected.greaterThanOrEqualTo(songCount.subtract(1))));
        removeFromPlaylistButton.disableProperty().bind(selected.lessThan(0));
    }

    /**
     * Shows all songs in the library.
     */
    void showAllSongs() {
        show("YOUR LIBRARY", "All songs", "music", null, library.getSongs(), library::showAllSongs);
        setShown(addSongButton, true);   // adding songs only lives on the Songs page
    }

    /**
     * Shows the given playlist's songs.
     */
    void showPlaylist(Playlist playlist) {
        // reload() inside show() opens it. Prefer the model's copy once it is open,
        // because loadPlaylists() swaps in a fresh one after a rename.
        show("PLAYLIST", playlist.getName(), "playlist", playlist,
                playlists.getSongsOnOpenPlaylist(), () -> {
                    Playlist open = playlists.getOpenPlaylist();
                    playlists.open(open != null && open.getId() == playlist.getId() ? open : playlist);
                });
    }

    /**
     * Shows the songs by the given artist.
     */
    void showArtist(Artist artist) {
        show("ARTIST", artist.getName(), "artist", artist,
                library.getSongs(), () -> library.showSongsByArtist(artist));
    }

    /**
     * Shows the songs on the given album.
     */
    void showAlbum(Album album) {
        show("ALBUM", album.getName(), "album", album,
                library.getSongs(), () -> library.showSongsByAlbum(album));
    }

    /**
     * Shows the songs that have the given genre.
     */
    void showGenre(Genre genre) {
        show("GENRE", genre.getName(), "genre", genre,
                library.getSongs(), () -> library.showSongsByGenre(genre));
    }

    /**
     * Shows the search results for the given query.
     */
    void showSearchResults(String query, Action loader) {
        show("SEARCH RESULTS", "“" + query.trim() + "”", "search", null, library.getSongs(), loader);
    }

    /**
     * Loads the current list again, e.g. after a song was edited.
     */
    void reload() {
        run("Could not load the songs", songLoader);
        updateSummary();
    }

    /**
     * The artist, album, genre or playlist on screen, or null.
     */
    Object getSubject() {
        return subject;
    }

    /** hero buttons. */

    /**
     * True if the page is about this item (same type and id).
     */
    boolean isShowing(Object item) {
        Integer id = idOf(subject);
        return id != null && item != null && subject.getClass() == item.getClass() && id.equals(idOf(item));
    }

    /**
     * Plays the selected song, or the first one.
     */
    void playSelectedOrFirst() {
        if (!songTable.getItems().isEmpty()) {
            playFrom(Math.max(0, songTable.getSelectionModel().getSelectedIndex()));
        }
    }

    /**
     * Sets up the page.
     *
     * @param subject the artist, album, genre or playlist it is about (enables Edit / Delete), or null
     * @param songs   the list the table shows
     * @param loader  loads that list; also used to refresh it after a change
     */
    private void show(String kicker, String title, String icon, Object subject,
                      ObservableList<Song> songs, Action loader) {
        this.subject = subject;
        this.songLoader = loader;

        heroKicker.setText(kicker);
        heroTitle.setText(title);
        heroPane.getStyleClass().setAll("hero", Avatars.heroStyleClass(title));
        heroIcon.getStyleClass().setAll("icon", "icon-large", "icon-" + icon);
        setShown(heroEditButton, subject != null);
        setShown(heroDeleteButton, subject != null);
        setShown(addSongButton, false);   // showAllSongs turns it back on

        boolean isPlaylist = subject instanceof Playlist;
        setShown(playlistToolbar, isPlaylist);
        songListHeading.setText(isPlaylist ? "On this playlist" : "Tracks");
        String description = isPlaylist ? ((Playlist) subject).getDescription() : null;
        songListCaption.setText(description != null && !description.isBlank()
                ? description : "Double-click a song to play it · right-click for more");

        // Sorting reorders the list itself. On a playlist that would break the link
        // between table rows and playlist positions, so playlists keep their own order.
        songTable.getSortOrder().clear();
        for (TableColumn<Song, ?> column : songTable.getColumns()) {
            column.setSortable(!isPlaylist && column != colIndex);
        }

        songTable.setItems(songs);
        reload();
    }

    /** songs. */

    /**
     * Updates the page summary and the play button.
     */
    private void updateSummary() {
        List<Song> songs = songTable.getItems();
        if (songs == null) {
            return;
        }
        long seconds = songs.stream()
                .map(Song::getLength)
                .filter(Objects::nonNull)
                .mapToLong(Duration::toSeconds)
                .sum();
        heroSubtitle.setText(songCount(songs.size()) + "  ·  " + TimeFormatter.describe(Duration.ofSeconds(seconds)));
        heroPlayButton.setDisable(songs.isEmpty());
    }

    @FXML
    /**
     * Plays the whole list from the beginning.
     */
    private void onPlayAll() {
        playFrom(0);
    }

    @FXML
    /**
     * Renames the artist, album, genre or playlist on screen.
     */
    private void onEditSubject() {
        if (subject instanceof Playlist playlist) {
            navigator.editPlaylist(playlist);
        } else if (subject != null) {
            navigator.editCatalogItem(subject);
        }
    }

    @FXML
    /**
     * Deletes the artist, album, genre or playlist on screen.
     */
    private void onDeleteSubject() {
        if (subject instanceof Playlist playlist) {
            navigator.deletePlaylist(playlist);
        } else if (subject != null) {
            navigator.deleteCatalogItem(subject);
        }
    }

    @FXML
    /**
     * Handles the Add song button and opens the Add song dialog.
     */
    private void onAddSong() {
        addSong();
    }

    /**
     * Opens the Add song dialog. Also used by the Ctrl+N shortcut.
     */
    void addSong() {
        SongDialog dialog = new SongDialog(window(), null,
                library.getArtists(), library.getAlbums(), library.getGenres(),
                form -> library.createSong(form.title(), form.artist(), form.album(), form.genres(),
                        Duration.ofSeconds(form.durationSeconds()), Path.of(form.filePath())));
        if (dialog.showAndSave()) {
            navigator.songsChanged();
        }
    }

    /** playlist toolbar. */

    /**
     * Asks for the song's details and saves the changes.
     */
    private void editSong(Song song) {
        SongDialog dialog = new SongDialog(window(), song,
                library.getArtists(), library.getAlbums(), library.getGenres(),
                form -> library.updateSong(song, form.title(), form.artist(), form.album(), form.genres(),
                        Duration.ofSeconds(form.durationSeconds()), Path.of(form.filePath())));
        if (dialog.showAndSave()) {
            navigator.songsChanged();
        }
    }

    /**
     * Asks for confirmation and deletes the song.
     */
    private void deleteSong(Song song) {
        if (!confirmDelete(song.getName(), "It is also removed from every playlist.")) {
            return;
        }
        run("Could not delete the song", () -> {
            Song playing = player.getCurrentSong();
            if (playing != null && playing.getId() == song.getId()) {
                player.stop();   // don't keep playing a song that no longer exists
            }
            library.deleteSong(song);
            navigator.songsChanged();   // only reached if the delete worked
        });
    }

    /**
     * Plays the list from the given position.
     */
    private void playFrom(int index) {
        player.playQueue(new ArrayList<>(songTable.getItems()), index);
    }

    /**
     * Fills the table's right-click menu for the selected song. Leaves it empty when no song is selected.
     */
    private void buildSongMenu(ContextMenu menu) {
        Song song = songTable.getSelectionModel().getSelectedItem();
        int index = songTable.getSelectionModel().getSelectedIndex();
        menu.getItems().clear();
        if (song == null) {
            return;   // e.g. a right-click below the last row: no menu
        }

        MenuItem play = new MenuItem("Play");
        play.setOnAction(e -> playFrom(index));

        Menu addTo = new Menu("Add to playlist");
        for (Playlist playlist : playlists.getPlaylists()) {
            MenuItem item = new MenuItem(playlist.getName());
            item.setOnAction(e -> addToPlaylist(playlist, song));
            addTo.getItems().add(item);
        }
        if (!addTo.getItems().isEmpty()) {
            addTo.getItems().add(new SeparatorMenuItem());
        }
        MenuItem newPlaylist = new MenuItem("New playlist…");
        newPlaylist.setOnAction(e -> {
            Playlist created = navigator.createPlaylist();
            if (created != null) {
                addToPlaylist(created, song);
            }
        });
        addTo.getItems().add(newPlaylist);

        MenuItem edit = new MenuItem("Edit song…");
        edit.setOnAction(e -> editSong(song));
        MenuItem delete = new MenuItem("Delete song");
        delete.getStyleClass().add("danger");
        delete.setOnAction(e -> deleteSong(song));

        menu.getItems().addAll(play, addTo);
        if (subject instanceof Playlist) {
            MenuItem remove = new MenuItem("Remove from this playlist");
            remove.setOnAction(e -> removeFromPlaylist(index));
            menu.getItems().add(remove);
        }
        menu.getItems().addAll(new SeparatorMenuItem(), edit, delete);
    }

    /**
     * Adds the song to the given playlist.
     */
    private void addToPlaylist(Playlist playlist, Song song) {
        run("Could not add the song", () -> playlists.addSong(playlist, song));
    }

    @FXML
    /**
     * Moves the selected song up one place in the playlist.
     */
    private void onMoveUp() {
        int index = songTable.getSelectionModel().getSelectedIndex();
        if (index > 0) {
            run("Could not move the song", () -> {
                playlists.moveSongUp(openPlaylist(), index);
                songTable.getSelectionModel().select(index - 1);   // only if the move worked
            });
        }
    }

    /** helpers. */

    @FXML
    /**
     * Moves the selected song down one place in the playlist.
     */
    private void onMoveDown() {
        int index = songTable.getSelectionModel().getSelectedIndex();
        if (index >= 0 && index < songTable.getItems().size() - 1) {
            run("Could not move the song", () -> {
                playlists.moveSongDown(openPlaylist(), index);
                songTable.getSelectionModel().select(index + 1);
            });
        }
    }

    @FXML
    /**
     * Removes the selected song from the playlist.
     */
    private void onRemoveFromPlaylist() {
        removeFromPlaylist(songTable.getSelectionModel().getSelectedIndex());
    }

    /**
     * Removes the entry at the given position from the playlist.
     */
    private void removeFromPlaylist(int index) {
        if (index >= 0) {
            run("Could not remove the song", () -> playlists.removeSongAt(openPlaylist(), index));
        }
    }

    /**
     * The playlist on screen; the playlist toolbar and menu items only exist on a playlist page.
     */
    private Playlist openPlaylist() {
        Playlist open = playlists.getOpenPlaylist();
        return open != null ? open : (Playlist) subject;
    }

    /**
     * A song row: double-click plays it, and the playing song is highlighted.
     */
    private class SongRow extends TableRow<Song> {
        /**
         * Connects double-click to play and right-clicking an empty row to a clear selection.
         */
        SongRow() {
            setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2 && !isEmpty()) {
                    playFrom(getIndex());
                }
            });
            // Right-clicking an empty row clears the selection, so the menu doesn't open for an old song
            setOnMousePressed(e -> {
                if (e.getButton() == MouseButton.SECONDARY && isEmpty()) {
                    songTable.getSelectionModel().clearSelection();
                }
            });
        }

        /**
         * Marks the row with the "playing" style when it is the current song.
         */
        @Override
        protected void updateItem(Song song, boolean empty) {
            super.updateItem(song, empty);
            Song playing = player.getCurrentSong();
            boolean isPlaying = !empty && song != null && playing != null && playing.getId() == song.getId();
            getStyleClass().remove("playing");
            if (isPlaying) {
                getStyleClass().add("playing");
            }
        }
    }
}
