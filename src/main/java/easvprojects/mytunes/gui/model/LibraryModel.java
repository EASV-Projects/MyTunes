package easvprojects.mytunes.gui.model;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Artist;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.bll.AlbumManager;
import easvprojects.mytunes.bll.ArtistManager;
import easvprojects.mytunes.bll.GenreManager;
import easvprojects.mytunes.bll.SongManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * GUI model for the music library: songs, artists, albums and genres.
 * <p>
 * It holds the observable lists the views show, and passes every change on to
 * the BLL managers. It contains no business rules itself: validation errors from
 * the managers (IllegalArgumentException) are thrown on to the controller.
 */
public class LibraryModel implements ILibraryModel {
    private final ObservableList<Song> allSongs = FXCollections.observableArrayList();
    private final ObservableList<Artist> allArtists = FXCollections.observableArrayList();
    private final ObservableList<Album> allAlbums = FXCollections.observableArrayList();
    private final ObservableList<Genre> allGenres = FXCollections.observableArrayList();
    private final ArtistManager artistManager;
    private final AlbumManager albumManager;
    private final GenreManager genreManager;
    private final SongManager songManager;

    public LibraryModel(ArtistManager artistManager, AlbumManager albumManager, GenreManager genreManager, SongManager songManager){
        this.artistManager = artistManager;
        this.albumManager = albumManager;
        this.genreManager = genreManager;
        this.songManager = songManager;
    }

    @Override
    public ObservableList<Song> getSongs() {
        return allSongs;
    }

    /**
     * @return
     */
    @Override
    public ObservableList<Artist> getArtists() {
        return allArtists;
    }

    /**
     * @return
     */
    @Override
    public ObservableList<Album> getAlbums() {
        return allAlbums;
    }

    /**
     * @return
     */
    @Override
    public ObservableList<Genre> getGenres() {
        return allGenres;
    }

    /**
     * Reloads artists, albums and genres from the database.
     */
    @Override
    public void loadCatalog() throws Exception {
        allArtists.setAll(artistManager.getAllArtists());
        allAlbums.setAll(albumManager.getAllAlbums());
        allGenres.setAll(genreManager.getAllGenres());
    }

    /**
     * @throws Exception
     */
    @Override
    public void showAllSongs() throws Exception {
        allSongs.setAll(songManager.getSongs());
    }

    /**
     * Shows a list of songs found elsewhere, e.g. search results from {@link SearchModel}.
     *
     * @param found
     */
    @Override
    public void showSongs(List<Song> found) {
        allSongs.setAll(found);
    }

    /**
     * @param artist
     * @throws Exception
     */
    @Override
    public void showSongsByArtist(Artist artist) throws Exception {
        allSongs.setAll(songManager.getSongsByArtist(artist));
    }

    /**
     * @param album
     * @throws Exception
     */
    @Override
    public void showSongsByAlbum(Album album) throws Exception {
        allSongs.setAll(songManager.getSongsByAlbum(album));
    }

    /**
     * @param genre
     * @throws Exception
     */
    @Override
    public void showSongsByGenre(Genre genre) throws Exception {
        allSongs.setAll(songManager.getSongsByGenre(genre));
    }

    /**
     * Number of songs by an artist, for the browse tiles.
     *
     * @param artist
     */
    @Override
    public int countSongsByArtist(Artist artist) throws Exception {
        return songManager.getSongsByArtist(artist).size();
    }

    /**
     * Number of songs in a genre, for the browse tiles.
     *
     * @param genre
     */
    @Override
    public int countSongsByGenre(Genre genre) throws Exception {
        return songManager.getSongsByGenre(genre).size();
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
        songManager.createSong(title,artist,album,genres,length,filePath);
        showAllSongs();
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
        Song updatedSong = new Song(song.getId(), title, artist, album, genres, length, filePath);
        songManager.updateSong(updatedSong);
        showAllSongs();
    }

    /**
     * @param song
     * @throws Exception
     */
    @Override
    public void deleteSong(Song song) throws Exception {
        songManager.deleteSong(song);
        showAllSongs();
    }

    /**
     * @param name
     * @throws Exception
     */
    @Override
    public void createArtist(String name) throws Exception {
        artistManager.createArtist(name);
        loadCatalog();
    }

    /**
     * @param artist
     * @param newName
     * @throws Exception
     */
    @Override
    public void renameArtist(Artist artist, String newName) throws Exception {
        Artist updateArtist = new Artist(artist.getId(), newName);
        artistManager.updateArtist(updateArtist);
        loadCatalog();
        showAllSongs();
    }

    /**
     * @param artist
     * @throws Exception
     */
    @Override
    public void deleteArtist(Artist artist) throws Exception {
        artistManager.deleteArtist(artist);
        loadCatalog();
        showAllSongs();
    }

    /**
     * @param name
     * @throws Exception
     */
    @Override
    public void createAlbum(String name) throws Exception {
        albumManager.createAlbum(name, new ArrayList<Genre>());
        loadCatalog();
    }

    /**
     * @param album
     * @param newName
     * @throws Exception
     */
    @Override
    public void renameAlbum(Album album, String newName) throws Exception {
        Album updatedAlbum = new Album(album.getId(), newName, album.getGenres(), album.getSongs());
        albumManager.updateAlbum(updatedAlbum);
        loadCatalog();
        showAllSongs();
    }

    /**
     * @param album
     * @throws Exception
     */
    @Override
    public void deleteAlbum(Album album) throws Exception {
        albumManager.deleteAlbum(album);
        loadCatalog();
        showAllSongs();
    }

    /**
     * @param name
     * @throws Exception
     */
    @Override
    public void createGenre(String name) throws Exception {
        genreManager.createGenre(name);
        loadCatalog();
    }

    /**
     * @param genre
     * @param newName
     * @throws Exception
     */
    @Override
    public void renameGenre(Genre genre, String newName) throws Exception {
        Genre updatedGenre = new Genre(genre.getId(), newName);
        genreManager.updateGenre(updatedGenre);
        loadCatalog();
        showAllSongs();
    }

    /**
     * @param genre
     * @throws Exception
     */
    @Override
    public void deleteGenre(Genre genre) throws Exception {
        genreManager.deleteGenre(genre);
        loadCatalog();
        showAllSongs();
    }
}
