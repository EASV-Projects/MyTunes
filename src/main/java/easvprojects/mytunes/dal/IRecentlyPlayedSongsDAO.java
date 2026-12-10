package easvprojects.mytunes.dal;

import easvprojects.mytunes.be.Song;

import java.util.List;

public interface IRecentlyPlayedSongsDAO {
    void addToRecentSong(Song song) throws Exception;
    List<Song> getRecentSongs(boolean ascending) throws Exception;
    void removeRecentSong(int songId) throws Exception;
}
