package easvprojects.mytunes.gui.controller;

/**
 * Controller for MainView.fxml, the main window.
 * <p>
 * The window is made of four parts, each with its own view and controller
 * (sidebar, song list, browse page, player bar). This controller connects them:
 * it decides which page is on screen, keeps the sidebar highlight in sync,
 * and owns the search popup and the keyboard shortcuts.
 * <p>
 * The parts only talk to each other through the {@link Navigator} interface,
 * which this class implements.
 */
public class MainController extends BaseController implements Navigator {

}
