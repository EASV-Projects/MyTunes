package easvprojects.mytunes.gui.dialog;

import javafx.application.Platform;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;


public class NameDialog extends FormDialog {

    TextField fieldLabel = new TextField();


    public NameDialog(Window owner, String header, String saveText, String initialName, SaveAction<String> saveAction) {
        super(owner, header, saveText);

        fieldLabel.setPromptText("Name");
        if (initialName != null) {
            fieldLabel.setText(initialName);
        }

        setForm(new VBox(6, formLabel("Name"), fieldLabel));
        onSave(() -> save(saveAction, fieldLabel.getText()));


        Platform.runLater(() -> {
            fieldLabel.requestFocus();
            fieldLabel.selectAll();
        });
    }
}