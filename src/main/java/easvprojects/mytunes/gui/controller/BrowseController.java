package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.gui.dialog.NameDialog;
import easvprojects.mytunes.gui.model.ILibraryModel;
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
    private final ILibraryModel libraryModel;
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

    public BrowseController(ILibraryModel libraryModel) {
        this.libraryModel = libraryModel;
    }

    public void init(Navigator navigator) {
        this.navigator = navigator;
    }

    @Override
    public Node rootNode() {  // Return the main element of this view.
        return root;
    }

    public void show(BrowseKind currentBrowse) { // Load data and show the selected section.
        run("Could not load catalog", () -> {
            // Load data first. If it fails, keep the current page.
            libraryModel.loadCatalog();

            this.browseKind = currentBrowse;
            browseHeading.setText(browseKind.title);
            browseAddButton.setText(browseKind.addText);
            refresh();
        });
    }

    public void refresh() {
        if (browseKind != null) {
            run("Could not refresh catalog", () -> {
                browseGrid.getChildren().clear();
                if (browseKind == BrowseKind.ARTISTS) {
                    showItems(libraryModel.getArtists());
                } else if (browseKind == BrowseKind.ALBUMS) {
                    showItems(libraryModel.getAlbums());
                } else if (browseKind == BrowseKind.GENRES) {
                    showItems(libraryModel.getGenres());
                }
            });

        }
    }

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
            navigator.catalogChanged();
        }
    }

    public void deleteItem(Object item) {
        if (item instanceof Artist artist) {
            boolean confirmed = confirmDelete(
                    artist.getName(),
                    "The artist will be deleted. Songs will be kept without an artist."
            );
            if (confirmed) {
                run("Could not delete artist", () -> {
                    libraryModel.deleteArtist(artist);
                    if (navigator.isShowing(artist)) {
                        navigator.showBrowse(BrowseKind.ARTISTS);
                    } else navigator.catalogChanged();
                });
            }
        } else if (item instanceof Album album) {
            boolean confirmed = confirmDelete(
                    album.getName(),
                    "The album will be deleted. Songs will be kept without an album."
            );

            if (confirmed) {
                run("Could not delete album", () -> {
                    libraryModel.deleteAlbum(album);
                    if (navigator.isShowing(album)) {
                        navigator.showBrowse(BrowseKind.ALBUMS);
                    } else navigator.catalogChanged();
                });
            }
        } else if (item instanceof Genre genre) {
            boolean confirmed = confirmDelete(
                    genre.getName(),
                    "The genre will be deleted. Songs will be kept, but this genre will be removed from them."
            );

            if (confirmed) {
                run("Could not delete genre", () -> {
                    libraryModel.deleteGenre(genre);
                    if (navigator.isShowing(genre)) {
                        navigator.showBrowse(BrowseKind.GENRES);
                    } else navigator.catalogChanged();
                });
            }
        }
    }


    @FXML
    private void onBrowseAdd(ActionEvent actionEvent) {
        boolean saved = new NameDialog(window(), "New " + browseKind.singular, "Save", "Enter " + browseKind.singular + " name", "", this::createItem).showAndSave();
        if (saved) {
            refresh();
        }
    }


    private void showItems(List<?> items) throws Exception {
        browseEmptyLabel.setText("No " + browseKind.title.toLowerCase(Locale.ROOT) + " yet");
        browseEmptyLabel.setVisible(items.isEmpty());
        browseCaption.setText(items.size() + " " + browseKind.title.toLowerCase(Locale.ROOT));
        for (Object item : items) {
            Label itemLabel = new Label(itemName(item));
            Label countLabel = new Label(songCount(songCount(item)));
            countLabel.getStyleClass().add("tile-caption");
            MenuItem renameMenuItem = new MenuItem("Rename");
            MenuItem deleteMenuItem = new MenuItem("Delete");
            ContextMenu menu = new ContextMenu(renameMenuItem, deleteMenuItem);
            renameMenuItem.setOnAction(event -> editItem(item));
            deleteMenuItem.setOnAction(event -> deleteItem(item));
            VBox tile = new VBox(10, Avatars.circle(itemName(item), 80), itemLabel, countLabel);
            tile.setOnContextMenuRequested(event -> {
                menu.show(tile, event.getScreenX(), event.getScreenY());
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

    private void openItem(Object item) {
        if (item instanceof Artist artist) {
            navigator.showArtist(artist);
        } else if (item instanceof Album album) {
            navigator.showAlbum(album);
        } else if (item instanceof Genre genre) {
            navigator.showGenre(genre);
        }
    }

    private void createItem(String name) throws Exception {
        switch (browseKind) {
            case ARTISTS -> libraryModel.createArtist(name);
            case ALBUMS -> libraryModel.createAlbum(name);
            case GENRES -> libraryModel.createGenre(name);
        }
    }


    private void renameItem(Object item, String name) throws Exception {
        if (item instanceof Artist artist) {
            libraryModel.renameArtist(artist, name);
        } else if (item instanceof Album album) {
            libraryModel.renameAlbum(album, name);
        } else if (item instanceof Genre genre) {
            libraryModel.renameGenre(genre, name);
        }
    }


    private BrowseKind itemKind(Object item) {
        if (item instanceof Artist artist) {
            return BrowseKind.ARTISTS;
        } else if (item instanceof Album album) {
            return BrowseKind.ALBUMS;
        } else if (item instanceof Genre genre) {
            return BrowseKind.GENRES;
        }
        throw new IllegalArgumentException("Unsupported catalog item");
    }

    private String itemName(Object item) {
        if (item instanceof Artist artist) {
            return artist.getName();
        } else if (item instanceof Album album) {
            return album.getName();
        } else if (item instanceof Genre genre) {
            return genre.getName();
        }
        throw new IllegalArgumentException("Unsupported catalog item");
    }

    private int songCount(Object item) throws Exception {
        if (item instanceof Artist artist) {
            return libraryModel.countSongsByArtist(artist);
        } else if (item instanceof Genre genre) {
            return libraryModel.countSongsByGenre(genre);
        } else if (item instanceof Album album) {
            return album.getSongs().size();
        }
        return 0;
    }


}

