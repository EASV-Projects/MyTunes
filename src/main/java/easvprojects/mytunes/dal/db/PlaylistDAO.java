package easvprojects.mytunes.dal.db;

import easvprojects.mytunes.be.Genre;
import easvprojects.mytunes.be.Playlist;
import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.dal.IDBConnector;
import easvprojects.mytunes.dal.IPlaylistDAO;
import easvprojects.mytunes.util.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves, reads, changes and deletes playlists in the database.
 * Song positions start at 0 to match indexes in a Java list.
 */
public class PlaylistDAO implements IPlaylistDAO {

    /** SQL queries against the playlist and playlist_song tables (see schema.sql). */
    private static final String INSERT_PLAYLIST = "INSERT INTO playlist (name, description) VALUES (?, ?)";
    /** Adds the song after the last song or at position 0 if the playlist is empty. */
    private static final String INSERT_SONG_AT_END =
            "INSERT INTO playlist_song (playlist_id, song_id, position) " +
                    "SELECT ?, ?, COALESCE(MAX(position) + 1, 0) FROM playlist_song WHERE playlist_id = ?";
    private static final String SELECT_ALL_PLAYLISTS = "SELECT id, name, description FROM playlist ORDER BY name";
    private static final String SELECT_PLAYLISTS_BY_NAME =
            "SELECT id, name, description FROM playlist WHERE name LIKE ? ORDER BY name";
    private static final String SELECT_PLAYLISTS_BY_GENRE =
            "SELECT id, name, description FROM playlist WHERE id IN (" +
                    "SELECT ps.playlist_id FROM playlist_song ps JOIN song_genre sg ON sg.song_id = ps.song_id WHERE sg.genre_id = ?" +
                    ") ORDER BY name";
    private static final String SELECT_PLAYLISTS_BY_SONG =
            "SELECT id, name, description FROM playlist WHERE id IN (" +
                    "SELECT playlist_id FROM playlist_song WHERE song_id = ?" +
                    ") ORDER BY name";
    /** Finds the entry id at a given position in a playlist, not the song id. */
    private static final String SELECT_ENTRY_AT_POSITION =
            "SELECT id FROM playlist_song WHERE playlist_id = ? AND position = ?";
    private static final String UPDATE_PLAYLIST = "UPDATE playlist SET name = ?, description = ? WHERE id = ?";
    private static final String UPDATE_ENTRY_POSITION = "UPDATE playlist_song SET position = ? WHERE id = ?";
    /** Moves entries in a range one place towards the start (fills a gap). */
    private static final String SHIFT_ENTRIES_UP =
            "UPDATE playlist_song SET position = position - 1 WHERE playlist_id = ? AND position > ? AND position <= ?";
    /** Moves entries in a range one place towards the end (makes a gap). */
    private static final String SHIFT_ENTRIES_DOWN =
            "UPDATE playlist_song SET position = position + 1 WHERE playlist_id = ? AND position >= ? AND position < ?";
    private static final String DELETE_ENTRY = "DELETE FROM playlist_song WHERE id = ?";
    private static final String DELETE_PLAYLIST = "DELETE FROM playlist WHERE id = ?";

    /** Opens connections to the database. */
    private final IDBConnector dbConnector;
    /** Reads the songs in a playlist. */
    private final SongDAO songDAO;

    /**
     * Creates a PlaylistDAO that uses the given database connector.
     *
     * @param dbConnector the connector used to open database connections
     */
    public PlaylistDAO(IDBConnector dbConnector) {
        this.dbConnector = dbConnector;
        this.songDAO = new SongDAO(dbConnector);
    }

