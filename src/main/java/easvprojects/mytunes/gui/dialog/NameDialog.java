package easvprojects.mytunes.gui.dialog;

import javafx.application.Platform;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;


public class NameDialog extends FormDialog {

    private final TextField nameField = new TextField();


    public NameDialog(Window owner, String header, String saveText, String initialName, SaveAction<String> saveAction) {
        super(owner, header, saveText);

        nameField.setPromptText("Name");
        if (initialName != null) {
            nameField.setText(initialName);
        }

        setForm(new VBox(6, formLabel("Name"), nameField));
        onSave(() -> save(saveAction, nameField.getText()));

        Platform.runLater(nameField::requestFocus);
    }
}