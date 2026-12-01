package easvprojects.mytunes.gui.model;

import easvprojects.mytunes.be.Song;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.util.Duration;

import java.util.List;
import java.util.function.Consumer;

public interface IPlayerModel {

    ReadOnlyObjectProperty<Song> currentSongProperty();

    Song getCurrentSong();

    ReadOnlyBooleanProperty playingProperty();

    ReadOnlyObjectProperty<Duration> currentTimeProperty();

    ReadOnlyObjectProperty<Duration> totalTimeProperty();

    /**
     * Volume from 0.0 to 1.0.
     */
    DoubleProperty volumeProperty();

    BooleanProperty repeatProperty();

    BooleanProperty shuffleProperty();

    /**
     * Called with a message when a song can't be played (missing file, unsupported format...).
     */
    void setOnError(Consumer<String> handler);

    // controls

    /**
     * Replaces the queue with {@code songs} and starts playing the one at {@code startIndex}.
     */
    void playQueue(List<Song> songs, int startIndex);

    void togglePlayPause();

    void next();

    void previous();

    /**
     * Jumps to a point in the song, from 0.0 (start) to 1.0 (end).
     */
    void seek(double fraction);

    void stop();

    /**
     * Releases the media player. Call when the app closes.
     */
    void dispose();

}
