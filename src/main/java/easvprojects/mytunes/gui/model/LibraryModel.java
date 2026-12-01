package easvprojects.mytunes.gui.model;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Song;
import javafx.collections.ObservableList;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/**
 * GUI model for the music library: songs, artists, albums and genres.
 * <p>
 * It holds the observable lists the views show, and passes every change on to
 * the BLL managers. It contains no business rules itself: validation errors from
 * the managers (IllegalArgumentException) are thrown on to the controller.
 */
public class LibraryModel implements ILibraryModel {
    /**
     * @return
     */
    @Override
    public ObservableList<Song> getSongs() {
        return null;
    }

    /**
     * @return
     */
    @Override
    public ObservableList<Artist> getArtists() {
        return null;
    }

    /**
     * @return
     */
    @Override
    public ObservableList<Album> getAlbums() {
        return null;
    }

    /**
     * @return
     */
    @Override
    public ObservableList<Genre> getGenres() {
        return null;
    }

    /**
     * Reloads artists, albums and genres from the database.
     */
    @Override
    public void loadCatalog() throws Exception {

    }

    /**
     * @throws Exception
     */
    @Override
    public void showAllSongs() throws Exception {

    }

    /**
     * Shows a list of songs found elsewhere, e.g. search results from {@link SearchModel}.
     *
     * @param found
     */
    @Override
    public void showSongs(List<Song> found) {

    }

    /**
     * @param artist
     * @throws Exception
     */
    @Override
    public void showSongsByArtist(Artist artist) throws Exception {

    }

    /**
     * @param album
     * @throws Exception
     */
    @Override
    public void showSongsByAlbum(Album album) throws Exception {

    }

    /**
     * @param genre
     * @throws Exception
     */
    @Override
    public void showSongsByGenre(Genre genre) throws Exception {

    }

    /**
     * Number of songs by an artist, for the browse tiles.
     *
     * @param artist
     */
    @Override
    public int countSongsByArtist(Artist artist) throws Exception {
        return 0;
    }

    /**
     * Number of songs in a genre, for the browse tiles.
     *
     * @param genre
     */
    @Override
    public int countSongsByGenre(Genre genre) throws Exception {
        return 0;
    }

    /**
     * @param title
     * @param artist
     * @param album
     * @param genres
     * @param length
     * @param filePath
     * @throws Exception
     */
    @Override
    public void createSong(String title, Artist artist, Album album, List<Genre> genres, Duration length, Path filePath) throws Exception {

    }

    /**
     * Saves new values for an existing song, keeping its id.
     *
     * @param song
     * @param title
     * @param artist
     * @param album
     * @param genres
     * @param length
     * @param filePath
     */
    @Override
    public void updateSong(Song song, String title, Artist artist, Album album, List<Genre> genres, Duration length, Path filePath) throws Exception {

    }

    /**
     * @param song
     * @throws Exception
     */
    @Override
    public void deleteSong(Song song) throws Exception {

    }

    /**
     * @param name
     * @throws Exception
     */
    @Override
    public void createArtist(String name) throws Exception {

    }

    /**
     * @param artist
     * @param newName
     * @throws Exception
     */
    @Override
    public void renameArtist(Artist artist, String newName) throws Exception {

    }

    /**
     * @param artist
     * @throws Exception
     */
    @Override
    public void deleteArtist(Artist artist) throws Exception {

    }

    /**
     * @param name
     * @throws Exception
     */
    @Override
    public void createAlbum(String name) throws Exception {

    }

    /**
     * @param album
     * @param newName
     * @throws Exception
     */
    @Override
    public void renameAlbum(Album album, String newName) throws Exception {

    }

    /**
     * @param album
     * @throws Exception
     */
    @Override
    public void deleteAlbum(Album album) throws Exception {

    }

    /**
     * @param name
     * @throws Exception
     */
    @Override
    public void createGenre(String name) throws Exception {

    }

    /**
     * @param genre
     * @param newName
     * @throws Exception
     */
    @Override
    public void renameGenre(Genre genre, String newName) throws Exception {

    }

    /**
     * @param genre
     * @throws Exception
     */
    @Override
    public void deleteGenre(Genre genre) throws Exception {

    }
}
