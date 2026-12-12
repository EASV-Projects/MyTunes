package easvprojects.mytunes.gui.dialog;

import javafx.application.Platform;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.Objects;

/**
 * Dialog used for entering or editing a name.
 */
public class NameDialog extends FormDialog {

    /**
     * Creates the dialog with a title, input field, and save action.
     *
     * @param owner       the window that owns this dialog
     * @param header      the dialog header, e.g. "New playlist"
     * @param saveText    the text on the save button
     * @param fieldLabel  the label and prompt above the input field
     * @param initialName the text to start with, or null for an empty field
     * @param saveAction  the action used to save the entered name
     */
    public NameDialog(Window owner, String header, String saveText, String fieldLabel, String initialName, SaveAction<String> saveAction) {
        super(owner, header, saveText);

        TextField nameField = new TextField(Objects.requireNonNullElse(initialName, "")); // Input field containing the initial name.
        nameField.setPromptText(fieldLabel); // Shows a hint describing what the user should enter.

        setForm(new VBox(6, formLabel(fieldLabel), nameField)); // Adds the label and input field to the dialog.
        onSave(() -> save(saveAction, nameField.getText())); // Passes the entered name to the save action.

        // Sets focus to the input field and selects its content when the dialog opens.
        Platform.runLater(() -> {
            nameField.requestFocus();
            nameField.selectAll();
        });
    }
}