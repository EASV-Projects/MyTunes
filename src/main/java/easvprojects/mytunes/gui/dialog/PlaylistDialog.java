package easvprojects.mytunes.gui.dialog;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.Objects;

/**
 * Creates a new playlist, or edits the name and description of an existing one.
 */
public class PlaylistDialog extends FormDialog {
    public record PlaylistData(String name, String description){} // Groups the playlist name and description for saving

    public PlaylistDialog(Window owner, String header, String saveText, String name, String description, SaveAction<PlaylistData> saveAction){
        super(owner, header, saveText);

        TextField playlistField = new TextField(Objects.requireNonNullElse(name, ""));
        playlistField.setPromptText("Enter playlist name");

        TextArea descriptionField = new TextArea(Objects.requireNonNullElse(description,""));
        descriptionField.setPromptText("Enter playlist description");

        setForm(new VBox(6,
                formLabel("Playlist name"), playlistField,
                formLabel("Playlist description"), descriptionField));
        
        onSave(()-> save(saveAction, new PlaylistData(playlistField.getText(), descriptionField.getText())));

        Platform.runLater(() -> {
                    playlistField.requestFocus();
                    playlistField.selectAll();
               });
    }

}
