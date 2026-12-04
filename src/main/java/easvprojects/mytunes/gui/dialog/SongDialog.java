package easvprojects.mytunes.gui.dialog;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Song;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


public class SongDialog extends FormDialog {

    public record SongInput(String title, Artist artist, Album album, List<Genre> genres,
                            String filePath, int durationSeconds) {
    }

    private static final String[] AUDIO_EXTENSIONS = {"*.mp3", "*.wav", "*.m4a", "*.aif", "*.aiff"};

    private final TextField titleField = new TextField();
    private final ComboBox<Artist> artistBox = new ComboBox<>();
    private final ComboBox<Album> albumBox = new ComboBox<>();
    private final ListView<Genre> genreList = new ListView<>();
    private final Map<Integer, BooleanProperty> genreSelected = new HashMap<>();

    private final TextField fileField = new TextField();
    private final Button browseButton = new Button("Browse...");
    private final TextField lengthField = new TextField();
    private int durationSeconds;
    private MediaPlayer probe;

    public SongDialog(Window owner, Song song, List<Artist> artists, List<Album> albums, List<Genre> genres, SaveAction<SongInput> saveAction) {
        super(owner, song == null ? "Add song" : "Edit song", song == null ? "Create" : "Save");

        titleField.setPromptText("Title");

        artistBox.getItems().setAll(artists);
        artistBox.setPromptText("Choose artist");
        artistBox.setMaxWidth(Double.MAX_VALUE);
        artistBox.setConverter(converter(Artist::getName));

        albumBox.getItems().setAll(albums);
        albumBox.setPromptText("Choose album");
        albumBox.setMaxWidth(Double.MAX_VALUE);
        albumBox.setConverter(converter(Album::getName));

        for (Genre genre : genres) {
            genreSelected.put(genre.getId(), new SimpleBooleanProperty(false));
        }
        genreList.getItems().setAll(genres);
        genreList.setPrefHeight(140);
        genreList.setCellFactory(CheckBoxListCell.forListView(
                genre -> genreSelected.get(genre.getId()),
                converter(Genre::getName)));

        fileField.setEditable(false);
        fileField.setPromptText("No file chosen");
        HBox.setHgrow(fileField, Priority.ALWAYS);
        browseButton.setOnAction(e -> chooseFile());

        lengthField.setEditable(false);
        lengthField.setPromptText("Read from the file");

        if (song != null) {
            fillFrom(song);
        }

        setForm(new VBox(6,
                formLabel("Title"), titleField,
                formLabel("Artist"), artistBox,
                formLabel("Album"), albumBox,
                formLabel("Genres"), genreList,
                formLabel("File"), new HBox(8, fileField, browseButton),
                formLabel("Length"), lengthField));

        onSave(() -> save(saveAction, collect()));

        setOnHidden(e -> disposeProbe());

        Platform.runLater(titleField::requestFocus);
    }

    private void fillFrom(Song song) {
        titleField.setText(song.getName());

        if (song.getArtist() != null) {
            artistBox.getItems().stream()
                    .filter(a -> a.getId() == song.getArtist().getId())
                    .findFirst().ifPresent(artistBox::setValue);
        }
        if (song.getAlbum() != null) {
            albumBox.getItems().stream()
                    .filter(a -> a.getId() == song.getAlbum().getId())
                    .findFirst().ifPresent(albumBox::setValue);
        }
        if (song.getGenres() != null) {
            for (Genre genre : song.getGenres()) {
                BooleanProperty selected = genreSelected.get(genre.getId());
                if (selected != null) {
                    selected.set(true);
                }
            }
        }

        fileField.setText(song.getFilePath().toString());
        setDuration((int) song.getLength().getSeconds());
    }

    private void chooseFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose an audio file");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio files", AUDIO_EXTENSIONS));

        File file = chooser.showOpenDialog(getDialogPane().getScene().getWindow());
        if (file == null) {
            return;
        }

        fileField.setText(file.getAbsolutePath());
        if (titleField.getText().isBlank()) {
            titleField.setText(file.getName().replaceFirst("\\.[^.]+$", ""));
        }
        readDuration(file);
    }

    private void readDuration(File file) {
        disposeProbe();
        setDuration(0);
        lengthField.setText("Reading...");

        try {
            Media media = new Media(file.toURI().toString());
            probe = new MediaPlayer(media);
            probe.setOnReady(() -> {
                if (file.getAbsolutePath().equals(fileField.getText())) {
                    setDuration((int) Math.round(media.getDuration().toSeconds()));
                }
            });
            probe.setOnError(() -> lengthField.setText("Could not read the length of this file"));
        } catch (Exception e) {
            lengthField.setText("Could not read the length of this file");
        }
    }

    private void setDuration(int seconds) {
        durationSeconds = seconds;
        lengthField.setText(seconds > 0 ? String.format("%d:%02d", seconds / 60, seconds % 60) : "");
    }

    private void disposeProbe() {
        if (probe != null) {
            probe.dispose();
            probe = null;
        }
    }

    private SongInput collect() {
        List<Genre> chosen = genreList.getItems().stream()
                .filter(g -> genreSelected.get(g.getId()).get())
                .toList();
        return new SongInput(titleField.getText(), artistBox.getValue(), albumBox.getValue(),
                chosen, fileField.getText(), durationSeconds);
    }

    private static <T> StringConverter<T> converter(Function<T, String> toText) {
        return new StringConverter<>() {
            @Override
            public String toString(T item) {
                return item == null ? "" : toText.apply(item);
            }

            @Override
            public T fromString(String text) {
                return null;
            }
        };
    }
}
