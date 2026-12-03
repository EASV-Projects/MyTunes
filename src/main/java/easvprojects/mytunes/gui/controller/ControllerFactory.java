package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.gui.model.LibraryModel;
import easvprojects.mytunes.gui.model.PlayerModel;
import easvprojects.mytunes.gui.model.PlaylistModel;
import easvprojects.mytunes.gui.model.SearchModel;
import javafx.util.Callback;

/**
 * Creates the controllers for FXMLLoader, giving each one only the models it needs.
 * <p>
 * The FXMLLoader also uses this factory for every fx:include, so the part
 * controllers get their models the same way as MainController.
 */
public class ControllerFactory implements Callback<Class<?>, Object> {
    private final LibraryModel libraryModel;
    private final PlayerModel playerModel;
    private final PlaylistModel playlistModel;
    private final SearchModel searchModel;

    public ControllerFactory(LibraryModel libraryModel, PlayerModel playerModel, PlaylistModel playlistModel, SearchModel searchModel ){
        this.libraryModel = libraryModel;
        this.playerModel = playerModel;
        this.playlistModel = playlistModel;
        this.searchModel = searchModel;
    }

    @Override
    public Object call(Class<?> controllerClass) {
        if(controllerClass == SongListController.class) {
            return new SongListController(libraryModel, playerModel, playlistModel);
        }
        if(controllerClass == PlayerBarController.class){
            return new PlayerBarController(playerModel);
        }
        if(controllerClass == SidebarController.class){
            return new SidebarController(playlistModel);
        }
        if(controllerClass == BrowseController.class){
            return new BrowseController(libraryModel);
        }
        if(controllerClass == MainController.class){
            return new MainController(searchModel); // Do we need any other models here?
        }
        throw new IllegalArgumentException("Unknown controller: " + controllerClass.getName());
    }
}
