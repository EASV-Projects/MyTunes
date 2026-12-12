package easvprojects.mytunes.bll;

import easvprojects.mytunes.be.Album;
import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.dal.IAlbumDAO;
import easvprojects.mytunes.dal.IDBConnector;
import easvprojects.mytunes.dal.db.AlbumDAO;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks album data and uses the DAO to read and save albums.
 */

public class AlbumManager {
    private final IAlbumDAO albumDAO;

    /**
     * Creates a manager and an AlbumDAO with the given database connector.
     *
     * @param db the database connector
     */
    public AlbumManager(IDBConnector db) {

        this.albumDAO = new AlbumDAO(db);
    }

    /**
     * Creates a manager with the given DAO.
     *
     * @param albumDAO the DAO used for album data
     */
    public AlbumManager(IAlbumDAO albumDAO) {
        this.albumDAO = albumDAO;
    }

    /**
     * Saves a new, empty album with the given name and genres.
     *
     * @param name the album name
     * @param genres the album genre list
     * @throws IllegalArgumentException if the name is null or blank, or the genre list is null
     * @throws Exception if the album could not be saved
     */
    public void createAlbum(String name, ArrayList<Genre> genres) throws Exception {
        String validName = Validation.requireText(name, "Album name");
        ArrayList<Genre> validGenre = Validation.requireNonNull(genres, "Genres");
        Album album = new Album(0, validName, validGenre, new ArrayList<>());
        albumDAO.insertAlbum(album);
    }

    /**
     * Returns every album.
     *
     * @return all albums, or an empty list if there are none
     * @throws Exception if the albums could not be read
     */
    public List<Album> getAllAlbums() throws Exception {
        return albumDAO.getAlbums();
    }

    /**
     * Saves changes to an existing album's name and genres, matched by its id.
     *
     * @param album the album with the values to save
     * @throws IllegalArgumentException if the album is null or its name is null or blank
     * @throws Exception if the album could not be updated
     */
    public void updateAlbum(Album album) throws Exception {
        Validation.requireNonNull(album, "Album");
        Validation.requireText(album.getName(), "Album name");
        albumDAO.updateAlbum(album);
    }

    /**
     * Returns the albums whose name contains the given text.
     *
     * @param name the text to find in album names
     * @return matching albums, or an empty list if none match
     * @throws IllegalArgumentException if the name is null or blank
     * @throws Exception if the albums could not be read
     */
    public List<Album> searchAlbum(String name) throws Exception {
        Validation.requireText(name, "Album name");
        return albumDAO.getAlbumsByName(name);
    }

    /**
     * Returns the album with the given id.
     *
     * @param id the album id
     * @return the album, or null if it is not found
     * @throws Exception if the album could not be read
     */
    public Album getAlbumById(int id) throws Exception {
        return albumDAO.getAlbumById(id);
    }

    /**
     * Returns the albums that have the given genre.
     *
     * @param genre the genre to look for
     * @return matching albums, or an empty list if none match
     * @throws IllegalArgumentException if the genre is null
     * @throws Exception if the albums could not be read
     */
    public List<Album> getAlbumsByGenre(Genre genre) throws Exception {
        Validation.requireNonNull(genre, "Genre");
        return albumDAO.getAlbumsByGenre(genre);
    }

    /**
     * Deletes an album using its id.
     * Songs from the album are kept, but no longer have an album.
     *
     * @param album the album to delete
     * @throws NullPointerException if the album is null
     * @throws Exception if the album could not be deleted
     */
    public void deleteAlbum(Album album) throws Exception {
        albumDAO.deleteAlbum(album.getId());
    }
}
