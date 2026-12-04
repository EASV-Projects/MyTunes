package easvprojects.mytunes.gui.controller;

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
    private Navigator navigator;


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

    public void setNavigator(Navigator navigator){
        this.navigator = navigator;
    }
    
    @Override
    public Node rootNode(){
        return root;
    }

    public void onBrowseAdd(ActionEvent actionEvent) {

    }


}
