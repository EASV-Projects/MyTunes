package easvprojects.mytunes.dal;

import easvprojects.mytunes.be.Artist;

import java.util.List;

/**
 * Defines the database operations available for artists.
 */
public interface IArtistDAO {

    /**
     * Retrieves all artists from the database.
     *
     * @return all artists, or an empty list if there are none
     * @throws Exception if the artists could not be read
     */
    List<Artist> getArtists() throws Exception;

    /**
     * Retrieves an artist using its ID.
     *
     * @param id the artist id
     * @return the artist with that id
     * @throws Exception if the artist could not be read
     */
    Artist getArtistById(int id) throws Exception;

    /**
     * Retrieves the artists with the given name.
     *
     * @param name the artist name
     * @return the artists with that name, or an empty list if none match
     * @throws Exception if the artists could not be read
     */
    List<Artist> getArtistsByName(String name) throws Exception;

    /**
     * Saves a new artist in the database.
     *
     * @param artist the artist to save
     * @throws Exception if the artist could not be saved
     */
    void insertArtist(Artist artist) throws Exception;

    /**
     * Updates an existing artist in the database.
     *
     * @param artist the artist with the new values
     * @throws Exception if the artist could not be updated
     */
    void updateArtist(Artist artist) throws Exception;

    /**
     * Deletes an artist using its ID.
     *
     * @param id the id of the artist to delete
     * @throws Exception if the artist could not be deleted
     */
    void deleteArtist(int id) throws Exception;

}
