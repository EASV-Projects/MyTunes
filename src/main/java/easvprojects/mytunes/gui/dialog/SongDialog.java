package easvprojects.mytunes.gui.dialog;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Song;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class SongDialog extends FormDialog {

    public record SongInput(String title, Artist artist, Album album, List<Genre> genres) {
    }

    private final TextField titleField = new TextField();
    private final ComboBox<Artist> artistBox = new ComboBox<>();
    private final ComboBox<Album> albumBox = new ComboBox<>();
    private final ListView<Genre> genreList = new ListView<>();
    private final Map<Integer, BooleanProperty> genreSelected = new HashMap<>();


    public SongDialog(Window owner, String header, String saveText, Song song, List<Artist> artists, List<Album> albums, List<Genre> genres, SaveAction<SongInput> saveAction) {
        super(owner, header, saveText);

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

        if (song != null) {
            fillFrom(song);
        }

        setForm(new VBox(6,
                formLabel("Title"), titleField,
                formLabel("Artist"), artistBox,
                formLabel("Album"), albumBox,
                formLabel("Genres"), genreList));

        onSave(() -> save(saveAction, collect()));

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



    }

    private SongInput collect() {
        List<Genre> chosen = genreList.getItems().stream()
                .filter(g -> genreSelected.get(g.getId()).get())
                .toList();
        return new SongInput(titleField.getText(), artistBox.getValue(), albumBox.getValue(), chosen);


    }

    private static <T> StringConverter<T> converter(java.util.function.Function<T, String> toText) {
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