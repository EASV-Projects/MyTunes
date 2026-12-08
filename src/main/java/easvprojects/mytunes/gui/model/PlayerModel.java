package easvprojects.mytunes.gui.model;

import easvprojects.mytunes.be.Song;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * GUI model for playback. Wraps JavaFX's MediaPlayer and keeps a queue of songs
 * (the list the user started playing from), so next / previous work.
 * <p>
 * The player bar binds to the properties here; it never touches MediaPlayer itself.
 */
public class PlayerModel implements IPlayerModel {

    /** "Previous" restarts the current song if it has played longer than this. */
    private static final Duration RESTART_THRESHOLD = Duration.seconds(3);

    private final ObjectProperty<Song> currentSong = new SimpleObjectProperty<>();
    private final BooleanProperty playing = new SimpleBooleanProperty(false);
    private final ObjectProperty<Duration> currentTime = new SimpleObjectProperty<>(Duration.ZERO);
    private final ObjectProperty<Duration> totalTime = new SimpleObjectProperty<>(Duration.ZERO);
    private final DoubleProperty volume = new SimpleDoubleProperty(0.5);
    private final BooleanProperty repeat = new SimpleBooleanProperty(false);
    private final BooleanProperty shuffle = new SimpleBooleanProperty(false);

    private Consumer<String> errorHandler;

    private List<Song> queue = List.of();
    private List<Integer> order = List.of();   // order in which queue indexes are played
    private int pos = -1;                      // position in 'order'
    private MediaPlayer player;

    public PlayerModel() {
        // Turning shuffle on or off keeps the current song and reorders the rest
        shuffle.addListener((obs, was, is) -> {
            if (pos >= 0 && pos < order.size()) {
                buildOrder(order.get(pos));
            }
        });
    }

    // ---- Properties for the player bar to bind to ----

    @Override
    public ReadOnlyObjectProperty<Song> currentSongProperty() {
        return currentSong;
    }

    @Override
    public Song getCurrentSong() {
        return currentSong.get();
    }

    @Override
    public ReadOnlyBooleanProperty playingProperty() {
        return playing;
    }

    @Override
    public ReadOnlyObjectProperty<Duration> currentTimeProperty() {
        return currentTime;
    }

    @Override
    public ReadOnlyObjectProperty<Duration> totalTimeProperty() {
        return totalTime;
    }

    @Override
    public DoubleProperty volumeProperty() {
        return volume;
    }

    @Override
    public BooleanProperty repeatProperty() {
        return repeat;
    }

    @Override
    public BooleanProperty shuffleProperty() {
        return shuffle;
    }
    /** Called with a message when a song can't be played (missing file, unsupported format...). */
    @Override
    public void setOnError(Consumer<String> handler) {
        this.errorHandler = handler;
    }

    // ---- Controls ----


    @Override
    public void playQueue(List<Song> songs, int startIndex) {
        if (songs == null || startIndex < 0 || startIndex >= songs.size()) {
            return;
        }
        queue = new ArrayList<>(songs);
        buildOrder(startIndex);
        load(queue.get(order.get(pos)));
    }

    /** Pauses if playing, otherwise plays or resumes. */
    @Override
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

    @Override
    public void next() {
        if (order.isEmpty()) {
            return;
        }
        if (hasNext()) {
            pos++;
        } else if (repeat.get()) {
            pos = 0;
        } else {
            return;
        }
        load(queue.get(order.get(pos)));
    }


    @Override
    public void previous() {
        if (player == null) {
            return;
        }
        if (currentTime.get().greaterThan(RESTART_THRESHOLD) || !hasPrevious()) {
            player.seek(Duration.ZERO);
        } else {
            pos--;
            load(queue.get(order.get(pos)));
        }
    }

    /** Jumps to a point in the song, from 0.0 (start) to 1.0 (end). */
    @Override
    public void seek(double fraction) {
        Duration total = totalTime.get();
        if (player == null || total == null || total.isUnknown() || total.lessThanOrEqualTo(Duration.ZERO)) {
            return;
        }
        double clamped = Math.max(0.0, Math.min(1.0, fraction));
        player.seek(total.multiply(clamped));
    }

    @Override
    public void stop() {
        release();
        queue = List.of();
        order = List.of();
        pos = -1;
        currentSong.set(null);
    }

    /** Releases the media player. Call when the app closes. */
    @Override
    public void dispose() {
        stop();
    }

    // ---- Internals ----

    private boolean hasNext() {
        return pos >= 0 && pos < order.size() - 1;
    }

    private boolean hasPrevious() {
        return pos > 0;
    }


    private void buildOrder(int firstIndex) {
        List<Integer> indexes = new ArrayList<>();
        for (int i = 0; i < queue.size(); i++) {
            indexes.add(i);
        }
        if (shuffle.get()) {
            indexes.remove(Integer.valueOf(firstIndex));
            Collections.shuffle(indexes);
            indexes.add(0, firstIndex);
            pos = 0;
        } else {
            pos = firstIndex;
        }
        order = indexes;
    }

    private void load(Song song) {
        release();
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

    /** Moves on to the next song, or stops at the end of the queue. */
    private void songEnded() {
        if (hasNext() || repeat.get()) {
            next();
        } else if (player != null) {
            player.stop();   // back to the start, ready to be played again
        }
    }

    private void fail(String reason) {
        release();
        if (errorHandler != null) {
            errorHandler.accept("Could not play this song" + (reason == null ? "" : ": " + reason));
        }
    }

    private void release() {
        MediaPlayer old = player;
        player = null;   // set first, so late callbacks from the old player are ignored
        if (old != null) {
            old.volumeProperty().unbind();
            old.dispose();
        }
        playing.set(false);
        currentTime.set(Duration.ZERO);
        totalTime.set(Duration.ZERO);
    }
}