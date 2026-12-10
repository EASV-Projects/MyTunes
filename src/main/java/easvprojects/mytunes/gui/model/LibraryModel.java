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

    // Creates a library model with the given managers.
    public LibraryModel(ArtistManager artistManager, AlbumManager albumManager, GenreManager genreManager, SongManager songManager) {
        this.artistManager = artistManager;
        this.albumManager = albumManager;
        this.genreManager = genreManager;
        this.songManager = songManager;
    }

    public ObservableList<Song> getSongs() {
        return Songs;
    }


    public ObservableList<Artist> getArtists() {
        return Artists;
    }


    public ObservableList<Album> getAlbums() {
        return Albums;
    }


    public ObservableList<Genre> getGenres() {
        return Genres;
    }

    // Reloads the artist, album and genre lists using the managers.
    public void loadCatalog() throws Exception {
        Artists.setAll(artistManager.getAllArtists());
        Albums.setAll(albumManager.getAllAlbums());
        Genres.setAll(genreManager.getAllGenres());
    }

    // Loads all songs into the song list shown in the view.
    public void showAllSongs() throws Exception {
        Songs.setAll(songManager.getSongs());
    }

    // Replaces the shown songs with the given list, such as search results.
    public void showSongs(List<Song> found) {
        Songs.setAll(found);
    }

    // Shows only songs by artist.
    public void showSongsByArtist(Artist artist) throws Exception {
        Songs.setAll(songManager.getSongsByArtist(artist));
    }

    // Shows only songs from album.
    public void showSongsByAlbum(Album album) throws Exception {
        Songs.setAll(songManager.getSongsByAlbum(album));
    }

    // Shows only songs by genre.
    public void showSongsByGenre(Genre genre) throws Exception {
        Songs.setAll(songManager.getSongsByGenre(genre));
    }

    // Returns the number of songs by artist.
    public int countSongsByArtist(Artist artist) throws Exception {
        return songManager.getSongsByArtist(artist).size();
    }

    // Returns the number of songs by genre.
    public int countSongsByGenre(Genre genre) throws Exception {
        return songManager.getSongsByGenre(genre).size();
    }

    // Saves a new song and reloads the list to show all songs.
    public void createSong(String title, Artist artist, Album album, List<Genre> genres, Duration length, Path filePath) throws Exception {
        songManager.createSong(title, artist, album, genres, length, filePath);
        showAllSongs();
    }


    // Saves the changed song with the same id and reloads all songs.
    public void updateSong(Song song, String title, Artist artist, Album album, List<Genre> genres, Duration length, Path filePath) throws Exception {
        Song updatedSong = new Song(song.getId(), title, artist, album, genres, length, filePath);
        songManager.updateSong(updatedSong);
        showAllSongs();
    }


    // Deletes the song through the manager and reloads all songs.
    public void deleteSong(Song song) throws Exception {
        songManager.deleteSong(song);
        showAllSongs();
    }

    // Saves a new artist and reloads the catalog lists.
    public void createArtist(String name) throws Exception {
        artistManager.createArtist(name);
        loadCatalog();
    }

    // Saves the artists new name with the same id.
    // Reloads the catalog lists and all songs.
    public void renameArtist(Artist artist, String newName) throws Exception {
        Artist updateArtist = new Artist(artist.getId(), newName);
        artistManager.updateArtist(updateArtist);
        loadCatalog();
        showAllSongs();
    }

    // Delete artist through the manager.
    // Reload the catalog lists and all songs.
    public void deleteArtist(Artist artist) throws Exception {
        artistManager.deleteArtist(artist);
        loadCatalog();
        showAllSongs();
    }

    // Saves new album with an empty genre list and reloads the catalog lists.
    public void createAlbum(String name) throws Exception {
        albumManager.createAlbum(name, new ArrayList<Genre>());
        loadCatalog();
    }

    // Saves the albums new name, keep id, genres and songs.
    // Reload the catalog lists and all songs.
    public void renameAlbum(Album album, String newName) throws Exception {
        Album updatedAlbum = new Album(album.getId(), newName, album.getGenres(), album.getSongs());
        albumManager.updateAlbum(updatedAlbum);
        loadCatalog();
        showAllSongs();
    }

    // Delete the album through the manager.
    // Reload the catalog lists and all songs.
    public void deleteAlbum(Album album) throws Exception {
        albumManager.deleteAlbum(album);
        loadCatalog();
        showAllSongs();
    }
    // Save new genre and reload the catalog lists.
    public void createGenre(String name) throws Exception {
        genreManager.createGenre(name);
        loadCatalog();
    }

    // Saves the genres new name with the same id.
    // Reload the catalog lists and all songs.
    public void renameGenre(Genre genre, String newName) throws Exception {
        Genre updatedGenre = new Genre(genre.getId(), newName);
        genreManager.updateGenre(updatedGenre);
        loadCatalog();
        showAllSongs();
    }

    // Delete the genre through the manager.
    // Reload the catalog lists and all songs.
    public void deleteGenre(Genre genre) throws Exception {
        genreManager.deleteGenre(genre);
        loadCatalog();
        showAllSongs();
    }
}
