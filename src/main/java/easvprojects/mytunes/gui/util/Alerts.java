package easvprojects.mytunes.gui.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

import java.util.Optional;

/**
 * Themed message boxes.
 * This is where exceptions from the BLL end up: the controllers catch them
 * and use these methods to tell the user what went wrong.
 */
public final class Alerts {

    private Alerts() {
    }

    /**
     * Shows a problem the user can fix, e.g. a blank name.
     * The text is the message from the BLL's IllegalArgumentException.
     */
    public static void showWarning(Window owner, String message) {
        show(owner, Alert.AlertType.WARNING, "Please check your input", message);
    }

    /**
     * Shows an unexpected error, e.g. the database could not be reached.
     */
    public static void showError(Window owner, String header, Exception e) {
        String details = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
        show(owner, Alert.AlertType.ERROR, header, details);
    }

    /**
     * Asks the user to confirm something that can't be undone.
     *
     * @return true if the user clicked the confirm button
     */
    public static boolean confirm(Window owner, String header, String message, String confirmText) {
        ButtonType confirm = new ButtonType(confirmText, ButtonBar.ButtonData.OK_DONE);
        Alert alert = create(owner, Alert.AlertType.CONFIRMATION, header, message);
        alert.getButtonTypes().setAll(ButtonType.CANCEL, confirm);
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == confirm;
    }

    private static void show(Window owner, Alert.AlertType type, String header, String message) {
        create(owner, type, header, message).showAndWait();
    }

    private static Alert create(Window owner, Alert.AlertType type, String header, String message) {
        Alert alert = new Alert(type);
        alert.initOwner(owner);
        alert.setTitle("MyTunes");
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.setGraphic(null);
        Theme.apply(alert);
        return alert;
    }
}
