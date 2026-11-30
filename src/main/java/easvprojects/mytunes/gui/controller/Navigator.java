package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Playlist;

/**
 * What the part controllers (sidebar, song list, browse page, player bar) can ask
 * the main window to do. {@link MainController} implements it.
 * <p>
 * This keeps the part controllers independent: none of them knows about the others,
 * they only talk to the Navigator, and MainController decides who handles what.
 */
interface Navigator {

    // ------------------------------------------------------------ switching pages

    void showAllSongs();

    void showPlaylist(Playlist playlist);

    void showArtist(Artist artist);

    void showAlbum(Album album);

    void showGenre(Genre genre);

    void showBrowse(BrowseKind kind);

    void showSearchResults(String query);

    /**
     * True if the song page is on screen and shows this playlist / artist / album / genre.
     */
    boolean isShowing(Object item);

    // ------------------------------------------------------------ actions owned by another part

    /**
     * Asks for a new playlist and opens it. Returns it, or null if cancelled.
     */
    Playlist createPlaylist();

    void editPlaylist(Playlist playlist);

    void deletePlaylist(Playlist playlist);

    /**
     * Renames an artist, album or genre.
     */
    void editCatalogItem(Object item);

    /**
     * Deletes an artist, album or genre.
     */
    void deleteCatalogItem(Object item);

    /**
     * Starts playing the song list on screen (used when play is pressed and nothing is playing).
     */
    void playSongList();

    // ------------------------------------------------------------ something changed

    /**
     * A song was added, edited or deleted.
     */
    void songsChanged();

    /**
     * An artist, album or genre was renamed.
     */
    void catalogChanged();
}
