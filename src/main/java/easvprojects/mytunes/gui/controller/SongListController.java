package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.gui.dialog.SongDialog;
import easvprojects.mytunes.gui.model.ILibraryModel;
import easvprojects.mytunes.gui.model.IPlayerModel;
import easvprojects.mytunes.gui.model.PlaylistModel;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;


public class SongListController extends BaseController {

    @FXML private Label heroTitleLabel;
    @FXML private Label heroSubtitleLabel;
    @FXML private TableView<Song> songTable;
    @FXML private TableColumn<Song, String> titleColumn;
    @FXML private TableColumn<Song, String> artistColumn;
    @FXML private TableColumn<Song, String> albumColumn;
    @FXML private TableColumn<Song, String> genresColumn;
    @FXML private TableColumn<Song, Duration> lengthColumn;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button moveUpButton;
    @FXML private Button moveDownButton;
    @FXML private Button removeFromPlaylistButton;

    @FunctionalInterface
    private interface Loader {
        void load() throws Exception;
    }

    private ILibraryModel library;
    private PlaylistModel playlistModel;
    private IPlayerModel player;

    private SortedList<Song> sortedLibrary;
    private String heroTitle = "";
    private Playlist currentPlaylist;
    private Loader loader = () -> { };

    @Override
    protected Node rootNode() {
        return songTable;
    }

