package easvprojects.mytunes.gui.control;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.gui.model.SearchModel;
import easvprojects.mytunes.gui.model.SearchModel.Category;
import easvprojects.mytunes.gui.model.SearchModel.Results;
import easvprojects.mytunes.gui.util.Avatars;
import easvprojects.mytunes.gui.util.Theme;
import easvprojects.mytunes.util.TimeFormatter;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * A search popup ("command palette") shown on top of the app.
 * <p>
 * The background is darkened and blurred, and results appear while typing,
 * grouped into songs, artists, albums and playlists. It works with the keyboard:
 * up / down to move, Enter to open, Esc to close.
 * <p>
 * The popup only shows results. What happens when one is opened is decided by
 * the {@link Listener} (the main controller).
 */
public class SearchPopup extends StackPane {

    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
    private static final int MAX_PER_GROUP = 5;
    private static final double AVATAR_SIZE = 30;
    private final SearchModel model;
    private final Node background;
    private final Listener listener;
    private final List<QuickAction> quickActions;
    private final VBox card = new VBox();
    private final TextField input = new TextField();
    private final ToggleGroup categoryGroup = new ToggleGroup();
    private final VBox resultsBox = new VBox();
    private final ScrollPane scroll = new ScrollPane(resultsBox);
    private final PauseTransition debounce = new PauseTransition(Duration.millis(120));
    /**
     * The rows that can be selected, in screen order.
     */
    private final List<Row> rows = new ArrayList<>();
    private int selectedIndex = -1;
    private Node focusBeforeOpening;

