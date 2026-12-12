package easvprojects.mytunes.gui.controller;

/**
 * The three kinds of things the browse page can show.
 */
enum BrowseKind {
    ARTISTS("Artists", "artist", "NEW ARTIST"),
    ALBUMS("Albums", "album", "NEW ALBUM"),
    GENRES("Genres", "genre", "NEW GENRE");

    /**
     * Page heading, e.g. "Artists".
     */
    final String title;
    /**
     * One of them, e.g. "artist".
     */
    final String singular;
    /**
     * Text on the add button.
     */
    final String addText;

    /**
     * Saves the text shown on the page for this kind.
     *
     * @param title   the page heading, e.g. "Artists"
     * @param singular the singular word, e.g. "artist"
     * @param addText the text on the add button
     */
    BrowseKind(String title, String singular, String addText) {
        this.title = title;
        this.singular = singular;
        this.addText = addText;
    }
}
