package easvprojects.mytunes.gui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Example controller from the JavaFX project template, not used by MyTunes views.
 */
public class HelloController {
    @FXML
    private Label welcomeText;

    /**
     * Sets the welcome label when the hello button is clicked.
     */
    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
