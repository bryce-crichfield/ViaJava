package com.entropicaudio.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import org.kordamp.ikonli.javafx.FontIcon;

public class MediaController {
    @FXML private ImageView albumArtBg;
    public void initialize() {
    }

    @FXML
    private void onPlayPauseClicked() {
        // TODO: toggle playback, swap icon mdi2p-play / mdi2p-pause
    }

    @FXML
    private void onPreviousClicked() {
        // TODO
    }

    @FXML
    private void onNextClicked() {
        // TODO
    }

    @FXML
    private void onProgressClicked(MouseEvent event) {
        // TODO: seek to event.getX() / progressTrack.getWidth()
    }

    @FXML
    private void onEqClicked() {
        // TODO: show EffectsView overlay
    }

    @FXML
    private void onBluetoothClicked() {
        // TODO: show DeviceView overlay
    }

    public void updateProgress(double fraction) {
    }

    public void updateTime(int currentSeconds, int totalSeconds) {
        // TODO: format and set currentTimeLabel / totalTimeLabel
    }

    public void updateTrackInfo(String title, String artist, String album) {
        // TODO
    }

    public void updateAlbumArt(String url) {
        // TODO
    }

    public void setBluetoothConnected(boolean connected) {
        // TODO: btIcon opacity 1.0 vs 0.4
    }
}