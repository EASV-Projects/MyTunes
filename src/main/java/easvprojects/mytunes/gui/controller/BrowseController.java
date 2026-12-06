package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.gui.dialog.NameDialog;
import easvprojects.mytunes.gui.model.LibraryModel;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controller for BrowseView.fxml: artists, albums or genres shown as tiles,
 * including creating, renaming and deleting them.
 */
public class BrowseController extends BaseController {
    private final LibraryModel libraryModel;
    private BrowseKind browseKind;
    private Navigator navigator;


    @FXML
    private VBox root;
    @FXML
    private Label browseHeading;
    @FXML
    private Label browseCaption;
    @FXML
    private Button browseAddButton;
    @FXML
    private FlowPane browseGrid;
    @FXML
    private Label browseEmptyLabel;

    public BrowseController(LibraryModel libraryModel){
        this.libraryModel = libraryModel;
    }

    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
    }

    public void setCurrentBrowse(BrowseKind currentBrowse) { // Load data and show the selected section.
        run("Could not load catalog", () -> {
            // Load data first. If it fails, keep the current page.
            libraryModel.loadCatalog();

            this.browseKind = currentBrowse;
            browseHeading.setText(browseKind.title);
            browseAddButton.setText(browseKind.addText);

            // Remove old items before showing the new list.
            browseGrid.getChildren().clear();

            if (browseKind == BrowseKind.ARTISTS) {
                showArtists();
            }
            if (browseKind == BrowseKind.ALBUMS) {
                showAlbums();
            }
            if (browseKind == BrowseKind.GENRES) {
                showGenres();
            }
        });
    }
    // Show artist names with Rename and Delete buttons.
    private void showArtists() {
        ObservableList<Artist> artists = libraryModel.getArtists();

        for (Artist artist : artists) {
            Label artistLabel = new Label(artist.getName());
            Button renameButton = new Button("Rename");
            Button deleteButton = new Button("Delete");
            HBox artistRow = new HBox(10, artistLabel, renameButton, deleteButton);

            artistLabel.setOnMouseClicked(event -> navigator.showArtist(artist));

            renameButton.setOnAction(event -> {
                boolean saved = new NameDialog(
                        window(),
                        "Rename artist",
                        "Save",
                        "Artist name",
                        artist.getName(),
                        newName -> libraryModel.renameArtist(artist, newName)
                ).showAndSave();

                // Update the page only after saving.
                if (saved) {
                    setCurrentBrowse(BrowseKind.ARTISTS);
                }
            });

            // Ask the user before deleting this item.
            deleteButton.setOnAction(event -> {
                boolean confirmed = confirmDelete(
                        artist.getName(),
                        "The artist will be deleted."
                );

                if (confirmed) {
                    run("Could not delete artist", () -> {
                        libraryModel.deleteArtist(artist);
                        setCurrentBrowse(BrowseKind.ARTISTS);
                    });
                }
            });

            browseGrid.getChildren().add(artistRow);
        }
    }
    // Show album names with Rename and Delete buttons.
    private void showAlbums() {
        ObservableList<Album> albums = libraryModel.getAlbums();

        for (Album album : albums) {
            Label albumLabel = new Label(album.getName());
            Button renameButton = new Button("Rename");
            Button deleteButton = new Button("Delete");
            HBox albumRow = new HBox(10, albumLabel, renameButton, deleteButton);

            albumLabel.setOnMouseClicked(event -> navigator.showAlbum(album));

            // Open a form with the current name.
            renameButton.setOnAction(event -> {
                boolean saved = new NameDialog(
                        window(),
                        "Rename album",
                        "Save",
                        "Album name",
                        album.getName(),
                        newName -> libraryModel.renameAlbum(album, newName)
                ).showAndSave();

                // Update the page only after saving.
                if (saved) {
                    setCurrentBrowse(BrowseKind.ALBUMS);
                }
            });

            // Ask the user before deleting this item.
            deleteButton.setOnAction(event -> {
                boolean confirmed = confirmDelete(
                        album.getName(),
                        "The album will be deleted."
                );

                if (confirmed) {
                    run("Could not delete album", () -> {
                        libraryModel.deleteAlbum(album);
                        setCurrentBrowse(BrowseKind.ALBUMS);
                    });
                }
            });

            browseGrid.getChildren().add(albumRow);
        }
    }
    // Show genre names with Rename and Delete buttons.
    private void showGenres() {
        ObservableList<Genre> genres = libraryModel.getGenres();

        for (Genre genre : genres) {
            Label genreLabel = new Label(genre.getName());
            Button renameButton = new Button("Rename");
            Button deleteButton = new Button("Delete");
            HBox genreRow = new HBox(10, genreLabel, renameButton, deleteButton);

            genreLabel.setOnMouseClicked(event -> navigator.showGenre(genre));

            // Open a form with the current name.
            renameButton.setOnAction(event -> {
                boolean saved = new NameDialog(
                        window(),
                        "Rename genre",
                        "Save",
                        "Genre name",
                        genre.getName(),
                        newName -> libraryModel.renameGenre(genre, newName)
                ).showAndSave();

                // Update the page only after saving.
                if (saved) {
                    setCurrentBrowse(BrowseKind.GENRES);
                }
            });

            // Ask the user before deleting this item.
            deleteButton.setOnAction(event -> {
                boolean confirmed = confirmDelete(
                        genre.getName(),
                        "The genre will be deleted."
                );

                if (confirmed) {
                    run("Could not delete genre", () -> {
                        libraryModel.deleteGenre(genre);
                        setCurrentBrowse(BrowseKind.GENRES);
                    });
                }
            });

            browseGrid.getChildren().add(genreRow);
        }
    }

    @Override
    public Node rootNode(){  // Return the main element of this view.
        return root;
    }

    // Open a form to add an artist, album or genre.
    public void onBrowseAdd(ActionEvent actionEvent) {
        if( browseKind == BrowseKind.ARTISTS){
            boolean saved = new NameDialog(window(),"New artist", "Save", "Enter artist name", "", (name) -> libraryModel.createArtist(name)).showAndSave();
            if(saved){
                setCurrentBrowse(BrowseKind.ARTISTS);
            }
        }
        if(browseKind == BrowseKind.ALBUMS){
            boolean saved = new NameDialog(window(),"New album", "Save", "Album name","", (String name)-> libraryModel.createAlbum(name)).showAndSave();
            if(saved){
                setCurrentBrowse(BrowseKind.ALBUMS);
            }
        }
        if(browseKind == BrowseKind.GENRES) {
            boolean saved = new NameDialog(window(), "New genre", "Save", "Genre name", "", (String name)-> libraryModel.createGenre(name)).showAndSave();
            if(saved){
                setCurrentBrowse(BrowseKind.GENRES);
            }
        }
    }
}

