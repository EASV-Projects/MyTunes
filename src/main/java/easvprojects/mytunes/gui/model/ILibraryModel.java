package easvprojects.mytunes.gui.model;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Song;
import javafx.collections.ObservableList;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;


public interface ILibraryModel {

    ObservableList<Song> getSongs();

    ObservableList<Artist> getArtists();

    ObservableList<Album> getAlbums();

    //  loading

    ObservableList<Genre> getGenres();

    /**
     * Reloads artists, albums and genres from the database.
     */
    void loadCatalog() throws Exception;

    void showAllSongs() throws Exception;

    /**
     * Shows a list of songs found elsewhere, e.g. search results from {@link SearchModel}.
     */
    void showSongs(List<Song> found);

    void showSongsByArtist(Artist artist) throws Exception;

    void showSongsByAlbum(Album album) throws Exception;

    void showSongsByGenre(Genre genre) throws Exception;

    /**
     * Number of songs by an artist, for the browse tiles.
     */
    int countSongsByArtist(Artist artist) throws Exception;

    // ------------------------------------------------------------ songs

    /**
     * Number of songs in a genre, for the browse tiles.
     */
    int countSongsByGenre(Genre genre) throws Exception;

    void createSong(String title, Artist artist, Album album, List<Genre> genres,
                    Duration length, Path filePath) throws Exception;

    /**
     * Saves new values for an existing song, keeping its id.
     */
    void updateSong(Song song, String title, Artist artist, Album album, List<Genre> genres,
                    Duration length, Path filePath) throws Exception;

    // ------------------------------------------------------------ artists, albums, genres

    void deleteSong(Song song) throws Exception;

    void createArtist(String name) throws Exception;

    void renameArtist(Artist artist, String newName) throws Exception;

    void deleteArtist(Artist artist) throws Exception;

    void createAlbum(String name) throws Exception;

    void renameAlbum(Album album, String newName) throws Exception;

    void deleteAlbum(Album album) throws Exception;

    void createGenre(String name) throws Exception;

    void renameGenre(Genre genre, String newName) throws Exception;

    void deleteGenre(Genre genre) throws Exception;

}
