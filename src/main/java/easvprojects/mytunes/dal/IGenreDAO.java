package easvprojects.mytunes.dal;

import easvprojects.mytunes.be.Genre;

import java.util.List;

public interface IGenreDAO {
    List<Genre> searchGenres(String query) throws Exception;

    void insertGenre(Genre genre) throws Exception;

    void updateGenre(Genre genre) throws Exception;

    void deleteGenre(int id) throws Exception;

    List<Genre> getGenres() throws Exception;
}
