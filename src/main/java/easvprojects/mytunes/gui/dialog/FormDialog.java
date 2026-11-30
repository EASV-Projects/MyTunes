package easvprojects.mytunes.gui.dialog;

import easvprojects.mytunes.gui.util.Theme;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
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

    /** Something that saves and may fail, e.g. a call to a BLL manager. */
    @FunctionalInterface
    public interface SaveAction<T> {
        void save(T value) throws Exception;
    }

    private final ButtonType saveButtonType;
    private final Label errorLabel = new Label();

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

    /** Shows the dialog and returns true if it was saved. */
    public boolean showAndSave() {
        return showAndWait().orElse(false);
    }

    /** Puts the form fields in the dialog, with room for an error message below them. */
    protected void setForm(Node form) {
        VBox content = new VBox(14, form, errorLabel);
        content.setPrefWidth(440);
        getDialogPane().setContent(content);
    }

    /** Label shown above a form field. */
    protected static Label formLabel(String text) {
        Label label = new Label(text.toUpperCase());
        label.getStyleClass().add("form-label");
        return label;
    }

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

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setManaged(true);
        errorLabel.setVisible(true);
        getDialogPane().getScene().getWindow().sizeToScene();
    }

    /** Thrown inside the dialog when saving failed; carries the message to show. */
    private static final class SaveFailed extends RuntimeException {
        SaveFailed(String message) {
            super(message);
        }
    }
}
