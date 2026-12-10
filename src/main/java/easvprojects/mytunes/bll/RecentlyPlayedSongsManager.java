package easvprojects.mytunes.bll;

import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.dal.IDBConnector;
import easvprojects.mytunes.dal.IRecentlyPlayedSongsDAO;
import easvprojects.mytunes.dal.db.RecentlyPlayedSongsDAO;

import java.util.List;

public class RecentlyPlayedSongsManager {
    private final IRecentlyPlayedSongsDAO recentlyPlayedSongsDAO;

    public RecentlyPlayedSongsManager(IDBConnector db){
        this.recentlyPlayedSongsDAO = new RecentlyPlayedSongsDAO(db);
    }

    public RecentlyPlayedSongsManager(RecentlyPlayedSongsDAO recentlyPlayedSongsDAO){
        this.recentlyPlayedSongsDAO = recentlyPlayedSongsDAO;
    }

    public void addToRecentSong(Song song) throws Exception{
        Validation.requireNonNull(song, "Song");
        recentlyPlayedSongsDAO.addToRecentSong(song);
    }
    public List<Song> getRecentSongs(boolean ascending) throws Exception{
        return recentlyPlayedSongsDAO.getRecentSongs(ascending);
    }
    public void removeRecentSong(int songId) throws Exception{
        Validation.requireNonNull(songId, "Song id");
        recentlyPlayedSongsDAO.removeRecentSong(songId);
    }
}
