package easvprojects.mytunes.gui.model;

import easvprojects.mytunes.be.Song;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.util.Duration;

import java.util.List;
import java.util.function.Consumer;

/**
 * GUI model for playback. Wraps JavaFX's MediaPlayer and keeps a queue of songs
 * (the list the user started playing from), so next / previous work.
 * <p>
 * The player bar binds to the properties here; it never touches MediaPlayer itself.
 */
public class PlayerModel implements IPlayerModel{

    /**
     * @return
     */
    @Override
    public ReadOnlyObjectProperty<Song> currentSongProperty() {
        return null;
    }

    /**
     * @return
     */
    @Override
    public Song getCurrentSong() {
        return null;
    }

    /**
     * @return
     */
    @Override
    public ReadOnlyBooleanProperty playingProperty() {
        return null;
    }

    /**
     * @return
     */
    @Override
    public ReadOnlyObjectProperty<Duration> currentTimeProperty() {
        return null;
    }

    /**
     * @return
     */
    @Override
    public ReadOnlyObjectProperty<Duration> totalTimeProperty() {
        return null;
    }

    /**
     * Volume from 0.0 to 1.0.
     */
    @Override
    public DoubleProperty volumeProperty() {
        return null;
    }

    /**
     * @return
     */
    @Override
    public BooleanProperty repeatProperty() {
        return null;
    }

    /**
     * @return
     */
    @Override
    public BooleanProperty shuffleProperty() {
        return null;
    }

    /**
     * Called with a message when a song can't be played (missing file, unsupported format...).
     *
     * @param handler
     */
    @Override
    public void setOnError(Consumer<String> handler) {

    }

    /**
     * Replaces the queue with {@code songs} and starts playing the one at {@code startIndex}.
     *
     * @param songs
     * @param startIndex
     */
    @Override
    public void playQueue(List<Song> songs, int startIndex) {

    }

    /**
     *
     */
    @Override
    public void togglePlayPause() {

    }

    /**
     *
     */
    @Override
    public void next() {

    }

    /**
     *
     */
    @Override
    public void previous() {

    }

    /**
     * Jumps to a point in the song, from 0.0 (start) to 1.0 (end).
     *
     * @param fraction
     */
    @Override
    public void seek(double fraction) {

    }

    /**
     *
     */
    @Override
    public void stop() {

    }

    /**
     * Releases the media player. Call when the app closes.
     */
    @Override
    public void dispose() {

    }
}
