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
 * Holds songs, artists, albums and genres for the views.
 * Uses managers to read and save data.
 * The views can follow changes in its observable lists.
 */
public class LibraryModel {
    private final ObservableList<Song> Songs = FXCollections.observableArrayList();
    private final ObservableList<Artist> Artists = FXCollections.observableArrayList();
    private final ObservableList<Album> Albums = FXCollections.observableArrayList();
    private final ObservableList<Genre> Genres = FXCollections.observableArrayList();
    private final ArtistManager artistManager;
    private final AlbumManager albumManager;
    private final GenreManager genreManager;
    private final SongManager songManager;

    /**
     * Creates a library model with the given managers.
     *
     * @param artistManager the manager for artist data
     * @param albumManager the manager for album data
     * @param genreManager the manager for genre data
     * @param songManager the manager for song data
     */
    public LibraryModel(ArtistManager artistManager, AlbumManager albumManager, GenreManager genreManager, SongManager songManager) {
        this.artistManager = artistManager;
        this.albumManager = albumManager;
        this.genreManager = genreManager;
        this.songManager = songManager;
    }

    /**
     * Returns the songs shown on the song page.
     */
    public ObservableList<Song> getSongs() {
        return Songs;
    }

    /**
     * Returns the artists in the library.
     */
    public ObservableList<Artist> getArtists() {
        return Artists;
    }

    /**
     * Returns the albums in the library.
     */
    public ObservableList<Album> getAlbums() {
        return Albums;
    }

    /**
     * Returns the genres in the library.
     */
    public ObservableList<Genre> getGenres() {
        return Genres;
    }

    /**
     * Reloads the artist, album and genre lists using the managers.
     *
     * @throws Exception if the catalog lists could not be loaded
     */
    public void loadCatalog() throws Exception {
        Artists.setAll(artistManager.getAllArtists());
        Albums.setAll(albumManager.getAllAlbums());
        Genres.setAll(genreManager.getAllGenres());
    }

    /**
     * Loads all songs into the song list shown in the view.
     *
     * @throws Exception if the songs could not be loaded
     */
    public void showAllSongs() throws Exception {
        Songs.setAll(songManager.getSongs());
    }

    /**
     * Replaces the shown songs with the given list, such as search results.
     *
     * @param found the songs to show
     */
    public void showSongs(List<Song> found) {
        Songs.setAll(found);
    }

    /**
     * Shows only songs by artist.
     *
     * @param artist the artist to use
     * @throws Exception if the songs could not be loaded
     */
    public void showSongsByArtist(Artist artist) throws Exception {
        Songs.setAll(songManager.getSongsByArtist(artist));
    }

    /**
     * Shows only songs from album.
     *
     * @param album the album to use
     * @throws Exception if the songs could not be loaded
     */
    public void showSongsByAlbum(Album album) throws Exception {
        Songs.setAll(songManager.getSongsByAlbum(album));
    }

    /**
     * Shows only songs by genre.
     *
     * @param genre the genre to use
     * @throws Exception if the songs could not be loaded
     */
    public void showSongsByGenre(Genre genre) throws Exception {
        Songs.setAll(songManager.getSongsByGenre(genre));
    }

    /**
     * Returns the number of songs by artist.
     *
     * @param artist the artist to use
     * @return the number of matching songs
     * @throws Exception if the songs could not be read
     */
    public int countSongsByArtist(Artist artist) throws Exception {
        return songManager.getSongsByArtist(artist).size();
    }

    /**
     * Returns the number of songs by genre.
     *
     * @param genre the genre to use
     * @return the number of matching songs
     * @throws Exception if the songs could not be read
     */
    public int countSongsByGenre(Genre genre) throws Exception {
        return songManager.getSongsByGenre(genre).size();
    }

    /**
     * Saves a new song and reloads the list to show all songs.
     *
     * @param title the song title
     * @param artist the artist to use
     * @param album the album to use
     * @param genres the song genres
     * @param length the song duration
     * @param filePath the path to the music file
     * @throws Exception if the song could not be saved or the song list could not be reloaded
     */
    public void createSong(String title, Artist artist, Album album, List<Genre> genres, Duration length, Path filePath) throws Exception {
        songManager.createSong(title, artist, album, genres, length, filePath);
        showAllSongs();
    }


