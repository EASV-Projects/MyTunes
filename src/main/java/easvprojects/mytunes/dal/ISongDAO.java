package easvprojects.mytunes.dal;

import easvprojects.mytunes.be.*;

import java.util.List;

// Defines the database operations available for songs.
public interface ISongDAO {

    // Retrieves all songs from the database.
    List<Song> getSongs() throws Exception;

    // Retrieves a song using its ID.
    Song getSongById(int id) throws Exception;

    // Searches for songs based on a query and selected filters.
    List<Song> searchSongs(String query, SongFilter filter) throws Exception;

    // Retrieves all songs belonging to a specific artist.
    List<Song> getSongsByArtist(Artist artist) throws Exception;

    // Retrieves all songs belonging to a specific album.
    List<Song> getSongsByAlbum(Album album) throws Exception;

    // Retrieves all songs belonging to a specific genre.
    List<Song> getSongsByGenre(Genre genre) throws Exception;

    // Inserts a new song into the database.
    void insertSong(Song song) throws Exception;

    // Updates an existing song in the database.
    void updateSong(Song song) throws Exception;

    // Deletes a song from the database.
    void deleteSong(Song song) throws Exception;

}