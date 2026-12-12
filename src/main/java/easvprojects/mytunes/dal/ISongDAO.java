package easvprojects.mytunes.dal;

import easvprojects.mytunes.be.*;

import java.util.List;

/**
 * Defines the database operations available for songs.
 */
public interface ISongDAO {

    /**
     * Retrieves all songs from the database.
     *
     * @return all songs, or an empty list if there are none
     * @throws Exception if the songs could not be read
     */
    List<Song> getSongs() throws Exception;

    /**
     * Retrieves a song using its ID.
     *
     * @param id the song id
     * @return the song with that id
     * @throws Exception if the song could not be read
     */
    Song getSongById(int id) throws Exception;

    /**
     * Searches for songs based on a query and selected filters.
     *
     * @param query  the text to search for
     * @param filter the parts of the song to search in
     * @return the matching songs, or an empty list if none match
     * @throws Exception if the songs could not be read
     */
    List<Song> searchSongs(String query, SongFilter filter) throws Exception;

    /**
     * Retrieves all songs belonging to a specific artist.
     *
     * @param artist the artist to look up
     * @return the artist's songs, or an empty list if there are none
     * @throws Exception if the songs could not be read
     */
    List<Song> getSongsByArtist(Artist artist) throws Exception;

    /**
     * Retrieves all songs belonging to a specific album.
     *
     * @param album the album to look up
     * @return the album's songs, or an empty list if there are none
     * @throws Exception if the songs could not be read
     */
    List<Song> getSongsByAlbum(Album album) throws Exception;

    /**
     * Retrieves all songs belonging to a specific genre.
     *
     * @param genre the genre to look up
     * @return the genre's songs, or an empty list if there are none
     * @throws Exception if the songs could not be read
     */
    List<Song> getSongsByGenre(Genre genre) throws Exception;

    /**
     * Inserts a new song into the database.
     *
     * @param song the song to save
     * @throws Exception if the song could not be saved
     */
    void insertSong(Song song) throws Exception;

    /**
     * Updates an existing song in the database.
     *
     * @param song the song with the new values
     * @throws Exception if the song could not be updated
     */
    void updateSong(Song song) throws Exception;

    /**
     * Deletes a song from the database.
     *
     * @param song the song to delete
     * @throws Exception if the song could not be deleted
     */
    void deleteSong(Song song) throws Exception;

}