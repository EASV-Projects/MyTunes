package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.gui.util.Alerts;

import javafx.scene.Node;
import javafx.stage.Window;

/**
 * Shared helpers for the controllers.
 * <p>
 * The most important one is {@link #run}: every call to a model goes through it,
 * so exceptions from the BLL are always shown to the user the same way.
 */
abstract class BaseController {

    /**
     * Shows or hides a node, and takes it out of the layout while hidden.
     */
    protected static void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    /**
     * Turns a number of songs into the count text shown under a tile, e.g. "1 song" or "3 songs".
     */
    protected static String songCount(int count) {
        return count == 1 ? "1 song" : count + " songs";
    }

    /**
     * The root node of this controller's view, used to find the window for dialogs.
     */
    protected abstract Node rootNode();

    /**
     * Runs an action and shows any exception to the user.
     */
    protected void run(String failureHeader, Action action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            Alerts.showWarning(window(), e.getMessage());   // broken business rule: user can fix it
        } catch (Exception e) {
            Alerts.showError(window(), failureHeader, e);   // something else went wrong
        }
    }

    /**
     * Asks before deleting something.
     */
    protected boolean confirmDelete(String name, String consequence) {
        return Alerts.confirm(window(), "Delete “" + name + "”?",
                consequence + "\nThis can't be undone.", "Delete");
    }

    /**
     * Returns the window this view is in, used to open dialogs next to it.
     */
    protected Window window() {
        Node root = rootNode();
        return root == null || root.getScene() == null ? null : root.getScene().getWindow();
    }
}
