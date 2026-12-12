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

/**
 * Form for adding or editing a song.
 * Pass null as the song to add a new one or an existing song to edit it.
 * The length is read from the chosen audio file and not typed in.
 * The dialog does not call the BLL itself and hands the values to the save action.
 */
public class SongDialog extends FormDialog {

    /** File types the file chooser offers. */
    private static final String[] AUDIO_EXTENSIONS = {"*.mp3", "*.wav", "*.m4a", "*.aif", "*.aiff"};

    private final TextField titleField = new TextField();
    private final ComboBox<Artist> artistBox = new ComboBox<>();
    private final ComboBox<Album> albumBox = new ComboBox<>();
    private final ListView<Genre> genreList = new ListView<>();

    /** Remembers ticked genres by genre id because list cells get reused while scrolling. */
    private final Map<Integer, BooleanProperty> genreSelected = new HashMap<>();

    private final TextField fileField = new TextField();
    private final Button browseButton = new Button("Browse...");
    private final TextField lengthField = new TextField();

    /** Length of the chosen file in seconds. */
    private int durationSeconds;

    /** Media player used only to read the length of the file. */
    private MediaPlayer probe;

    /**
     * Shows a form to add a song or edit an existing one.
     *
     * @param owner      the window that owns this dialog
     * @param song       the song to edit, or null to add a new one
     * @param artists    the artists to offer in the drop-down
     * @param albums     the albums to offer in the drop-down
     * @param genres     the genres to tick in the list
     * @param saveAction the action used to save the entered values
     */
    public SongDialog(Window owner, Song song, List<Artist> artists, List<Album> albums, List<Genre> genres, SaveAction<SongInput> saveAction) {
        // Header and save text depend on add or edit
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

        // All genres start unticked and fillFrom ticks the ones the song has
        for (Genre genre : genres) {
            genreSelected.put(genre.getId(), new SimpleBooleanProperty(false));
        }
        genreList.getItems().setAll(genres);
        genreList.setPrefHeight(140);
        genreList.setCellFactory(CheckBoxListCell.forListView(
                genre -> genreSelected.get(genre.getId()),
                converter(Genre::getName)));

        // Path and length come from the file chooser and are not editable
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

        // Runs on save and keeps the dialog open if the BLL rejects the input
        onSave(() -> save(saveAction, collect()));

        // Release the media resources when the dialog closes
        setOnHidden(e -> disposeProbe());

        // Focus must be requested after the dialog is shown
        Platform.runLater(titleField::requestFocus);
    }

    /**
     * Shows an item as text in the combo boxes and the genre list.
     */
    private static <T> StringConverter<T> converter(Function<T, String> toText) {
        return new StringConverter<>() {
            @Override
            public String toString(T item) {
                return item == null ? "" : toText.apply(item);
            }

            @Override
            public T fromString(String text) {
                // Never edited as free text
                return null;
            }
        };
    }

    /**
     * Fills the form from the song being edited.
     */
    private void fillFrom(Song song) {
        titleField.setText(song.getName());

        // Match by id because the objects can differ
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
                // Skip genres that are no longer in the list
                if (selected != null) {
                    selected.set(true);
                }
            }
        }

        fileField.setText(song.getFilePath().toString());
        setDuration((int) song.getLength().getSeconds());
    }

    /**
     * Lets the user pick an audio file and reads its length.
     * Suggests the file name as the title when the title is still empty.
     */
    private void chooseFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose an audio file");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio files", AUDIO_EXTENSIONS));

        File file = chooser.showOpenDialog(getDialogPane().getScene().getWindow());
        if (file == null) {
            // User cancelled
            return;
        }

        fileField.setText(file.getAbsolutePath());
        if (titleField.getText().isBlank()) {
            // Suggest the file name without extension as title
            titleField.setText(file.getName().replaceFirst("\\.[^.]+$", ""));
        }
        readDuration(file);
    }

    /**
     * Loads the file in the background and stores its length when ready.
     * Shows an error message when the length could not be read.
     */
    private void readDuration(File file) {
        disposeProbe();
        setDuration(0);
        lengthField.setText("Reading...");

        try {
            Media media = new Media(file.toURI().toString());
            probe = new MediaPlayer(media);
            probe.setOnReady(() -> {
                // Ignore the result if another file was picked meanwhile
                if (file.getAbsolutePath().equals(fileField.getText())) {
                    setDuration((int) Math.round(media.getDuration().toSeconds()));
                }
            });
            probe.setOnError(() -> lengthField.setText("Could not read the length of this file"));
        } catch (Exception e) {
            // Unsupported files can fail right away
            lengthField.setText("Could not read the length of this file");
        }
    }

    /**
     * Stores the length and shows it as minutes and seconds.
     */
    private void setDuration(int seconds) {
        durationSeconds = seconds;
        lengthField.setText(seconds > 0 ? String.format("%d:%02d", seconds / 60, seconds % 60) : "");
    }

    /**
     * Releases the media resources of the probe.
     */
    private void disposeProbe() {
        if (probe != null) {
            probe.dispose();
            probe = null;
        }
    }

    /**
     * Reads the values out of the form.
     */
    private SongInput collect() {
        List<Genre> chosen = genreList.getItems().stream()
                .filter(g -> genreSelected.get(g.getId()).get())
                .toList();
        return new SongInput(titleField.getText(), artistBox.getValue(), albumBox.getValue(),
                chosen, fileField.getText(), durationSeconds);
    }

    /**
     * The values entered in the form passed to the save action as one object.
     *
     * @param title           the song title
     * @param artist          the chosen artist
     * @param album           the chosen album
     * @param genres          the ticked genres
     * @param filePath        the path to the audio file
     * @param durationSeconds the length of the file in seconds
     */
    public record SongInput(String title, Artist artist, Album album, List<Genre> genres,
                            String filePath, int durationSeconds) {
    }
}