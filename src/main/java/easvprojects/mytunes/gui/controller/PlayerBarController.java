package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.gui.model.PlayerModel;
import easvprojects.mytunes.gui.util.Avatars;
import easvprojects.mytunes.gui.util.Theme;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

// Controls the music player bar and handles playback controls and progress updates.
public class PlayerBarController extends BaseController {

    private final PlayerModel player; // Handles the actual music playback.

    @FXML
    private HBox root; // Main container of the player bar.
    @FXML
    private StackPane coverArt; // Displays the current song's cover representation.
    @FXML
    private Label nowPlayingTitle; // Displays the current song title.
    @FXML
    private Label nowPlayingArtist; // Displays the current artist.
    @FXML
    private Button previousButton; // Button for playing the previous song.
    @FXML
    private Button playPauseButton; // Button for starting or pausing playback.
    @FXML
    private Region playPauseIcon; // Displays the play or pause icon.
    @FXML
    private Button nextButton; // Button for playing the next song.
    @FXML
    private ToggleButton shuffleToggle; // Enables or disables shuffle mode.
    @FXML
    private ToggleButton repeatToggle; // Enables or disables repeat mode.
    @FXML
    private Slider progressSlider; // Allows the user to change the playback position.
    @FXML
    private ProgressBar progressBar; // Shows the current playback progress.
    @FXML
    private Label currentTimeLabel; // Displays the current playback time.
    @FXML
    private Label totalTimeLabel; // Displays the total song duration.
    @FXML
    private Slider volumeSlider; // Allows the user to adjust the volume.
    @FXML
    private ProgressBar volumeBar; // Visually displays the current volume level.
    private Navigator navigator; // Handles navigation between application views.
    private boolean updatingSlider; // Prevents automatic slider updates from triggering seeking.

    // Creates the controller with the shared player model.
    public PlayerBarController(PlayerModel player) {
        this.player = player;
    }

    // Converts a song duration into a readable time format.
    private static String format(Duration duration) {
        if (duration == null || duration.isUnknown() || duration.isIndefinite()) {
            return "0:00";
        }
        long seconds = (long) duration.toSeconds();
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        return hours > 0
                ? String.format("%d:%02d:%02d", hours, minutes, secs)
                : String.format("%d:%02d", minutes, secs);
    }

    // Sets the navigator used to switch between views.
    public void init(Navigator navigator) {
        this.navigator = navigator;
    }

    @Override
    // Returns the root node of the player bar.
    protected Node rootNode() {
        return root;
    }

    @FXML
    // Initializes the player bar and connects its controls to the player model.
    private void initialize() {
        BooleanBinding noSong = player.currentSongProperty().isNull(); // Checks whether a song is currently selected.
        previousButton.disableProperty().bind(noSong);
        nextButton.disableProperty().bind(noSong);
        progressSlider.disableProperty().bind(noSong);

        // Updates the play/pause icon whenever playback state changes.
        player.playingProperty().addListener((obs, was, playing) -> showPlayIcon(playing));
        showPlayIcon(player.playingProperty().get());

        // Updates the displayed song information when the current song changes.
        player.currentSongProperty().addListener((obs, old, song) -> showSong(song));
        showSong(player.getCurrentSong());

        // Connects the shuffle and repeat buttons to the player model.
        shuffleToggle.selectedProperty().bindBidirectional(player.shuffleProperty());
        repeatToggle.selectedProperty().bindBidirectional(player.repeatProperty());
        repeatToggle.setTooltip(new Tooltip("Repeat queue"));

        // Connects the volume slider to the player's volume setting.
        volumeSlider.setMin(0);
        volumeSlider.setMax(1);
        volumeSlider.valueProperty().bindBidirectional(player.volumeProperty());
        volumeBar.progressProperty().bind(volumeSlider.valueProperty());

        // Sets up the playback progress slider and time labels.
        progressSlider.setMin(0);
        progressSlider.setMax(1);
        progressBar.progressProperty().bind(progressSlider.valueProperty());
        player.currentTimeProperty().addListener((obs, old, time) -> updateProgress());
        player.totalTimeProperty().addListener((obs, old, time) -> updateProgress());
        updateProgress();

        // Seeks to a new position when the user changes the progress slider.
        progressSlider.valueProperty().addListener((obs, old, value) -> {
            if (!updatingSlider && !progressSlider.isValueChanging()) {
                player.seek(value.doubleValue());
            }
        });
        progressSlider.valueChangingProperty().addListener((obs, was, changing) -> {
            if (!changing) {
                player.seek(progressSlider.getValue());
            }
        });

        // Displays playback errors on the JavaFX application thread.
        player.setOnError(message -> Platform.runLater(() -> showError(message)));
    }

    // Starts playback or pauses the current song.
    public void playPause() {
        if (player.getCurrentSong() == null) {
            navigator.playSongList();
        } else {
            player.togglePlayPause();
        }
    }

    @FXML
    // Handles clicks on the play/pause button.
    private void onPlayPause() {
        playPause();
    }

    @FXML
    // Plays the previous song in the queue.
    private void onPrevious() {
        player.previous();
    }

    @FXML
    // Plays the next song in the queue.
    private void onNext() {
        player.next();
    }

    // Changes the icon depending on whether a song is playing or paused.
    private void showPlayIcon(boolean playing) {
        playPauseIcon.getStyleClass().removeAll("icon-play", "icon-pause");
        playPauseIcon.getStyleClass().add(playing ? "icon-pause" : "icon-play");
    }

    // Updates the displayed title, artist, and cover art of the current song.
    private void showSong(Song song) {
        nowPlayingTitle.setText(song == null ? "Nothing playing" : song.getName());
        nowPlayingArtist.setText(song == null || song.getArtist() == null ? "" : song.getArtist().getName());
        if (song == null) {
            coverArt.getChildren().clear();
        } else {
            coverArt.getChildren().setAll(Avatars.circle(song.getName(), 46));
        }
    }

    // Updates the progress bar, slider, and playback time labels.
    private void updateProgress() {
        Duration current = player.currentTimeProperty().get();
        Duration total = player.totalTimeProperty().get();

        currentTimeLabel.setText(format(current));
        totalTimeLabel.setText(format(total));

        // Avoids moving the slider while the user is dragging it.
        if (progressSlider.isValueChanging()) {
            return;
        }
        double fraction = 0;
        if (current != null && total != null && !total.isUnknown() && total.toMillis() > 0) {
            fraction = Math.max(0, Math.min(1, current.toMillis() / total.toMillis()));
        }
        updatingSlider = true;
        progressSlider.setValue(fraction);
        updatingSlider = false;
    }

    // Displays an error message if something goes wrong during playback.
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.initOwner(window());
        Theme.apply(alert);
        alert.show();
    }
}