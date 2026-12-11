package easvprojects.mytunes.dal;

import easvprojects.mytunes.be.Genre;

import java.util.List;

// Defines the database operations available for genres.
public interface IGenreDAO {

    // Searches for genres matching the given query.
    List<Genre> searchGenres(String query) throws Exception;

    // Inserts a new genre into the database.
    void insertGenre(Genre genre) throws Exception;

    // Updates an existing genre in the database.
    void updateGenre(Genre genre) throws Exception;

    // Deletes a genre using its ID.
    void deleteGenre(int id) throws Exception;

    // Retrieves all genres from the database.
    List<Genre> getGenres() throws Exception;
}