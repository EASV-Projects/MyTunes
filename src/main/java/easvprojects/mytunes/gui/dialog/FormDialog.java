package easvprojects.mytunes.gui.dialog;

import javafx.scene.control.Dialog;

/**
 * Base class for the app's input dialogs.
 * <p>
 * When the user clicks the save button, the dialog runs the save action
 * (which calls the BLL through a GUI model). If the BLL rejects the input,
 * its message is shown inside the dialog and the dialog stays open, so the
 * user can fix it without retyping everything.
 */
public abstract class FormDialog extends Dialog<Boolean> {

}
