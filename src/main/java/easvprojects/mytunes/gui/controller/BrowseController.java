package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.gui.dialog.NameDialog;
import easvprojects.mytunes.gui.model.LibraryModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

/**
 * Controller for BrowseView.fxml: artists, albums or genres shown as tiles,
 * including creating, renaming and deleting them.
 */
public class BrowseController extends BaseController {
    private final LibraryModel libraryModel;
    private BrowseKind browseKind;


    @FXML
    public VBox root;
    @FXML
    public Label browseHeading;
    @FXML
    public Label browseCaption;
    @FXML
    public Button browseAddButton;
    @FXML
    public FlowPane browseGrid;
    @FXML
    public Label browseEmptyLabel;

    public BrowseController(LibraryModel libraryModel){
        this.libraryModel = libraryModel;
    }
    public void setCurrentBrowse(BrowseKind currentBrowse) {
        this.browseKind = currentBrowse;
    }
    
    @Override
    public Node rootNode(){
        return root;
    }


    public void onBrowseAdd(ActionEvent actionEvent) throws Exception {
        if( browseKind == BrowseKind.ARTISTS){
            new NameDialog(window(),"New artist", "Save", "Enter artist name", "", (name) -> libraryModel.createArtist(name)).showAndSave();
        }
        if(browseKind == BrowseKind.ALBUMS){
            new NameDialog(window(),"New album", "Save", "Album name","", (String name)-> libraryModel.createAlbum(name)).showAndSave();
        }
        if(browseKind == BrowseKind.GENRES) {
            new NameDialog(window(), "New genre", "Save", "Genre name", "", (String name)-> libraryModel.createGenre(name)).showAndSave();
        }
    }
}