    /**
     * Saves a new, empty playlist in the database.
     * The storage assigns the id, so the given playlist's id is not used.
     *
     * @param playlist the playlist to save
     * @throws Exception if the playlist could not be saved
     */
    @Override
    public void insertPlaylist(Playlist playlist) throws Exception {
        // Opens a connection and prepares the SQL query.
        // Both resources close automatically when this block ends.
        try (Connection c = dbConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERT_PLAYLIST)) {
            // Sets the name and description for the two SQL parameters.
            ps.setString(1, playlist.getName());
            ps.setString(2, playlist.getDescription());
            // Runs the query to save the playlist.
            ps.executeUpdate();
        }
    }

    /**
     * Adds a song to the end of a playlist.
     * The same song can be added more than once.
     *
     * @param playlist the playlist to add to
     * @param song the song to add
     * @throws Exception if the song could not be added
     */
    @Override
    public void addSongToPlaylist(Playlist playlist, Song song) throws Exception {
        try (Connection c = dbConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(INSERT_SONG_AT_END)) {
            ps.setInt(1, playlist.getId());
            ps.setInt(2, song.getId());
            // Uses the same playlist id to find its last song position.
            ps.setInt(3, playlist.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            // Adds a message and keeps the error.
            throw new DataAccessException("Could not add the song to the playlist.", e);
        }
    }

    /**
     * Returns all playlists with their songs.
     *
     * @return all playlists, or an empty list if there are none
     * @throws Exception if the playlists or their songs could not be read
     */
    @Override
    public List<Playlist> getPlaylists() throws Exception {
        // We pass null to the parameters.
        return readPlaylists(SELECT_ALL_PLAYLISTS, null);
    }

    /**
     * Returns the playlists whose name contains {@code name}, with their songs.
     *
     * @param name the text to look for in playlist names
     * @return the matching playlists, or an empty list if none match
     * @throws Exception if the playlists or their songs could not be read
     */
    @Override
    public List<Playlist> getPlaylistByName(String name) throws Exception {
        return readPlaylists(SELECT_PLAYLISTS_BY_NAME, "%" + name + "%");
    }

    /**
     * Returns the playlists that have at least one song with the given genre, with their songs.
     *
     * @param genre the genre to look for
     * @return the matching playlists, or an empty list if none match
     * @throws Exception if the playlists or their songs could not be read
     */
    @Override
    public List<Playlist> getPlaylistsByGenre(Genre genre) throws Exception {
        return readPlaylists(SELECT_PLAYLISTS_BY_GENRE, genre.getId());
    }

    /**
     * Returns the playlists that contain the given song, with their songs.
     *
     * @param song the song to look for
     * @return the matching playlists, or an empty list if none contain the song
     * @throws Exception if the playlists or their songs could not be read
     */
    @Override
    public List<Playlist> getPlaylistsBySong(Song song) throws Exception {
        return readPlaylists(SELECT_PLAYLISTS_BY_SONG, song.getId());
    }

    /**
     * Returns the songs in the given playlist in playlist order.
     *
     * @param playlist the playlist to read
     * @return its songs, or an empty list if the playlist is empty
     * @throws Exception if the songs could not be read
     */
    @Override
    public List<Song> getSongsOnPlaylist(Playlist playlist) throws Exception {
        // Reuses SongDAO to read the songs instead of repeating its SQL code.
        return songDAO.getSongsOnPlaylist(playlist.getId());
    }

    /**
     * Saves changes to an existing playlist's name and description, matched by its id.
     *
     * @param playlist the playlist with the new name and description
     * @throws Exception if the playlist could not be updated
     */
    @Override
    public void updatePlaylist(Playlist playlist) throws Exception {
        try (Connection c = dbConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(UPDATE_PLAYLIST)) {
            ps.setString(1, playlist.getName());
            ps.setString(2, playlist.getDescription());
            // The id selects which playlist to update.
            ps.setInt(3, playlist.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the playlist.", e);
        }
    }

    /**
     * Removes the entry at the given position from a playlist.
     * The songs after it move up one place. The song itself is not deleted.
     *
     * @param playlist the playlist to remove from
     * @param position the entry position, starting at 0
     * @throws Exception if the entry could not be removed
     */
    @Override
    public void removeSongFromPlaylist(Playlist playlist, int position) throws Exception {
        try (Connection c = dbConnector.getConnection()) {
            // Saves the delete and position changes together, only when we call commit.
            c.setAutoCommit(false);
            try {
                // Finds this playlist entry, since the same song may appear more than once.
                int entryId = findEntry(c, playlist.getId(), position);
                try (PreparedStatement ps = c.prepareStatement(DELETE_ENTRY)) {
                    ps.setInt(1, entryId);
                    ps.executeUpdate();
                }
                // Closes the gap. The largest int includes all later positions.
                shift(c, SHIFT_ENTRIES_UP, playlist.getId(), position, Integer.MAX_VALUE);
                c.commit();
            } catch (Exception e) {
                // Undoes the changes in this transaction if any step fails.
                c.rollback();
                throw new DataAccessException("Could not remove the song from the playlist.", e);
            }
        }
    }

    /**
     * Moves a song from one position to another.
     * The songs in between shift one place to fill the gap.
     *
     * @param playlist the playlist to change
     * @param fromPosition the current position, starting at 0
     * @param toPosition the new position, starting at 0
     * @throws Exception if the entry could not be moved
     */
    @Override
    public void moveSong(Playlist playlist, int fromPosition, int toPosition) throws Exception {
        // If the same we do not do anything.
        if (fromPosition == toPosition) return;

        try (Connection c = dbConnector.getConnection()) {
            // Keeps all position changes together so we can undo them if a step fails.
            c.setAutoCommit(false);
            try {
                int entryId = findEntry(c, playlist.getId(), fromPosition);
                if (fromPosition < toPosition) {
                    // Moving towards the end: the entries it passes move up one place
                    shift(c, SHIFT_ENTRIES_UP, playlist.getId(), fromPosition, toPosition);
                } else {
                    // Moving towards the start: the entries it passes move down one place
                    shift(c, SHIFT_ENTRIES_DOWN, playlist.getId(), toPosition, fromPosition);
                }
                // Sets the moved entry's new position after shifting the other entries.
                try (PreparedStatement ps = c.prepareStatement(UPDATE_ENTRY_POSITION)) {
                    ps.setInt(1, toPosition);
                    ps.setInt(2, entryId);
                    ps.executeUpdate();
                }
                // Saves all position changes together.
                c.commit();
            } catch (Exception e) {
                // Restores the old positions if the move fails.
                c.rollback();
                throw new DataAccessException("Could not move the song.", e);
            }
        }
    }

    /**
     * Reads playlists and their songs using the given SQL query.
     * Shared by the search methods so they do not repeat the same code.
     *
     * @param sql       one of the SELECT_PLAYLISTS queries
     * @param parameter the value for the query's {@code ?}, or {@code null} if it has none
     * @return the playlists with their songs, or an empty list if none match
     * @throws Exception if the playlists or their songs could not be read
     */
    private List<Playlist> readPlaylists(String sql, Object parameter) throws Exception {
        List<Playlist> playlists = new ArrayList<>();
        try (Connection c = dbConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            // Sets the search value only if the query needs one.
            if (parameter != null) ps.setObject(1, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                // Reads one database row at a time.
                while (rs.next()) {
                    int id = rs.getInt("id");
                    // Builds a Playlist object from the row and loads its songs.
                    playlists.add(new Playlist(id, rs.getString("name"), rs.getString("description"),
                            songDAO.getSongsOnPlaylist(id)));
                }
            }
        }
        return playlists;
    }

    /**
     * Finds the entry id at the given playlist position, not the song id.
     * Throws an exception if there is no entry at that position.
     *
     * @param c the open database connection
     * @param playlistId the playlist id
     * @param position the entry position, starting at 0
     * @return the id of the playlist entry
     * @throws IllegalArgumentException if no entry exists at the given position
     * @throws Exception if the entry could not be read
     */
    private int findEntry(Connection c, int playlistId, int position) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(SELECT_ENTRY_AT_POSITION)) {
            ps.setInt(1, playlistId);
            ps.setInt(2, position);
            try (ResultSet rs = ps.executeQuery()) {
                // next() is false when the query returns no row.
                if (!rs.next()) {
                    throw new IllegalArgumentException("No song at position " + position + " on playlist " + playlistId);
                }
                return rs.getInt("id");
            } catch (SQLException e) {
                throw new DataAccessException("Could not find the entry", e);
            }
        }
    }

    /**
     * Runs the given SQL query to shift song positions in one playlist.
     * Uses the caller's connection so the changes belong to the same transaction.
     *
     * @param c the open database connection
     * @param sql the query to move positions up or down
     * @param playlistId the playlist id
     * @param from the lower position limit used by the query
     * @param to the upper position limit used by the query
     * @throws Exception if the positions could not be updated
     */
    private void shift(Connection c, String sql, int playlistId, int from, int to) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ps.setInt(2, from);
            ps.setInt(3, to);
            ps.executeUpdate();
        }
    }

    /**
     * Deletes the playlist with the given id.
     * The songs on it are kept in the library.
     *
     * @param id the id of the playlist to delete
     * @throws Exception if the playlist could not be deleted
     */
    @Override
    public void deletePlaylist(int id) throws Exception {
        try (Connection c = dbConnector.getConnection();
             PreparedStatement ps = c.prepareStatement(DELETE_PLAYLIST)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
