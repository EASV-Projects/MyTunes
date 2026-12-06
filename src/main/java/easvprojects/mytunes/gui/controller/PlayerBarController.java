package easvprojects.mytunes.gui.controller;

import com.fasterxml.jackson.databind.ser.Serializers;
import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.gui.model.IPlayerModel;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.util.Duration;

public class PlayerBarController extends BaseController{

    @FXML private Label titleLabel;
    @FXML private Label artistLabel;
    @FXML private Button previousButton;
    @FXML private Button playPauseButton;
    @FXML private Button nextButton;
    @FXML private ToggleButton shuffleButton;
    @FXML private ToggleButton repeatButton;
    @FXML private Slider progressSlider;
    @FXML private Label currentTimeLabel;
    @FXML private Label totalTimeLabel;
    @FXML private Slider volumeSlider;

    private IPlayerModel player;
    private boolean updatingSlider;

    public void init(IPlayerModel player) {
        this.player = player;

        BooleanBinding noSong = player.currentSongProperty().isNull();
        previousButton.disableProperty().bind(noSong);
        playPauseButton.disableProperty().bind(noSong);
        nextButton.disableProperty().bind(noSong);
        progressSlider.disableProperty().bind(noSong);

        playPauseButton.textProperty().bind(
                Bindings.when(player.playingProperty()).then("Pause").otherwise("Play"));

        player.currentSongProperty().addListener((obs, old, song) -> showSong(song));
        showSong(player.getCurrentSong());

        shuffleButton.selectedProperty().bindBidirectional(player.shuffleProperty());
        repeatButton.selectedProperty().bindBidirectional(player.repeatProperty());
        volumeSlider.setMin(0);
        volumeSlider.setMax(1);
        volumeSlider.valueProperty().bindBidirectional(player.volumeProperty());

        progressSlider.setMin(0);
        progressSlider.setMax(1);
        player.currentTimeProperty().addListener((obs, old, time) -> updateProgress());
        player.totalTimeProperty().addListener((obs, old, time) -> updateProgress());
        updateProgress();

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

        player.setOnError(message -> Platform.runLater(() -> showError(message)));
    }

    @FXML
    private void onPlayPause() {
        player.togglePlayPause();
    }

    @FXML
    private void onPrevious() {
        player.previous();
    }

    @FXML
    private void onNext() {
        player.next();
    }

    private void showSong(Song song) {
        titleLabel.setText(song == null ? "Nothing playing" : song.getName());
        artistLabel.setText(song == null || song.getArtist() == null ? "" : song.getArtist().getName());
    }

    private void updateProgress() {
        Duration current = player.currentTimeProperty().get();
        Duration total = player.totalTimeProperty().get();

        currentTimeLabel.setText(format(current));
        totalTimeLabel.setText(format(total));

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

    private static String format(Duration duration) {
        if (duration == null || duration.isUnknown() || duration.isIndefinite()) {
            return "0:00";
        }
        int seconds = (int) Math.floor(duration.toSeconds());
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.show();
    }
}