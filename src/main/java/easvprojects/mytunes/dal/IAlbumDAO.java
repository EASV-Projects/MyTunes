package easvprojects.mytunes.dal;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Genre;

import java.util.List;

/**
 * Defines the database operations available for albums.
 */
public interface IAlbumDAO {
    /**
     * Retrieves all albums from the database.
     *
     * @return all albums, or an empty list if there are none
     * @throws Exception if the albums could not be read
     */
    List<Album> getAlbums() throws Exception;

    /**
     * Retrieves the albums with the given name.
     *
     * @param name the album name
     * @return the albums with that name, or an empty list if none match
     * @throws Exception if the albums could not be read
     */
    List<Album> getAlbumsByName(String name) throws Exception;

    /**
     * Retrieves an album using its ID.
     *
     * @param id the album id
     * @return the album with that id
     * @throws Exception if the album could not be read
     */
    Album getAlbumById(int id) throws Exception;

    /**
     * Retrieves the albums that have the given genre.
     *
     * @param genre the genre to look for
     * @return the albums with that genre, or an empty list if none match
     * @throws Exception if the albums could not be read
     */
    List<Album> getAlbumsByGenre(Genre genre) throws Exception;

    /**
     * Saves a new album in the database.
     *
     * @param album the album to save
     * @throws Exception if the album could not be saved
     */
    void insertAlbum(Album album) throws Exception;

    /**
     * Updates an existing album in the database.
     *
     * @param album the album with the new values
     * @throws Exception if the album could not be updated
     */
    void updateAlbum(Album album) throws Exception;

    /**
     * Deletes an album using its ID.
     *
     * @param id the id of the album to delete
     * @throws Exception if the album could not be deleted
     */
    void deleteAlbum(int id) throws Exception;

}