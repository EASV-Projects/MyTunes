package easvprojects.mytunes.dal.db;

import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.dal.IDBConnector;
import easvprojects.mytunes.dal.IRecentlyPlayedSongsDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class RecentlyPlayedSongsDAO implements IRecentlyPlayedSongsDAO {
    // SQL queries against the favorite_songs table (see schema.sql)
    private static final String INSERT_SONG = "INSERT INTO recently_played_songs(song_id,played_at) VALUES(?, ?)" +
            "ON CONFLICT(song_id) DO UPDATE SET played_at = excluded.played_at";
    private static final String DELETE_SONG = "DELETE FROM recently_played_songs WHERE song_id = ?";
    private static final String GET_ALL_ASC = "SELECT song_id FROM recently_played_songs ORDER BY played_at ASC, song_id ASC";
    private static final String GET_ALL_DESC = "SELECT song_id FROM recently_played_songs ORDER BY played_at DESC, song_id ASC";

    private final IDBConnector dbConnector;
    private SongDAO songDAO;

    public RecentlyPlayedSongsDAO(IDBConnector dbConnector) {
        this.dbConnector = dbConnector;
        this.songDAO = new SongDAO(dbConnector);
    }


    @Override
    public void addToRecentSong(Song song) throws Exception {
        try(Connection c = dbConnector.getConnection();
            PreparedStatement ps = c.prepareStatement(INSERT_SONG)){
            ps.setInt(1, song.getId());
            ps.setLong(2, System.currentTimeMillis());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Song> getRecentSongs(boolean ascending) throws Exception {
        String sql = ascending ? GET_ALL_ASC : GET_ALL_DESC;  // Choose oldest first if true, or newest first if false.
        List<Song> recentlyPlayed = new ArrayList<>();

        try(Connection c = dbConnector.getConnection();   // Open the database, prepare the query, and get the results.
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){

            while(rs.next()){     // Read each row in the results.
                Song song = songDAO.getSongById(rs.getInt("song_id"));       // Get the song ID and load the full song.
                if(song != null){   // Add the song only if it exists.
                    recentlyPlayed.add(song);
                }
            }
        }
        return recentlyPlayed;
    }

    @Override
    public void removeRecentSong(int songId) throws Exception {
        try(Connection c = dbConnector.getConnection();  // connecting sql
            PreparedStatement ps = c.prepareStatement(DELETE_SONG)){  //adding prepare command
            ps.setInt(1, songId); // replace ? with song id
            ps.executeUpdate();
        }
    }
}
