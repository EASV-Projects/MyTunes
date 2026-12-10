package easvprojects.mytunes.gui.dialog;

import easvprojects.mytunes.be.Playlist;
import javafx.application.Platform;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.Objects;

/**
 * Shows a form to create a playlist or edit name and description.
 * Pass the entered data to the given save action.
 */
public class PlaylistDialog extends FormDialog {
    /**
     * Sets up the form with empty fields or the existing playlist data.
     *
     * @param owner the window that owns this dialog
     * @param existing the playlist to edit, or null to create a new one
     * @param saveAction the action used to save the entered data
     */
    public PlaylistDialog(Window owner, Playlist existing, SaveAction<PlaylistData> saveAction) {
        // Uses different title and button text for creating and editing.
        super(owner, existing == null ? "New playlist" : "Edit playlist", existing == null ? "Create" : "Save");

        // Uses the current name or empty text if there is no name.
        TextField playlistField = new TextField(Objects.requireNonNullElse(existing == null ? "" : existing.getName(), ""));
        playlistField.setPromptText("Enter playlist name");

        // Uses the current description or empty text if there is no description.
        TextArea descriptionField = new TextArea(Objects.requireNonNullElse(existing == null ? "" : existing.getDescription(), ""));
        descriptionField.setPromptText("Enter playlist description");

        // Places the labels and fields one below another, with 6 pixels between them.
        setForm(new VBox(6,
                formLabel("Playlist name"), playlistField,
                formLabel("Playlist description"), descriptionField));

        // When the user saves, takes the field text and passes it to the save action.
        onSave(() -> save(saveAction, new PlaylistData(playlistField.getText(), descriptionField.getText())));

        // Runs later on the JavaFX thread to focus the name field and select its text.
        Platform.runLater(() -> {
            playlistField.requestFocus();
            playlistField.selectAll();
        });
    }

    /**
     * Holds the entered name and description together for saving.
     *
     * @param name the entered playlist name
     * @param description the entered playlist description
     */
    public record PlaylistData(String name, String description) {
    }

}