    @FXML
    private void initialize() {
        titleColumn.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        artistColumn.setCellValueFactory(d -> new SimpleStringProperty(artistName(d.getValue())));
        albumColumn.setCellValueFactory(d -> new SimpleStringProperty(albumName(d.getValue())));
        genresColumn.setCellValueFactory(d -> new SimpleStringProperty(genreText(d.getValue())));
        lengthColumn.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getLength()));
        lengthColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Duration length, boolean empty) {
                super.updateItem(length, empty);
                setText(empty || length == null ? null : formatLength(length));
            }
        });

        songTable.setRowFactory(tv -> {
            TableRow<Song> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    player.playQueue(songTable.getItems(), row.getIndex());
                }
            });
            return row;
        });

        var noSelection = songTable.getSelectionModel().selectedItemProperty().isNull();
        editButton.disableProperty().bind(noSelection);
        deleteButton.disableProperty().bind(noSelection);
        moveUpButton.disableProperty().bind(noSelection);
        moveDownButton.disableProperty().bind(noSelection);
        removeFromPlaylistButton.disableProperty().bind(noSelection);

        showPlaylistControls(false);
    }

    public void init(ILibraryModel library, PlaylistModel playlistModel, IPlayerModel player) {
        this.library = library;
        this.playlistModel = playlistModel;
        this.player = player;

        sortedLibrary = new SortedList<>(library.getSongs());
        sortedLibrary.comparatorProperty().bind(songTable.comparatorProperty());
        songTable.setItems(sortedLibrary);
    }

    public void showAll() {
        show("All songs", null, library::showAllSongs);
    }

    public void showSearch(String query, Callable<List<Song>> search) {
        show("Results for \"" + query + "\"", null, () -> library.showSongs(search.call()));
    }

    public void showArtist(Artist artist) {
        show(artist.getName(), null, () -> library.showSongsByArtist(artist));
    }

    public void showAlbum(Album album) {
        show(album.getName(), null, () -> library.showSongsByAlbum(album));
    }

    public void showGenre(Genre genre) {
        show(genre.getName(), null, () -> library.showSongsByGenre(genre));
    }

    public void showPlaylist(Playlist playlist) {
        show(playlist.getName(), playlist, () -> playlistModel.setCurrentPlaylist(playlist));
    }

    private void show(String title, Playlist playlist, Loader loader) {
        this.heroTitle = title;
        this.currentPlaylist = playlist;
        this.loader = loader;

        songTable.getSortOrder().clear();
        songTable.setItems(playlist == null ? sortedLibrary : playlistModel.getCurrentSongs());
        setSortingEnabled(playlist == null);
        showPlaylistControls(playlist != null);
        reload();
    }

    private void reload() {
        try {
            loader.load();
        } catch (Exception e) {
            showError("Could not load the songs", e);
        }
        updateHero();
    }

    private void updateHero() {
        int count = songTable.getItems().size();
        heroTitleLabel.setText(heroTitle);
        heroSubtitleLabel.setText(count == 1 ? "1 song" : count + " songs");
    }

    @FXML
    private void onNew() {
        boolean saved = new SongDialog(window(), null,
                library.getArtists(), library.getAlbums(), library.getGenres(),
                in -> library.createSong(in.title(), in.artist(), in.album(), in.genres(),
                        Duration.ofSeconds(in.durationSeconds()), Path.of(in.filePath()))
        ).showAndSave();
        if (saved) {
            reload();
        }
    }

    @FXML
    private void onEdit() {
        Song selected = songTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        boolean saved = new SongDialog(window(), selected,
                library.getArtists(), library.getAlbums(), library.getGenres(),
                in -> library.updateSong(selected, in.title(), in.artist(), in.album(), in.genres(),
                        Duration.ofSeconds(in.durationSeconds()), Path.of(in.filePath()))
        ).showAndSave();
        if (saved) {
            reload();
        }
    }

    @FXML
    private void onDelete() {
        Song selected = songTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + selected.getName() + "\" from the library?", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(null);
        confirm.initOwner(window());
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }
        try {
            Song playing = player.getCurrentSong();
            if (playing != null && playing.getId() == selected.getId()) {
                player.stop();
            }
            library.deleteSong(selected);
            reload();
        } catch (Exception e) {
            showError("Could not delete the song", e);
        }
    }

    @FXML
    private void onRemoveFromPlaylist() {
        int position = songTable.getSelectionModel().getSelectedIndex();
        if (currentPlaylist == null || position < 0) {
            return;
        }
        try {
            playlistModel.removeSongFromPlaylist(currentPlaylist, position);
            updateHero();
        } catch (Exception e) {
            showError("Could not remove the song from the playlist", e);
        }
    }

    @FXML
    private void onMoveUp() {
        int position = songTable.getSelectionModel().getSelectedIndex();
        if (currentPlaylist == null || position <= 0) {
            return;
        }
        try {
            playlistModel.moveSongUp(currentPlaylist, position);
            songTable.getSelectionModel().select(position - 1);
        } catch (Exception e) {
            showError("Could not move the song", e);
        }
    }

    @FXML
    private void onMoveDown() {
        int position = songTable.getSelectionModel().getSelectedIndex();
        if (currentPlaylist == null || position < 0 || position >= songTable.getItems().size() - 1) {
            return;
        }
        try {
            playlistModel.moveSongDown(currentPlaylist, position);
            songTable.getSelectionModel().select(position + 1);
        } catch (Exception e) {
            showError("Could not move the song", e);
        }
    }

    private void setSortingEnabled(boolean enabled) {
        for (TableColumn<Song, ?> column : songTable.getColumns()) {
            column.setSortable(enabled);
        }
    }

    private void showPlaylistControls(boolean visible) {
        for (Button button : List.of(moveUpButton, moveDownButton, removeFromPlaylistButton)) {
            button.setVisible(visible);
            button.setManaged(visible);
        }
    }

    private void showError(String message, Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message + ": " + e.getMessage());
        alert.setHeaderText(null);
        alert.initOwner(window());
        alert.show();
    }

    private static String artistName(Song song) {
        return song.getArtist() == null ? "" : song.getArtist().getName();
    }

    private static String albumName(Song song) {
        return song.getAlbum() == null ? "" : song.getAlbum().getName();
    }

    private static String genreText(Song song) {
        return song.getGenres() == null ? "" : song.getGenres().stream()
                .map(Genre::getName)
                .collect(Collectors.joining(", "));
    }

    private static String formatLength(Duration length) {
        long seconds = length.getSeconds();
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}