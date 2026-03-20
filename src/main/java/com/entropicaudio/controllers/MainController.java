package com.entropicaudio.controllers;

import com.entropicaudio.control.TabButton;
import javafx.animation.*;
import javafx.scene.media.AudioClip;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class MainController {

    @FXML private Pane topBar;
    @FXML private Label tabTitleLabel;
    @FXML private Label clockLabel;
    @FXML private HBox tabBar;
    @FXML private StackPane contentArea;
    @FXML private StackPane attractExitButton;

    // Content views
    @FXML private Parent engineView;
    @FXML private StackPane mediaView;
    @FXML private VBox cameraView;

    // Controllers
    @FXML private EngineController engineViewController;
    @FXML private MediaController mediaViewController;

    // Tabs
    @FXML private TabButton engineTab;
    @FXML private TabButton mediaTab;
    @FXML private TabButton deviceTab;
    @FXML private TabButton cameraTab;

    private static final String[] TAB_TITLES = {"ENGINE", "MEDIA", "DEVICE", "CAMERA"};
    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private int currentTab = 0;
    private boolean attractMode = false;

    private AudioClip tabSwitchClip;
    private AudioClip uiClickClip;

    @FXML
    public void initialize() {
        tabSwitchClip = loadClip("future_ui/beep.wav");
        uiClickClip   = loadClip("future_ui/beep..wav");
        startClock();
        switchTab(0);
    }

    private AudioClip loadClip(String filename) {
        var url = getClass().getResource("/com/entropicaudio/assets/sounds/" + filename);
        return url != null ? new AudioClip(url.toExternalForm()) : null;
    }

    // ── Clock ─────────────────────────────────────────────────────────────────

    private void startClock() {
        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e ->
                clockLabel.setText(LocalTime.now().format(CLOCK_FMT))
        ));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.playFromStart();
        clockLabel.setText(LocalTime.now().format(CLOCK_FMT));
    }

    // ── Attract mode ──────────────────────────────────────────────────────────

    private void setAttractMode(boolean active) {
        attractMode = active;
        attractExitButton.setVisible(active);
        animateHeight(topBar, active ? 0 : 50);
        animateHeight(tabBar, active ? 0 : 70);
    }

    private void animateHeight(Region region, double targetHeight) {
        KeyValue kv = new KeyValue(region.prefHeightProperty(), targetHeight, Interpolator.EASE_BOTH);
        KeyFrame kf = new KeyFrame(Duration.millis(300), kv);
        new Timeline(kf).play();
    }

    // ── Tab switching ─────────────────────────────────────────────────────────

    @FXML private void onEngineTabClicked() { beep(); switchTab(0); }
    @FXML private void onMediaTabClicked()  { beep(); switchTab(1); }
    @FXML private void onDeviceTabClicked() { beep(); switchTab(2); }
    @FXML private void onCameraTabClicked() { beep(); switchTab(3); }

    private void beep() {
        if (tabSwitchClip != null) tabSwitchClip.play();
    }

    private void switchTab(int index) {
        currentTab = index;
        tabTitleLabel.setText(TAB_TITLES[index]);

        engineView.setVisible(index == 0);
        if (mediaView  != null) mediaView.setVisible(index == 1);
        if (cameraView != null) cameraView.setVisible(index == 2);

        TabButton[] tabs = { engineTab, mediaTab, deviceTab, cameraTab };
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].setSelected(i == index);
        }
    }
}
