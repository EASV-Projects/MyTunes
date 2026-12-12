package easvprojects.mytunes.dal;

import easvprojects.mytunes.be.Genre;

import java.util.List;

/**
 * Defines the database operations available for genres.
 */
public interface IGenreDAO {

    /**
     * Searches for genres matching the given query.
     *
     * @param query the text to find in genre names
     * @return the matching genres, or an empty list if none match
     * @throws Exception if the genres could not be read
     */
    List<Genre> searchGenres(String query) throws Exception;

    /**
     * Inserts a new genre into the database.
     *
     * @param genre the genre to save
     * @throws Exception if the genre could not be saved
     */
    void insertGenre(Genre genre) throws Exception;

    /**
     * Updates an existing genre in the database.
     *
     * @param genre the genre with the new values
     * @throws Exception if the genre could not be updated
     */
    void updateGenre(Genre genre) throws Exception;

    /**
     * Deletes a genre using its ID.
     *
     * @param id the id of the genre to delete
     * @throws Exception if the genre could not be deleted
     */
    void deleteGenre(int id) throws Exception;

    /**
     * Retrieves all genres from the database.
     *
     * @return all genres, or an empty list if there are none
     * @throws Exception if the genres could not be read
     */
    List<Genre> getGenres() throws Exception;
}