    /**
     * Builds the popup around the app layout behind it.
     *
     * @param model       the model that searches the library
     * @param background  the app layout behind the popup; it is blurred while the popup is open
     * @param listener    decides what happens when a result is opened
     * @param quickActions the shortcuts shown on the start page
     */
    public SearchPopup(SearchModel model, Node background, Listener listener, List<QuickAction> quickActions) {
        this.model = model;
        this.background = background;
        this.listener = listener;
        this.quickActions = List.copyOf(quickActions);

        getStyleClass().add("search-overlay");
        setVisible(false);
        // Clicking the dark area around the card closes the popup
        addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
            if (e.getPickResult().getIntersectedNode() == this) {
                hide();
            }
        });

        card.getStyleClass().add("search-card");
        card.setMaxWidth(660);
        card.setMaxHeight(560);
        card.getChildren().addAll(createHeader(), createChips(), divider(), createResults(), createFooter());
        StackPane.setAlignment(card, Pos.TOP_CENTER);
        StackPane.setMargin(card, new Insets(72, 24, 24, 24));
        getChildren().add(card);

        debounce.setOnFinished(e -> refresh());
        input.textProperty().addListener((obs, oldText, newText) -> debounce.playFromStart());
        input.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
    }

    /**
     * Returns the "artist · album" text shown under a song result.
     */
    private static String songDetails(Song song) {
        String artist = song.getArtist() == null ? "Unknown artist" : song.getArtist().getName();
        return song.getAlbum() == null ? artist : artist + " · " + song.getAlbum().getName();
    }

    /**
     * Wraps an icon in the square box used at the start of a row.
     */
    private static Node iconBox(String icon) {
        Region graphic = Theme.icon(icon);
        graphic.getStyleClass().add("icon-small");
        StackPane box = new StackPane(graphic);
        box.getStyleClass().add("search-icon-box");
        box.setMinSize(AVATAR_SIZE, AVATAR_SIZE);
        box.setMaxSize(AVATAR_SIZE, AVATAR_SIZE);
        return box;
    }

    /** open / close. */

    /**
     * Creates the small grey meta text at the end of a row.
     */
    private static Label meta(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("search-row-meta");
        return label;
    }

    /**
     * Creates the keyboard key badge, e.g. "ESC".
     */
    private static Label keyHint(String key) {
        Label label = new Label(key);
        label.getStyleClass().add("kbd");
        return label;
    }

    /**
     * Creates a "key + text" hint pair for the footer.
     */
    private static Node hint(String key, String text) {
        Label label = new Label(text);
        label.getStyleClass().add("search-footer-text");
        HBox hint = new HBox(6, keyHint(key), label);
        hint.setAlignment(Pos.CENTER_LEFT);
        return hint;
    }

    /**
     * Creates the horizontal line between sections.
     */
    private static Region divider() {
        Region line = new Region();
        line.getStyleClass().add("search-divider");
        return line;
    }

    /** layout. */

    /**
     * True while the popup is open.
     */
    public boolean isShowing() {
        return isVisible();
    }

    /**
     * Opens the popup with an empty search box.
     */
    public void show() {
        if (isShowing()) {
            input.requestFocus();
            return;
        }
        focusBeforeOpening = getScene() == null ? null : getScene().getFocusOwner();
        input.clear();
        categoryGroup.selectToggle(categoryGroup.getToggles().get(0));
        refresh();

        setVisible(true);
        background.setEffect(new GaussianBlur(6));
        animateIn();
        Platform.runLater(input::requestFocus);
    }

    /**
     * Closes the popup and restores the focus it had before.
     */
    public void hide() {
        if (!isShowing()) {
            return;
        }
        debounce.stop();
        setVisible(false);
        background.setEffect(null);
        if (focusBeforeOpening != null) {
            focusBeforeOpening.requestFocus();
        }
    }

    /**
     * Fades the popup in and grows the card to its full size.
     */
    private void animateIn() {
        FadeTransition fade = new FadeTransition(Duration.millis(140), this);
        fade.setFromValue(0);
        fade.setToValue(1);
        ScaleTransition scale = new ScaleTransition(Duration.millis(140), card);
        scale.setFromX(0.97);
        scale.setFromY(0.97);
        scale.setToX(1);
        scale.setToY(1);
        new ParallelTransition(fade, scale).play();
    }

    /**
     * Builds the search input line at the top of the card.
     */
    private Node createHeader() {
        input.getStyleClass().add("search-input");
        input.setPromptText("Search songs, artists, albums or playlists…");
        HBox.setHgrow(input, Priority.ALWAYS);

        HBox header = new HBox(12, Theme.icon("search"), input, keyHint("ESC"));
        header.getStyleClass().add("search-header");
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    /** results. */

    /**
     * Builds the category chips that filter the results.
     */
    private Node createChips() {
        Label lookingFor = new Label("I'm looking for…");
        lookingFor.getStyleClass().add("search-chips-label");

        HBox chips = new HBox(8, lookingFor,
                chip("All", null, Category.ALL),
                chip("Songs", "music", Category.SONGS),
                chip("Artists", "artist", Category.ARTISTS),
                chip("Albums", "album", Category.ALBUMS),
                chip("Playlists", "playlist", Category.PLAYLISTS));
        chips.getStyleClass().add("search-chips");
        chips.setAlignment(Pos.CENTER_LEFT);

        // One chip is always selected
        categoryGroup.selectedToggleProperty().addListener((obs, oldChip, newChip) -> {
            if (newChip == null) {
                categoryGroup.selectToggle(oldChip);
            } else {
                refresh();
                input.requestFocus();
            }
        });
        return chips;
    }

    /**
     * Creates one category chip, optionally with an icon.
     */
    private ToggleButton chip(String text, String icon, Category category) {
        ToggleButton chip = new ToggleButton(text);
        chip.getStyleClass().add("search-chip");
        chip.setUserData(category);
        chip.setToggleGroup(categoryGroup);
        chip.setFocusTraversable(false);
        if (icon != null) {
            Region graphic = Theme.icon(icon);
            graphic.getStyleClass().add("icon-small");
            chip.setGraphic(graphic);
        }
        return chip;
    }

    /**
     * Builds the scrollable area that holds the result rows.
     */
    private Node createResults() {
        resultsBox.getStyleClass().add("search-results");
        scroll.getStyleClass().add("search-scroll");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setFocusTraversable(false);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        return scroll;
    }

    /**
     * Builds the footer with the keyboard hints.
     */
    private Node createFooter() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label brand = new Label("MyTunes search");
        brand.getStyleClass().add("search-footer-text");

        HBox footer = new HBox(14,
                hint("↑ ↓", "to move"), hint("Enter", "to open"), hint("Esc", "to close"), spacer, brand);
        footer.getStyleClass().add("search-footer");
        footer.setAlignment(Pos.CENTER_LEFT);
        return footer;
    }

    /**
     * Returns the category the selected chip stands for.
     */
    private Category selectedCategory() {
        return categoryGroup.getSelectedToggle() == null
                ? Category.ALL : (Category) categoryGroup.getSelectedToggle().getUserData();
    }

    /**
     * Rebuilds the list for the current text and category.
     */
    private void refresh() {
        rows.clear();
        resultsBox.getChildren().clear();
        String query = input.getText() == null ? "" : input.getText().trim();

        if (query.isEmpty()) {
            showStartPage();
        } else {
            try {
                showResults(query, model.search(query, selectedCategory()));
            } catch (Exception e) {
                listener.searchFailed(e);
            }
        }
        select(rows.isEmpty() ? -1 : 0);
        scroll.setVvalue(0);
    }

    /** rows. */

    /**
     * Before typing: recent searches and quick actions.
     */
    private void showStartPage() {
        List<String> recent = model.getRecentSearches();
        if (!recent.isEmpty()) {
            addSection("Recent searches", recent.size());
            for (String text : recent) {
                addRow(iconBox("search"), text, null, null, () -> input.setText(text), false);
            }
        }
        addQuickActions(quickActions);
    }

    /**
     * Builds the result rows for the given search results, grouped by type.
     */
    private void showResults(String query, Results results) {
        if (results.isEmpty()) {
            Label none = new Label("No results for “" + query + "”");
            none.getStyleClass().add("search-empty");
            resultsBox.getChildren().add(none);
        }

        List<Song> songs = results.songs();
        if (!songs.isEmpty()) {
            addSection("Songs", songs.size());
            for (int i = 0; i < Math.min(songs.size(), MAX_PER_GROUP); i++) {
                Song song = songs.get(i);
                int index = i;
                addRow(Avatars.circle(song.getName(), AVATAR_SIZE), song.getName(), songDetails(song),
                        meta(TimeFormatter.format(song.getLength())),
                        () -> open(query, () -> listener.playSong(songs, index)), true);
            }
            if (songs.size() > MAX_PER_GROUP) {
                addRow(iconBox("music"), "See all " + songs.size() + " songs", "Show them in the song list", null,
                        () -> open(query, () -> listener.showAllSongs(query)), true);
            }
        }

        List<Artist> artists = results.artists();
        if (!artists.isEmpty()) {
            addSection("Artists", artists.size());
            for (Artist artist : artists.subList(0, Math.min(artists.size(), MAX_PER_GROUP))) {
                addRow(Avatars.circle(artist.getName(), AVATAR_SIZE), artist.getName(), "Artist", null,
                        () -> open(query, () -> listener.openArtist(artist)), true);
            }
        }

        List<Album> albums = results.albums();
        if (!albums.isEmpty()) {
            addSection("Albums", albums.size());
            for (Album album : albums.subList(0, Math.min(albums.size(), MAX_PER_GROUP))) {
                int count = album.getSongs() == null ? 0 : album.getSongs().size();
                addRow(Avatars.circle(album.getName(), AVATAR_SIZE), album.getName(), "Album",
                        meta(count == 1 ? "1 song" : count + " songs"),
                        () -> open(query, () -> listener.openAlbum(album)), true);
            }
        }

        List<Playlist> playlists = results.playlists();
        if (!playlists.isEmpty()) {
            addSection("Playlists", playlists.size());
            for (Playlist playlist : playlists.subList(0, Math.min(playlists.size(), MAX_PER_GROUP))) {
                String description = playlist.getDescription() == null || playlist.getDescription().isBlank()
                        ? "Playlist" : playlist.getDescription();
                addRow(iconBox("playlist"), playlist.getName(), description, null,
                        () -> open(query, () -> listener.openPlaylist(playlist)), true);
            }
        }

        // Quick actions whose name matches what was typed, e.g. "play" or "new"
        String lower = query.toLowerCase();
        addQuickActions(quickActions.stream().filter(a -> a.label().toLowerCase().contains(lower)).toList());
    }

    /**
     * Adds the given quick actions as a section.
     */
    private void addQuickActions(List<QuickAction> actions) {
        if (actions.isEmpty()) {
            return;
        }
        addSection("Quick actions", -1);
        for (QuickAction action : actions) {
            Node trailing = action.shortcut() == null ? null : keyHint(action.shortcut());
            addRow(iconBox(action.icon()), action.label(), null, trailing, () -> {
                hide();
                Platform.runLater(action.action());   // after the popup is gone, e.g. to open a dialog
            }, false);
        }
    }

    /**
     * Remembers the search, closes the popup and runs what the result does.
     */
    private void open(String query, Runnable action) {
        model.rememberSearch(query);
        hide();
        action.run();
    }

    /**
     * Adds the section heading (and the result count, when positive).
     */
    private void addSection(String title, int count) {
        Label label = new Label(title);
        label.getStyleClass().add("search-section-title");
        HBox section = new HBox(8, label);
        if (count >= 0) {
            Label number = new Label(String.valueOf(count));
            number.getStyleClass().add("search-section-count");
            section.getChildren().add(number);
        }
        section.getStyleClass().add("search-section");
        resultsBox.getChildren().add(section);
    }

    /**
     * Adds one selectable row to the results and wires up its selection.
     */
    private void addRow(Node leading, String title, String subtitle, Node trailing, Runnable action, boolean hasArrow) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("search-row-title");

        HBox text = new HBox(10, titleLabel);
        text.setAlignment(Pos.CENTER_LEFT);
        if (subtitle != null) {
            Label subtitleLabel = new Label(subtitle);
            subtitleLabel.getStyleClass().add("search-row-subtitle");
            text.getChildren().add(subtitleLabel);
        }
        HBox.setHgrow(text, Priority.ALWAYS);
        text.setMinWidth(0);

        HBox box = new HBox(12, leading, text);
        box.getStyleClass().add("search-row");
        box.setAlignment(Pos.CENTER_LEFT);
        if (trailing != null) {
            box.getChildren().add(trailing);
        }
        if (hasArrow) {
            Label enter = new Label("↵");
            enter.getStyleClass().add("search-row-enter");
            box.getChildren().add(enter);
        }

        Row row = new Row(box, action);
        int index = rows.size();
        rows.add(row);
        // Mouse *moved*, not entered: new results appearing under a resting mouse must not
        // steal the keyboard selection
        box.setOnMouseMoved(e -> {
            if (selectedIndex != index) {
                select(index);
            }
        });
        box.setOnMouseClicked(e -> row.action().run());
        resultsBox.getChildren().add(box);
    }

    /** small pieces. */

    /**
     * Moves the highlighted row to the given index.
     */
    private void select(int index) {
        if (selectedIndex >= 0 && selectedIndex < rows.size()) {
            rows.get(selectedIndex).node().pseudoClassStateChanged(SELECTED, false);
        }
        selectedIndex = index;
        if (index >= 0 && index < rows.size()) {
            rows.get(index).node().pseudoClassStateChanged(SELECTED, true);
        }
    }

    /**
     * Handles the arrow keys, Enter and Esc on the search input.
     */
    private void onKeyPressed(KeyEvent e) {
        switch (e.getCode()) {
            case DOWN -> move(1);
            case UP -> move(-1);
            case ENTER -> {
                if (selectedIndex >= 0 && selectedIndex < rows.size()) {
                    rows.get(selectedIndex).action().run();
                }
            }
            case ESCAPE -> hide();
            default -> {
                return;   // let the text field handle every other key
            }
        }
        e.consume();
    }

    /**
     * Moves the selection one place, wrapping around at the ends.
     */
    private void move(int step) {
        if (rows.isEmpty()) {
            return;
        }
        select(Math.floorMod(selectedIndex + step, rows.size()));
        scrollIntoView(rows.get(selectedIndex).node());
    }

    /**
     * Scrolls just enough to show the selected row.
     */
    private void scrollIntoView(Node node) {
        double contentHeight = resultsBox.getBoundsInLocal().getHeight();
        double viewportHeight = scroll.getViewportBounds().getHeight();
        if (contentHeight <= viewportHeight) {
            return;
        }
        Bounds bounds = node.getBoundsInParent();
        double top = scroll.getVvalue() * (contentHeight - viewportHeight);
        if (bounds.getMinY() < top) {
            scroll.setVvalue(bounds.getMinY() / (contentHeight - viewportHeight));
        } else if (bounds.getMaxY() > top + viewportHeight) {
            scroll.setVvalue((bounds.getMaxY() - viewportHeight) / (contentHeight - viewportHeight));
        }
    }

    /**
     * What to do when the user opens a result.
     */
    public interface Listener {
        /**
         * Plays the given song from a list of search results.
         */
        void playSong(List<Song> songs, int index);

        /**
         * Opens the artist page.
         */
        void openArtist(Artist artist);

        /**
         * Opens the album page.
         */
        void openAlbum(Album album);

        /**
         * Opens the playlist page.
         */
        void openPlaylist(Playlist playlist);

        /**
         * Show every song matching the query in the main song list.
         */
        void showAllSongs(String query);

        /**
         * Shows that the search failed.
         */
        void searchFailed(Exception e);
    }

    /**
     * A shortcut shown under "Quick actions", e.g. "Add song".
     */
    public record QuickAction(String label, String icon, String shortcut, Runnable action) {
    }

    /**
     * One selectable line in the results.
     */
    private record Row(HBox node, Runnable action) {
    }
}
