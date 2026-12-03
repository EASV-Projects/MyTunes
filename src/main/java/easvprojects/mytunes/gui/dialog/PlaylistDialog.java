package easvprojects.mytunes.gui.dialog;

import easvprojects.mytunes.be.Playlist;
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

    public PlaylistDialog(Window owner, Playlist existing, SaveAction<PlaylistData>saveAction){
        super(owner, existing == null ? "New playlist" : "Edit playlist", existing == null ? "Create" : "Save");

        TextField playlistField = new TextField(Objects.requireNonNullElse(existing== null ? "":existing.getName(), ""));
        playlistField.setPromptText("Enter playlist name");

        TextArea descriptionField = new TextArea(Objects.requireNonNullElse(existing == null ? "": existing.getDescription(),""));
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
