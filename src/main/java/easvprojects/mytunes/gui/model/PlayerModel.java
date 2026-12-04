package easvprojects.mytunes.gui.model;

import easvprojects.mytunes.be.Song;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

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

    private static final Duration RESTART_THRESHOLD = Duration.seconds(3);

    private final ObjectProperty<Song> currentSong = new SimpleObjectProperty<>();
    private final BooleanProperty playing = new SimpleBooleanProperty(false);
    private final ObjectProperty<Duration> currentTime = new SimpleObjectProperty<>(Duration.ZERO);
    private final ObjectProperty<Duration> totalTime = new SimpleObjectProperty<>(Duration.ZERO);
    private final DoubleProperty volume = new SimpleDoubleProperty(0.5);
    private final StringProperty errorMessage = new SimpleStringProperty();

    private List<Song> queue = List.of();
    private int index = -1;
    private MediaPlayer player;

    //  Properties for the player bar to bind to

    public ReadOnlyObjectProperty<Song> currentSongProperty() {
        return currentSong;
    }

    public ReadOnlyBooleanProperty playingProperty() {
        return playing;
    }

    public ReadOnlyObjectProperty<Duration> currentTimeProperty() {
        return currentTime;
    }

    public ReadOnlyObjectProperty<Duration> totalTimeProperty() {
        return totalTime;
    }

    public DoubleProperty volumeProperty() {
        return volume;
    }

    public ReadOnlyStringProperty errorMessageProperty() {
        return errorMessage;
    }

    // Controls

    public void play(List<Song> songs, int startIndex) {
        if (songs == null || startIndex < 0 || startIndex >= songs.size()) {
            return;
        }
        queue = new ArrayList<>(songs);
        index = startIndex;
        load(queue.get(index));
    }

    public void togglePlayPause() {
        if (player == null) {
            return;
        }
        if (playing.get()) {
            player.pause();
        } else {
            player.play();
        }
    }

    public boolean hasNext() {
        return index >= 0 && index < queue.size() - 1;
    }

    public boolean hasPrevious() {
        return index > 0;
    }

    public void next() {
        if (hasNext()) {
            index++;
            load(queue.get(index));
        }
    }


    public void previous() {
        if (player == null) {
            return;
        }
        if (currentTime.get().greaterThan(RESTART_THRESHOLD) || !hasPrevious()) {
            player.seek(Duration.ZERO);
        } else {
            index--;
            load(queue.get(index));
        }
    }

    public void seek(Duration position) {
        if (player != null && position != null) {
            player.seek(position);
        }
    }

    public void stop() {
        release();
        queue = List.of();
        index = -1;
        currentSong.set(null);
    }

    // Internals

    private void load(Song song) {
        release();
        errorMessage.set(null);
        currentSong.set(song);

        try {
            Media media = new Media(new File(song.getFilePath().toString()).toURI().toString());
            MediaPlayer p = new MediaPlayer(media);
            player = p;

            p.volumeProperty().bind(volume);
            p.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                if (p == player) {
                    currentTime.set(newTime);
                }
            });
            p.setOnReady(() -> {
                if (p == player) {
                    totalTime.set(media.getDuration());
                }
            });
            p.setOnPlaying(() -> {
                if (p == player) {
                    playing.set(true);
                }
            });
            p.setOnPaused(() -> {
                if (p == player) {
                    playing.set(false);
                }
            });
            p.setOnStopped(() -> {
                if (p == player) {
                    playing.set(false);
                }
            });
            p.setOnEndOfMedia(() -> {
                if (p == player) {
                    Platform.runLater(this::songEnded);
                }
            });
            p.setOnError(() -> {
                if (p == player) {
                    fail(p.getError() == null ? null : p.getError().getMessage());
                }
            });

            p.play();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    private void songEnded() {
        if (hasNext()) {
            next();
        } else if (player != null) {
            player.stop();   // back to the start, ready to be played again
        }
    }

    private void fail(String reason) {
        release();
        errorMessage.set("Could not play this song" + (reason == null ? "" : ": " + reason));
    }

    private void release() {
        MediaPlayer old = player;
        player = null;
        if (old != null) {
            old.volumeProperty().unbind();
            old.dispose();
        }
        playing.set(false);
        currentTime.set(Duration.ZERO);
        totalTime.set(Duration.ZERO);
    }
}
