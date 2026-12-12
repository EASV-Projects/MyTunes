package easvprojects.mytunes.gui.util;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/**
 * Colourful circles with initials, used as "cover art" for artists, albums,
 * genres.
 */
public final class Avatars {

    private static final String[][] GRADIENTS = {
            {"#f43f5e", "#a855f7"},
            {"#06b6d4", "#6366f1"},
            {"#22c55e", "#0ea5e9"},
            {"#f97316", "#ef4444"},
            {"#eab308", "#ec4899"},
            {"#8b5cf6", "#3b82f6"},
            {"#14b8a6", "#84cc16"},
    };

    /**
     * Number of hero-N gradient classes in theme.css.
     */
    private static final int HERO_STYLES = 4;

    private Avatars() {
    }

    /**
     * Creates a round avatar of the given size for {@code name}.
     */
    public static StackPane circle(String name, double size) {
        StackPane avatar = new StackPane();
        avatar.setMinSize(size, size);
        avatar.setPrefSize(size, size);
        avatar.setMaxSize(size, size);
        avatar.setAlignment(Pos.CENTER);
        avatar.getChildren().add(createInitialsLabel(name, size));
        paint(avatar, name, size);
        return avatar;
    }

    /**
     * Re-colours an existing avatar for a new name (used by the player bar).
     */
    public static void update(StackPane avatar, String name) {
        double size = avatar.getPrefWidth();
        avatar.getChildren().setAll(createInitialsLabel(name, size));
        paint(avatar, name, size);
    }

    /**
     * Returns the CSS class (hero-0 ... hero-3) for a banner about {@code name}.
     */
    public static String heroStyleClass(String name) {
        return "hero-" + Math.floorMod(safe(name).hashCode(), HERO_STYLES);
    }

    /**
     * Returns up to two initials, e.g. "Abbey Road" gives "AR".
     */
    public static String initials(String name) {
        String[] words = safe(name).trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty() && Character.isLetterOrDigit(word.charAt(0))) {
                initials.append(Character.toUpperCase(word.charAt(0)));
            }
            if (initials.length() == 2) {
                break;
            }
        }
        return initials.isEmpty() ? "♪" : initials.toString();
    }

    /**
     * Creates the initials label, sized for the avatar.
     */
    private static Label createInitialsLabel(String name, double size) {
        Label label = new Label(initials(name));
        label.getStyleClass().add("avatar-text");
        label.setStyle("-fx-font-size: " + Math.round(size * 0.34) + "px;");
        return label;
    }

    /**
     * Paints the avatar's background with a gradient that depends on the name.
     */
    private static void paint(StackPane avatar, String name, double size) {
        String[] colours = GRADIENTS[Math.floorMod(safe(name).hashCode(), GRADIENTS.length)];
        avatar.setStyle("-fx-background-color: linear-gradient(to bottom right, " + colours[0] + ", " + colours[1] + ");"
                + "-fx-background-radius: " + size / 2 + "px;");
    }

    /**
     * Turns a null name into an empty string.
     */
    private static String safe(String name) {
        return name == null ? "" : name;
    }
}
