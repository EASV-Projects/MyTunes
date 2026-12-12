package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.gui.dialog.NameDialog;
import easvprojects.mytunes.gui.model.LibraryModel;
import easvprojects.mytunes.gui.util.Avatars;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Locale;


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

    /**
     * Creates the controller with the model it needs.
     *
     * @param libraryModel the model for library data
     */
    public BrowseController(LibraryModel libraryModel) {
        this.libraryModel = libraryModel;
    }

    /**
     * Gives the navigator so the controller can ask the main window to change pages.
     *
     * @param navigator the main window's navigator
     */
    public void init(Navigator navigator) {
        this.navigator = navigator;
    }

    @Override
    /**
     * Returns the main element of this view.
     */
    public Node rootNode() {
        return root;
    }

    /**
     * Loads the catalog and shows the selected section.
     * Returns false if loading failed, so the caller can keep the current page.
     *
     * @param currentBrowse the section to show: artists, albums or genres
     * @return true if the catalog loaded, or false if loading failed
     */
    public boolean show(BrowseKind currentBrowse) {
        // Lets the lambda report success.
        boolean[] loaded = {false};
        run("Could not load catalog", () -> {
            libraryModel.loadCatalog();
            loaded[0] = true;
        });
        if (!loaded[0]) {
            // Keeps the current page.
            return false;
        }

        this.browseKind = currentBrowse;
        browseHeading.setText(browseKind.title);
        browseAddButton.setText(browseKind.addText);
        refresh();
        return true;
    }

    /**
     * Reloads the catalog page and rebuilds its tiles.
     * Does nothing while a page that is not a catalog list is shown.
     */
    public void refresh() {
        if (browseKind == null) {
            return;
        }
        run("Could not refresh catalog", () -> {
            browseGrid.getChildren().clear();
            switch (browseKind) {
                case ARTISTS -> showItems(libraryModel.getArtists());
                case ALBUMS -> showItems(libraryModel.getAlbums());
                case GENRES -> showItems(libraryModel.getGenres());
            }
        });
    }

    /**
     * Asks for a new name and renames the given catalog item.
     * Refreshes the other catalog views when the name was saved.
     */
    public void editItem(Object item) {
        BrowseKind kind = itemKind(item);
        boolean saved = new NameDialog(
                window(),
                "Rename " + kind.singular,
                "Save",
                "Enter " + kind.singular + " name",
                itemName(item),
                newName -> renameItem(item, newName)
        ).showAndSave();

        if (saved) {
            // Updates other catalog views.
            navigator.catalogChanged();
        }
    }

    /**
     * Asks for confirmation and deletes the given artist, album or genre.
     * Songs are kept, without the deleted item.
     */
    public void deleteItem(Object item) {
        // Explains what deletion changes.
        String consequence = switch (item) {
            case Artist a -> "The artist will be deleted. Songs will be kept without an artist.";
            case Album a -> "The album will be deleted. Songs will be kept without an album.";
            case Genre g -> "The genre will be deleted. Songs will be kept, but this genre will be removed from them.";
            default -> throw new IllegalArgumentException("Unsupported catalog item");
        };
        BrowseKind kind = itemKind(item);
        if (!confirmDelete(itemName(item), consequence)) {
            return;
        }
        run("Could not delete " + kind.singular, () -> {
            switch (item) {
                case Artist artist -> libraryModel.deleteArtist(artist);
                case Album album -> libraryModel.deleteAlbum(album);
                case Genre genre -> libraryModel.deleteGenre(genre);
                default -> throw new IllegalArgumentException("Unsupported catalog item");
            }
            if (navigator.isShowing(item)) {
                // Leaves the deleted item page.
                navigator.showBrowse(kind);
            } else {
                navigator.catalogChanged();
            }
        });
    }


    /**
     * Asks for a name and creates a new artist, album or genre,
     * depending on which section is shown.
     */
    @FXML
    private void onBrowseAdd(ActionEvent actionEvent) {
        boolean saved = new NameDialog(window(), "New " + browseKind.singular, "Save", "Enter " + browseKind.singular + " name", "", this::createItem).showAndSave();
        if (saved) {
            refresh();
        }
    }


    /**
     * Builds tiles for any catalog type.
     *
     * @param items the artists, albums or genres to show
     * @throws Exception if the data needed to build the tiles could not be read
     */
    private void showItems(List<?> items) throws Exception {
        browseEmptyLabel.setText("No " + browseKind.title.toLowerCase(Locale.ROOT) + " yet");
        browseEmptyLabel.setVisible(items.isEmpty());
        browseCaption.setText(items.size() == 1
                ? "1 " + browseKind.singular
                : items.size() + " " + browseKind.title.toLowerCase(Locale.ROOT));
        for (Object item : items) {
            Label itemLabel = new Label(itemName(item));
            Label countLabel = new Label(songCount(countSongs(item)));
            countLabel.getStyleClass().add("tile-caption");
            MenuItem renameMenuItem = new MenuItem("Rename");
            MenuItem deleteMenuItem = new MenuItem("Delete");
            ContextMenu menu = new ContextMenu(renameMenuItem, deleteMenuItem);
            renameMenuItem.setOnAction(event -> editItem(item));
            deleteMenuItem.setOnAction(event -> deleteItem(item));
            VBox tile = new VBox(10, Avatars.circle(itemName(item), 80), itemLabel, countLabel);
            tile.setOnContextMenuRequested(event -> {
                menu.show(tile, event.getScreenX(), event.getScreenY());
                // Stop the event spreading further.
                event.consume();
            });
            tile.getStyleClass().add("tile");
            tile.setOnMouseClicked(event -> {
                if (event.getButton() == MouseButton.PRIMARY) {
                    openItem(item);
                }
            });
            itemLabel.getStyleClass().add("tile-title");
            browseGrid.getChildren().add(tile);
        }
    }

    /**
     * Opens the page for the given artist, album or genre.
     */
    private void openItem(Object item) {
        switch (item) {
            case Artist artist -> navigator.showArtist(artist);
            case Album album -> navigator.showAlbum(album);
            case Genre genre -> navigator.showGenre(genre);
            default -> throw new IllegalArgumentException("Unsupported catalog item");
        }
    }

    /**
     * Creates the item for the currently shown section with the given name.
     *
     * @param name the name of the new artist, album or genre
     * @throws Exception if the item could not be saved
     */
    private void createItem(String name) throws Exception {
        switch (browseKind) {
            case ARTISTS -> libraryModel.createArtist(name);
            case ALBUMS -> libraryModel.createAlbum(name);
            case GENRES -> libraryModel.createGenre(name);
        }
    }


    /**
     * Renames the given artist, album or genre to the given name.
     *
     * @param item the catalog item to rename
     * @param name the new name
     * @throws Exception if the item could not be renamed
     */
    private void renameItem(Object item, String name) throws Exception {
        switch (item) {
            case Artist artist -> libraryModel.renameArtist(artist, name);
            case Album album -> libraryModel.renameAlbum(album, name);
            case Genre genre -> libraryModel.renameGenre(genre, name);
            default -> throw new IllegalArgumentException("Unsupported catalog item");
        }
    }

    /**
     * Returns which browse section the given item belongs to.
     */
    private BrowseKind itemKind(Object item) {
        return switch (item) {
            case Artist a -> BrowseKind.ARTISTS;
            case Album a -> BrowseKind.ALBUMS;
            case Genre g -> BrowseKind.GENRES;
            default -> throw new IllegalArgumentException("Unsupported catalog item");
        };
    }

    /**
     * Returns the name shown on the tile for the given item.
     */
    private String itemName(Object item) {
        return switch (item) {
            case Artist artist -> artist.getName();
            case Album album -> album.getName();
            case Genre genre -> genre.getName();
            default -> throw new IllegalArgumentException("Unsupported catalog item");
        };
    }

    /**
     * Returns the number of songs on the given item, for the tile caption.
     *
     * @throws Exception if the song count could not be read
     */
    private int countSongs(Object item) throws Exception {
        return switch (item) {
            case Artist artist -> libraryModel.countSongsByArtist(artist);
            case Genre genre -> libraryModel.countSongsByGenre(genre);
            case Album album -> album.getSongs().size();
            default -> 0;
        };
    }
}
