package easvprojects.mytunes.gui.dialog;

import javafx.application.Platform;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.Objects;


public class NameDialog extends FormDialog {

    public NameDialog(Window owner, String header, String saveText, String fieldLabel, String initialName, SaveAction<String> saveAction) {
        super(owner, header, saveText);

        TextField nameField = new TextField(Objects.requireNonNullElse(initialName, ""));
        nameField.setPromptText(fieldLabel);

        setForm(new VBox(6, formLabel(fieldLabel), nameField));
        onSave(() -> save(saveAction, nameField.getText()));

        Platform.runLater(() -> {
            nameField.requestFocus();
            nameField.selectAll();
        });
    }
}