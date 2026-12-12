
package easvprojects.mytunes.bll;

import easvprojects.mytunes.be.*;
import easvprojects.mytunes.dal.IDBConnector;
import easvprojects.mytunes.dal.ISongDAO;
import easvprojects.mytunes.dal.db.SongDAO;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/**
 * Checks song data and uses the DAO to read and save songs.
 */
public class SongManager {

    private final ISongDAO songDAO;

    /**
     * Creates a manager and a SongDAO with the given database connector.
     *
     * @param db the database connector
     */
    public SongManager(IDBConnector db) {
        this.songDAO = new SongDAO(db);
    }

    /**
     * Creates a manager with the given DAO.
     *
     * @param songDAO the DAO used for song data
     */
    public SongManager(ISongDAO songDAO) {
        this.songDAO = songDAO;
    }

    /**
     * Returns every song.
     *
     * @return all songs, or an empty list if there are none
     * @throws Exception if the songs could not be read
     */
    public List<Song> getSongs() throws Exception {
        return songDAO.getSongs();
    }

    /**
     * Searches for songs based on a query and selected filters.
     *
     * @param query  the text to search for
     * @param filter the parts of the song to search in
     * @return the matching songs, or an empty list if none match
     * @throws IllegalArgumentException if the query is null
     * @throws Exception if the songs could not be read
     */
    public List<Song> searchSongs(String query, SongFilter filter) throws Exception {

        Validation.requireNonNull(query, "Query");

        return songDAO.searchSongs(query, filter);
    }

    /**
     * Returns all songs by the given artist.
     *
     * @param artist the artist to look up
     * @return the artist's songs, or an empty list if there are none
     * @throws Exception if the songs could not be read
     */
    public List<Song> getSongsByArtist(Artist artist) throws Exception {
        return songDAO.getSongsByArtist(artist);
    }

    /**
     * Returns all songs on the given album.
     *
     * @param album the album to look up
     * @return the album's songs, or an empty list if there are none
     * @throws Exception if the songs could not be read
     */
    public List<Song> getSongsByAlbum(Album album) throws Exception {
        return songDAO.getSongsByAlbum(album);
    }

    /**
     * Returns all songs that have the given genre.
     *
     * @param genre the genre to look up
     * @return the genre's songs, or an empty list if there are none
     * @throws Exception if the songs could not be read
     */
    public List<Song> getSongsByGenre(Genre genre) throws Exception {
        return songDAO.getSongsByGenre(genre);
    }

    /**
     * Saves a new song with all its information.
     *
     * @param title    the song title
     * @param artist   the artist who performs the song
     * @param album    the album the song belongs to
     * @param genres   the genres associated with the song
     * @param length   the length of the song
     * @param filePath the path to the audio file
     * @throws IllegalArgumentException if any of the values are missing
     * @throws Exception if the song could not be saved
     */
    public void createSong(String title, Artist artist, Album album, List<Genre> genres, Duration length, Path filePath) throws Exception {

        Validation.requireText(title, "Title");
        Validation.requireNonNull(artist, "Artist");
        Validation.requireNonNull(album, "Album");
        Validation.requireNonNull(genres, "Genres");
        Validation.requireNonNull(length, "Length");
        Validation.requireNonNull(filePath, "File path");

        Song song = new Song(0, title, artist, album, genres, length, filePath);
        songDAO.insertSong(song);

    }

    /**
     * Saves changes to an existing song, matched by its id.
     *
     * @param song the song with the new values
     * @throws IllegalArgumentException if the song is null or its title is null or blank
     * @throws Exception if the song could not be updated
     */
    public void updateSong(Song song) throws Exception {
        Validation.requireNonNull(song, "Song");
        Validation.requireText(song.getName(), "Song title");

        songDAO.updateSong(song);
    }

    /**
     * Deletes a song.
     *
     * @param song the song to delete
     * @throws IllegalArgumentException if the song is null
     * @throws Exception if the song could not be deleted
     */
    public void deleteSong(Song song) throws Exception {

        Validation.requireNonNull(song, "Song");

        songDAO.deleteSong(song);
    }

    /**
     * Returns the song with the given id.
     *
     * @param id the song id
     * @return the song, or {@code null} if no song has that id
     * @throws Exception if the song could not be read
     */
    public Song getSongById(int id) throws Exception {
        Validation.requireNonNull(id, "ID");
        return songDAO.getSongById(id);
    }
}
