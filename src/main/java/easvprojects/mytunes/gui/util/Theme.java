package easvprojects.mytunes.gui.util;

import javafx.scene.control.Dialog;
import javafx.scene.layout.Region;

import java.net.URL;
import java.util.Objects;

/**
 * Gives access to the app's stylesheet and small styling helpers,
 * so every window and dialog uses the same dark theme.
 */
public final class Theme {

    /**
     * URL of theme.css, ready to add to a Scene or DialogPane.
     */
    public static final String STYLESHEET = load("/css/theme.css");

    private Theme() {
    }

    /**
     * Styles a dialog with the app theme.
     */
    public static void apply(Dialog<?> dialog) {
        dialog.getDialogPane().getStylesheets().add(STYLESHEET);
    }

    /**
     * Creates an icon: an empty Region whose shape comes from theme.css.
     *
     * @param name the icon name, e.g. "play" for the CSS class icon-play
     */
    public static Region icon(String name) {
        Region icon = new Region();
        icon.getStyleClass().addAll("icon", "icon-" + name);
        return icon;
    }

    /**
     * Loads the URL of a stylesheet resource, failing clearly when it is missing.
     */
    private static String load(String path) {
        URL url = Objects.requireNonNull(Theme.class.getResource(path), "Missing stylesheet " + path);
        return url.toExternalForm();
    }
}
