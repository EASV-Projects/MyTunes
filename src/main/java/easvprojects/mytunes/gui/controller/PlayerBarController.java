package easvprojects.mytunes.gui.controller;

import easvprojects.mytunes.be.Song;
import easvprojects.mytunes.gui.model.IPlayerModel;
import easvprojects.mytunes.gui.util.Avatars;
import easvprojects.mytunes.gui.util.Theme;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;


public class PlayerBarController extends BaseController {

    @FXML private HBox root;
    @FXML private StackPane coverArt;
    @FXML private Label nowPlayingTitle;
    @FXML private Label nowPlayingArtist;
    @FXML private Button previousButton;
    @FXML private Button playPauseButton;
    @FXML private Region playPauseIcon;
    @FXML private Button nextButton;
    @FXML private ToggleButton shuffleToggle;
    @FXML private ToggleButton repeatToggle;
    @FXML private Slider progressSlider;
    @FXML private ProgressBar progressBar;
    @FXML private Label currentTimeLabel;
    @FXML private Label totalTimeLabel;
    @FXML private Slider volumeSlider;
    @FXML private ProgressBar volumeBar;

    private final IPlayerModel player;
    private Navigator navigator;
    private boolean updatingSlider;

    public PlayerBarController(IPlayerModel player) {
        this.player = player;
    }

    public void init(Navigator navigator) {
        this.navigator = navigator;
    }

    @Override
    protected Node rootNode() {
        return root;
    }

    @FXML
    private void initialize() {
        BooleanBinding noSong = player.currentSongProperty().isNull();
        previousButton.disableProperty().bind(noSong);
        nextButton.disableProperty().bind(noSong);
        progressSlider.disableProperty().bind(noSong);

        player.playingProperty().addListener((obs, was, playing) -> showPlayIcon(playing));
        showPlayIcon(player.playingProperty().get());

        player.currentSongProperty().addListener((obs, old, song) -> showSong(song));
        showSong(player.getCurrentSong());

        shuffleToggle.selectedProperty().bindBidirectional(player.shuffleProperty());
        repeatToggle.selectedProperty().bindBidirectional(player.repeatProperty());
        repeatToggle.setTooltip(new Tooltip("Repeat queue"));

        volumeSlider.setMin(0);
        volumeSlider.setMax(1);
        volumeSlider.valueProperty().bindBidirectional(player.volumeProperty());
        volumeBar.progressProperty().bind(volumeSlider.valueProperty());

        progressSlider.setMin(0);
        progressSlider.setMax(1);
        progressBar.progressProperty().bind(progressSlider.valueProperty());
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

    public void playPause() {
        if (player.getCurrentSong() == null) {
            navigator.playSongList();
        } else {
            player.togglePlayPause();
        }
    }

    @FXML
    private void onPlayPause() {
        playPause();
    }

    @FXML
    private void onPrevious() {
        player.previous();
    }

    @FXML
    private void onNext() {
        player.next();
    }

    private void showPlayIcon(boolean playing) {
        playPauseIcon.getStyleClass().removeAll("icon-play", "icon-pause");
        playPauseIcon.getStyleClass().add(playing ? "icon-pause" : "icon-play");
    }

    private void showSong(Song song) {
        nowPlayingTitle.setText(song == null ? "Nothing playing" : song.getName());
        nowPlayingArtist.setText(song == null || song.getArtist() == null ? "" : song.getArtist().getName());
        if (song == null) {
            coverArt.getChildren().clear();
        } else {
            coverArt.getChildren().setAll(Avatars.circle(song.getName(), 46));
        }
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

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.initOwner(window());
        Theme.apply(alert);
        alert.show();
    }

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
}