package easvprojects.mytunes.gui.dialog;

import easvprojects.mytunes.gui.util.Theme;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Base class for the app's input dialogs.
 * <p>
 * When the user clicks the save button, the dialog runs the save action
 * (which calls the BLL through a GUI model). If the BLL rejects the input,
 * its message is shown inside the dialog and the dialog stays open, so the
 * user can fix it without retyping everything.
 */
public abstract class FormDialog extends Dialog<Boolean> {

    private final ButtonType saveButtonType;
    private final Label errorLabel = new Label();

    /**
     * Sets up the dialog window, the save button and the error label.
     *
     * @param owner    the window that owns this dialog
     * @param header   the dialog header
     * @param saveText the text on the save button
     */
    protected FormDialog(Window owner, String header, String saveText) {
        initOwner(owner);
        setTitle("MyTunes");
        setHeaderText(header);
        setGraphic(null);
        Theme.apply(this);

        saveButtonType = new ButtonType(saveText, ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveButtonType);
        setResultConverter(button -> button == saveButtonType);

        errorLabel.getStyleClass().add("form-error");
        errorLabel.setWrapText(true);
        errorLabel.setManaged(false);
        errorLabel.setVisible(false);
    }

    /**
     * Label shown above a form field.
     */
    protected static Label formLabel(String text) {
        Label label = new Label(text.toUpperCase());
        label.getStyleClass().add("form-label");
        return label;
    }

    /**
     * Calls a save action and turns its exceptions into a message for the dialog.
     * IllegalArgumentException comes from BLL validation, so its message is shown as is.
     */
    protected static <T> void save(SaveAction<T> action, T value) {
        try {
            action.save(value);
        } catch (IllegalArgumentException e) {
            throw new SaveFailed(e.getMessage());
        } catch (Exception e) {
            throw new SaveFailed("Could not save: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
        }
    }

    /**
     * Shows the dialog and returns true if it was saved.
     */
    public boolean showAndSave() {
        return showAndWait().orElse(false);
    }

    /**
     * Puts the form fields in the dialog, with room for an error message below them.
     */
    protected void setForm(Node form) {
        VBox content = new VBox(14, form, errorLabel);
        content.setPrefWidth(440);
        getDialogPane().setContent(content);
    }

    /**
     * Returns the dialog's save button.
     */
    protected Button getSaveButton() {
        return (Button) getDialogPane().lookupButton(saveButtonType);
    }

    /**
     * Runs {@code action} when the save button is clicked.
     * The dialog only closes if it succeeds.
     */
    protected void onSave(Runnable collectAndSave) {
        getSaveButton().addEventFilter(ActionEvent.ACTION, event -> {
            try {
                collectAndSave.run();
            } catch (SaveFailed failure) {
                showError(failure.getMessage());
                event.consume();   // keeps the dialog open
            }
        });
    }

    /**
     * Shows the save failure message below the form and grows the dialog for it.
     */
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
        getDialogPane().getScene().getWindow().sizeToScene();
    }

    /**
     * Something that saves and may fail, e.g. a call to a BLL manager.
     */
    @FunctionalInterface
    public interface SaveAction<T> {
        /**
         * Saves the given value.
         *
         * @param value the value to save
         * @throws Exception if saving failed
         */
        void save(T value) throws Exception;
    }

    /**
     * Thrown inside the dialog when saving failed; carries the message to show.
     */
    private static final class SaveFailed extends RuntimeException {
        /**
         * Creates the failure with the message to show.
         *
         * @param message the message to show to the user
         */
        SaveFailed(String message) {
            super(message);
        }
    }
}
