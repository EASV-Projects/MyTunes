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

    /** switching pages. */

    /**
     * Shows the library's songs.
     */
    void showAllSongs();

    /**
     * Shows the given playlist's songs.
     */
    void showPlaylist(Playlist playlist);

    /**
     * Shows the songs by the given artist.
     */
    void showArtist(Artist artist);

    /**
     * Shows the songs on the given album.
     */
    void showAlbum(Album album);

    /**
     * Shows the songs that have the given genre.
     */
    void showGenre(Genre genre);

    /**
     * Shows the given catalog section (artists, albums or genres).
     */
    void showBrowse(BrowseKind kind);

    /**
     * Shows the search results for the given query.
     */
    void showSearchResults(String query);

    /**
     * True if the song page is on screen and shows this playlist / artist / album / genre.
     */
    boolean isShowing(Object item);

    /** actions owned by another part. */

    /**
     * Asks for a new playlist's name and description, saves it and opens it.
     *
     * @return the new playlist, or {@code null} if the dialog was cancelled
     */
    Playlist createPlaylist();

    /**
     * Asks for a new name and description and renames the playlist.
     */
    void editPlaylist(Playlist playlist);

    /**
     * Asks for confirmation and deletes the playlist.
     */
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

    /** something changed. */

    /**
     * A song was added, edited or deleted.
     */
    void songsChanged();

    /**
     * An artist, album or genre was renamed.
     */
    void catalogChanged();
}