    /**
     * Saves the changed song with the same id and reloads all songs.
     *
     * @param song the song to change or delete
     * @param title the song title
     * @param artist the artist to use
     * @param album the album to use
     * @param genres the song genres
     * @param length the song duration
     * @param filePath the path to the music file
     * @throws Exception if the song could not be updated or the song list could not be reloaded
     */
    public void updateSong(Song song, String title, Artist artist, Album album, List<Genre> genres, Duration length, Path filePath) throws Exception {
        Song updatedSong = new Song(song.getId(), title, artist, album, genres, length, filePath);
        songManager.updateSong(updatedSong);
        showAllSongs();
    }


    /**
     * Deletes the song through the manager and reloads all songs.
     *
     * @param song the song to change or delete
     * @throws Exception if the song could not be deleted or the song list could not be reloaded
     */
    public void deleteSong(Song song) throws Exception {
        songManager.deleteSong(song);
        showAllSongs();
    }

    /**
     * Saves a new artist and reloads the catalog lists.
     *
     * @param name the new name
     * @throws Exception if the change could not be saved or the shown data could not be reloaded
     */
    public void createArtist(String name) throws Exception {
        artistManager.createArtist(name);
        loadCatalog();
    }

    /**
     * Saves the artists new name with the same id.
     * Reloads the catalog lists and all songs.
     *
     * @param artist the artist to use
     * @param newName the new name
     * @throws Exception if the change could not be saved or the shown data could not be reloaded
     */
    public void renameArtist(Artist artist, String newName) throws Exception {
        Artist updateArtist = new Artist(artist.getId(), newName);
        artistManager.updateArtist(updateArtist);
        loadCatalog();
        showAllSongs();
    }

    /**
     * Delete artist through the manager.
     * Reload the catalog lists and all songs.
     *
     * @param artist the artist to use
     * @throws Exception if the change could not be saved or the shown data could not be reloaded
     */
    public void deleteArtist(Artist artist) throws Exception {
        artistManager.deleteArtist(artist);
        loadCatalog();
        showAllSongs();
    }

    /**
     * Saves new album with an empty genre list and reloads the catalog lists.
     *
     * @param name the new name
     * @throws Exception if the change could not be saved or the shown data could not be reloaded
     */
    public void createAlbum(String name) throws Exception {
        albumManager.createAlbum(name, new ArrayList<Genre>());
        loadCatalog();
    }

    /**
     * Saves the albums new name, keep id, genres and songs.
     * Reload the catalog lists and all songs.
     *
     * @param album the album to use
     * @param newName the new name
     * @throws Exception if the change could not be saved or the shown data could not be reloaded
     */
    public void renameAlbum(Album album, String newName) throws Exception {
        Album updatedAlbum = new Album(album.getId(), newName, album.getGenres(), album.getSongs());
        albumManager.updateAlbum(updatedAlbum);
        loadCatalog();
        showAllSongs();
    }

    /**
     * Delete the album through the manager.
     * Reload the catalog lists and all songs.
     *
     * @param album the album to use
     * @throws Exception if the change could not be saved or the shown data could not be reloaded
     */
    public void deleteAlbum(Album album) throws Exception {
        albumManager.deleteAlbum(album);
        loadCatalog();
        showAllSongs();
    }
    /**
     * Save new genre and reload the catalog lists.
     *
     * @param name the new name
     * @throws Exception if the change could not be saved or the shown data could not be reloaded
     */
    public void createGenre(String name) throws Exception {
        genreManager.createGenre(name);
        loadCatalog();
    }

    /**
     * Saves the genres new name with the same id.
     * Reload the catalog lists and all songs.
     *
     * @param genre the genre to use
     * @param newName the new name
     * @throws Exception if the change could not be saved or the shown data could not be reloaded
     */
    public void renameGenre(Genre genre, String newName) throws Exception {
        Genre updatedGenre = new Genre(genre.getId(), newName);
        genreManager.updateGenre(updatedGenre);
        loadCatalog();
        showAllSongs();
    }

    /**
     * Delete the genre through the manager.
     * Reload the catalog lists and all songs.
     *
     * @param genre the genre to use
     * @throws Exception if the change could not be saved or the shown data could not be reloaded
     */
    public void deleteGenre(Genre genre) throws Exception {
        genreManager.deleteGenre(genre);
        loadCatalog();
        showAllSongs();
    }
}
