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

    BrowseKind(String title, String singular, String addText) {
        this.title = title;
        this.singular = singular;
        this.addText = addText;
    }
}
