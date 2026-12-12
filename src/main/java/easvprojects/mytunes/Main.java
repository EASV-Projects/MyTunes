package easvprojects.mytunes;

import easvprojects.mytunes.bll.*;
import easvprojects.mytunes.dal.IDBConnector;
import easvprojects.mytunes.dal.db.DBConnector;
import easvprojects.mytunes.gui.controller.ControllerFactory;
import easvprojects.mytunes.gui.model.LibraryModel;
import easvprojects.mytunes.gui.model.PlayerModel;
import easvprojects.mytunes.gui.model.PlaylistModel;
import easvprojects.mytunes.gui.model.SearchModel;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Starts MyTunes.
 * <p>
 * The layers are wired together here, from the bottom up:
 * database connector (DAL) -> managers (BLL) -> models (GUI) -> controller.
 * The controllers get their models passed in (see ControllerFactory), so they never create a
 * database connection themselves.
 */
public class Main extends Application {

    private static final String MAIN_VIEW = "/views/MainView.fxml";

    private PlayerModel player;

    /**
     * Builds the main window's scene on top of the given database.
     * Public so the app can also be started on a different database (e.g. for a demo).
     *
     * @param db the database connector used by the managers
     * @param player the model used for music playback
     * @return the main window's scene
     * @throws IOException if the FXML views could not be loaded
     */
    public static Scene createScene(IDBConnector db, PlayerModel player) throws IOException {
        SongManager songManager = new SongManager(db);
        ArtistManager artistManager = new ArtistManager(db);
        AlbumManager albumManager = new AlbumManager(db);
        PlaylistManager playlistManager = new PlaylistManager(db);

        LibraryModel library = new LibraryModel(artistManager, albumManager, new GenreManager(db), songManager);
        PlaylistModel playlists = new PlaylistModel(playlistManager);
        SearchModel search = new SearchModel(songManager, artistManager, albumManager, playlistManager);

        FXMLLoader loader = new FXMLLoader(Main.class.getResource(MAIN_VIEW));
        // Also used for the views MainView includes (sidebar, song list, browse page, player bar)
        loader.setControllerFactory(new ControllerFactory(library, player, playlists, search));
        return new Scene(loader.load(), 1280, 800);
    }

    /**
     * Starts the app: opens the database, builds the main window and shows it.
     *
     * @param stage the stage to show the main window in
     * @throws Exception if the database could not be opened or the views could not be loaded
     */
    @Override
    public void start(Stage stage) throws Exception {
        player = new PlayerModel();
        Scene scene = createScene(new DBConnector(), player);

        stage.setTitle("MyTunes");
        stage.setScene(scene);
        stage.setMinWidth(1050);
        stage.setMinHeight(660);
        stage.show();
    }

    /**
     * Stops the app and releases the player's audio resources.
     */
    @Override
    public void stop() {
        if (player != null) {
            player.dispose();
        }
    }
}
