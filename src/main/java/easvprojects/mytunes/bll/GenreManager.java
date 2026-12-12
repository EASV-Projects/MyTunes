package easvprojects.mytunes.bll;

import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.dal.IDBConnector;
import easvprojects.mytunes.dal.IGenreDAO;
import easvprojects.mytunes.dal.db.GenreDAO;

import java.util.List;

/**
 * Checks genre data and uses the DAO to read and save genres.
 */
public class GenreManager {

    private final IGenreDAO genreDAO;

    /**
     * Creates a manager and a GenreDAO with the given database connector.
     *
     * @param db the database connector
     */
    public GenreManager(IDBConnector db) {
        this.genreDAO = new GenreDAO(db);
    }

    /**
     * Creates a manager with the given DAO.
     *
     * @param genreDAO the DAO used for genre data
     */
    public GenreManager(IGenreDAO genreDAO) {
        this.genreDAO = genreDAO;
    }

    /**
     * Returns every genre.
     *
     * @return all genres, or an empty list if there are none
     * @throws Exception if the genres could not be read
     */
    public List<Genre> getAllGenres() throws Exception {
        return genreDAO.getGenres();
    }

    /**
     * Returns the genres whose name contains {@code query}.
     * A blank query returns every genre.
     *
     * @param query the text to look for in genre names
     * @return the matching genres, or every genre when the query is blank
     * @throws Exception if the genres could not be read
     */
    public List<Genre> searchGenres(String query) throws Exception {
        if (Validation.isBlank(query)) {
            return genreDAO.getGenres();
        }

        return genreDAO.searchGenres(query);
    }

    /**
     * Saves a new genre.
     *
     * @param name the genre name
     * @throws IllegalArgumentException if the name is null or blank
     * @throws Exception if the genre could not be saved
     */
    public void createGenre(String name) throws Exception {

        Validation.requireText(name, "Name");

        Genre genre = new Genre(0, name);
        genreDAO.insertGenre(genre);
    }

    /**
     * Saves changes to an existing genre, matched by its id.
     *
     * @param genre the genre with the new values
     * @throws IllegalArgumentException if the genre is null or its name is null or blank
     * @throws Exception if the genre could not be updated
     */
    public void updateGenre(Genre genre) throws Exception {

        Validation.requireNonNull(genre, "Genre");
        Validation.requireText(genre.getName(), "Name");

        genreDAO.updateGenre(genre);
    }

    /**
     * Deletes a genre.
     *
     * @param genre the genre to delete
     * @throws IllegalArgumentException if the genre is null
     * @throws Exception if the genre could not be deleted
     */
    public void deleteGenre(Genre genre) throws Exception {

        Validation.requireNonNull(genre, "Genre");

        genreDAO.deleteGenre(genre.getId());
    }
}
