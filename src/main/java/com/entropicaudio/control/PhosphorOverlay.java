package com.entropicaudio.control;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/**
 * Transparent CRT overlay — drop this as the last child of any StackPane
 * to get scanlines + vignette + random flicker for free.
 *
 * Usage in FXML:
 *   <StackPane>
 *     <YourContent/>
 *     <CrtOverlay/>
 *   </StackPane>
 */
public class PhosphorOverlay extends Pane {
    // ── Canvases ──────────────────────────────────────────────────────────────

    /** Static layer: scanlines + vignette (rebuilt only on resize). */
    private final Canvas scanlineCanvas = new Canvas();

    /** Dynamic layer: per-frame flicker darkening. */
    private final Canvas flickerCanvas  = new Canvas();

    private final GraphicsContext scanGc;
    private final GraphicsContext flickGc;

    // ── Flicker state (mirrors BootScene) ─────────────────────────────────────

    private double flickerAlpha = 1.0;
    private double flickerTimer = 0.0;
    private long   lastNano     = -1;

    private AnimationTimer timer;

    // ── Construction ──────────────────────────────────────────────────────────

    public PhosphorOverlay() {
        setMouseTransparent(true);
        setPickOnBounds(false);

        scanlineCanvas.setMouseTransparent(true);
        flickerCanvas.setMouseTransparent(true);

        scanGc  = scanlineCanvas.getGraphicsContext2D();
        flickGc = flickerCanvas.getGraphicsContext2D();

        getChildren().addAll(scanlineCanvas, flickerCanvas);

        // Rebuild scanlines whenever the pane is resized
        widthProperty().addListener((obs, o, n)  -> onResize());
        heightProperty().addListener((obs, o, n) -> onResize());

        // Start/stop the flicker timer with the scene lifecycle
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) startTimer();
            else                  stopTimer();
        });
    }

    // ── Resize ────────────────────────────────────────────────────────────────

    private void onResize() {
        double w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        scanlineCanvas.setWidth(w);
        scanlineCanvas.setHeight(h);
        flickerCanvas.setWidth(w);
        flickerCanvas.setHeight(h);

        buildScanlines(w, h);
    }

    /** Draws horizontal scanlines and a radial vignette — identical to BootScene. */
    private void buildScanlines(double w, double h) {
        scanGc.clearRect(0, 0, w, h);

        scanGc.setFill(Color.rgb(0, 0, 0, 0.38));
        for (double y = 0; y < h; y += 3) {
            scanGc.fillRect(0, y, w, 1);
        }

        RadialGradient vignette = new RadialGradient(
                0, 0, w / 2, h / 2, h * 0.85,
                false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.TRANSPARENT),
                new Stop(1, Color.rgb(0, 0, 0, 0.72))
        );
        scanGc.setFill(vignette);
        scanGc.fillRect(0, 0, w, h);
    }

    // ── Flicker loop ──────────────────────────────────────────────────────────

    private void startTimer() {
        if (timer != null) return;
        timer = new AnimationTimer() {
            @Override public void handle(long now) {
                double dt = (lastNano < 0) ? 0.016 : Math.min((now - lastNano) / 1_000_000_000.0, 0.05);
                lastNano = now;
                tickFlicker(dt);
            }
        };
        timer.start();
    }

    private void stopTimer() {
        if (timer == null) return;
        timer.stop();
        timer    = null;
        lastNano = -1;
    }

    /** Randomly dips and recovers brightness — identical to BootScene's flicker logic. */
    private void tickFlicker(double dt) {
        double w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        flickerTimer += dt;
        if (flickerTimer > 0.07 + Math.random() * 0.08) {
            flickerAlpha = 0.7 + Math.random() * 0.3;
            flickerTimer = 0;
        }
        flickerAlpha = lerp(flickerAlpha, 1.0, dt * 6);

        flickGc.clearRect(0, 0, w, h);
        if (flickerAlpha < 0.999) {
            flickGc.setGlobalAlpha(1.0 - flickerAlpha);
            flickGc.setFill(Color.BLACK);
            flickGc.fillRect(0, 0, w, h);
            flickGc.setGlobalAlpha(1.0);
        }
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * Math.max(0, Math.min(1, t));
    }
}
