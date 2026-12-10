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
    private final LibraryModel library;
    private final PlayerModel player;
    private final PlaylistModel playlist;
    private final SearchModel search;

    //stores models
    public ControllerFactory(LibraryModel library, PlayerModel player, PlaylistModel playlist, SearchModel search) {
        this.library = library;
        this.player = player;
        this.playlist = playlist;
        this.search = search;
    }
    // Creates the requested controller with the models it needs.
    @Override
    public Object call(Class<?> controllerClass) {
        if (controllerClass == SongListController.class) {
            return new SongListController(library, playlist, player);
        }
        if (controllerClass == PlayerBarController.class) {
            return new PlayerBarController(player);
        }
        if (controllerClass == SidebarController.class) {
            return new SidebarController(playlist);
        }
        if (controllerClass == BrowseController.class) {
            return new BrowseController(library);
        }
        if (controllerClass == MainController.class) {
            return new MainController(library, playlist, search, player);
        }
        throw new IllegalArgumentException("Unknown controller: " + controllerClass.getName());
    }
}
