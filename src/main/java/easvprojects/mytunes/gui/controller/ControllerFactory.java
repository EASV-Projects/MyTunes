package easvprojects.mytunes.gui.controller;

import javafx.util.Callback;

/**
 * Creates the controllers for FXMLLoader, giving each one only the models it needs.
 * <p>
 * The FXMLLoader also uses this factory for every fx:include, so the part
 * controllers get their models the same way as MainController.
 */
public class ControllerFactory implements Callback<Class<?>, Object> {

}
