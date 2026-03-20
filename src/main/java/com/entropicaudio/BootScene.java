package com.entropicaudio;

import javafx.animation.AnimationTimer;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * CRT-style boot animation scene. Drives itself via an AnimationTimer through
 * 6 phases mirroring the p5.js sketch:
 *   0 – phosphor flash / bloom line
 *   1 – terminal log fade-in with CRT flicker
 *   2 – log fade-out, ring appears and fills
 *   3 – VIA logo letter-spreads in
 *   4 – final horizontal scanline wipe
 *   5 – brief idle hold, then fade-to-black → onComplete
 */
public class BootScene {

    // ── Palette ───────────────────────────────────────────────────────────────

    private static final String GREEN  = "#00ff88";
    private static final String GREEN2 = "#00cc66";
    private static final String GREEN3 = "#009944";
    private static final String GREEN4 = "#004422";

    // ── Boot log content ──────────────────────────────────────────────────────

    private static final String[] BOOT_LINES = {
        "BIOS v2.1.4  // VIA SYSTEMS",
        "CPU: ARM Cortex-A72 @ 1800MHz",
        "MEM: 3927MB / 4096MB OK",
        "",
        "Initializing VIA kernel...",
        "Loading display driver......... OK",
        "Loading OBD-II interface........ OK",
        "Loading Bluetooth (BlueZ)....... OK",
        "Loading GPS daemon.............. OK",
        "Loading audio pipeline.......... OK",
        "Loading CAN bus interface....... OK",
        "",
        "All systems nominal.",
        "Starting VIA core...",
    };

    // ── Scene / canvas ────────────────────────────────────────────────────────

    private final Scene scene;
    private final GraphicsContext gc;   // main animation canvas
    private final GraphicsContext sGc;  // static overlay: scanlines + vignette
    private AnimationTimer timer;
    private final Runnable onComplete;
    private AudioClip bootClip;

    private final double W, H;

    // ── Animation state ───────────────────────────────────────────────────────

    private int    phase        = 0;
    private double phaseT       = 0;
    private long   lastNano     = -1;
    private boolean completeFired = false;

    private double masterAlpha   = 0;
    private double phosphorFlash = 0;
    private double bloomW        = 0;

    private final List<String> logLines = new ArrayList<>();
    private int    logIndex   = 0;
    private double logTimer   = 0;
    private double logAlpha   = 0;
    private double cursorBlink = 0;

    private double ringAlpha    = 0;
    private double ringProgress = 0;
    private double ringRot      = 0;
    private double logoAlpha    = 0;
    private double logoSpread   = 28;
    private double scanLineY    = -2;
    private double finalScanAlpha = 0;
    private double flickerAlpha = 1;
    private double flickerTimer = 0;
    private double fadeAlpha    = 0;

    // ── Construction ──────────────────────────────────────────────────────────

    public BootScene(double width, double height, Runnable onComplete) {
        this.W = width;
        this.H = height;
        this.onComplete = onComplete;

        Canvas mainCanvas    = new Canvas(width, height);
        Canvas overlayCanvas = new Canvas(width, height);
        overlayCanvas.setMouseTransparent(true);

        gc  = mainCanvas.getGraphicsContext2D();
        sGc = overlayCanvas.getGraphicsContext2D();

        StackPane root = new StackPane(mainCanvas, overlayCanvas);
        root.setStyle("-fx-background-color: black;");
        scene = new Scene(root, width, height, Color.BLACK);

        buildScanlines();

        URL bootUrl = getClass().getResource("/com/entropicaudio/assets/sounds/future_ui/old_terminal_computing_3.wav");
        if (bootUrl != null) {
            bootClip = new AudioClip(bootUrl.toExternalForm());
            bootClip.play();
        }

        startTimer();
    }

    public Scene getScene() { return scene; }

    // ── Static overlay ────────────────────────────────────────────────────────

    /** Draws scanlines + vignette once on the overlay canvas. */
    private void buildScanlines() {
        sGc.setFill(Color.rgb(0, 0, 0, 0.38));
        for (double y = 0; y < H; y += 3) {
            sGc.fillRect(0, y, W, 1);
        }
        RadialGradient vignette = new RadialGradient(
                0, 0, W / 2, H / 2, H * 0.85,
                false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.TRANSPARENT),
                new Stop(1, Color.rgb(0, 0, 0, 0.72))
        );
        sGc.setFill(vignette);
        sGc.fillRect(0, 0, W, H);
    }

    // ── Animation loop ────────────────────────────────────────────────────────

    private void startTimer() {
        timer = new AnimationTimer() {
            @Override public void handle(long now) {
                double dt = (lastNano < 0) ? 0.016 : Math.min((now - lastNano) / 1_000_000_000.0, 0.05);
                lastNano = now;
                tick(dt);
            }
        };
        timer.start();
    }

    private void tick(double dt) {
        phaseT += dt;

        // Clear
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, W, H);

        // ── Phase 0: phosphor power-on flash + bloom line ─────────────────────
        if (phase == 0) {
            phosphorFlash = easeOut(phaseT / 0.08) * (1 - easeIn((phaseT - 0.04) / 0.1));
            bloomW = clamp(phaseT / 0.06, 0, 1);
            if (phaseT > 0.06) {
                gc.save();
                gc.setGlobalAlpha(clamp((phaseT - 0.04) / 0.08, 0, 1));
                gc.setFill(Color.web(GREEN));
                gc.fillRect(0, H / 2 - 1, W * bloomW, 2);
                gc.restore();
            }
            if (phaseT > 0.25) { phase = 1; phaseT = 0; }
        }

        // ── Phase 1: terminal log scrolls in with CRT flicker ─────────────────
        if (phase == 1) {
            masterAlpha = lerp(0, 1, easeOut(phaseT / 1.4));

            flickerTimer += dt;
            if (flickerTimer > 0.07 + Math.random() * 0.08) {
                flickerAlpha = 0.7 + Math.random() * 0.3;
                flickerTimer = 0;
            }
            flickerAlpha = lerp(flickerAlpha, 1, dt * 6);

            logAlpha = masterAlpha * flickerAlpha;
            logTimer += dt;
            int expected = (int) (logTimer / 0.13);
            while (logIndex < expected && logIndex < BOOT_LINES.length) {
                logLines.add(BOOT_LINES[logIndex++]);
            }

            drawLog(logAlpha);
            applyFlicker(masterAlpha * flickerAlpha);
            drawCorners(masterAlpha * 0.5);

            if (phaseT > 2.2) { phase = 2; phaseT = 0; }
        }

        // ── Phase 2: log fades out, ring appears and arc fills ─────────────────
        if (phase == 2) {
            masterAlpha  = 1;
            logAlpha     = lerp(1, 0, easeIn(phaseT / 0.5));
            ringAlpha    = easeOut(clamp(phaseT / 0.6, 0, 1));
            ringProgress = easeOut(clamp((phaseT - 0.1) / 1.0, 0, 1));
            ringRot     += dt * 0.8;

            drawLog(logAlpha);
            drawRing(W / 2, H / 2, ringAlpha, ringProgress, ringRot);
            drawCorners(easeOut(phaseT / 0.5));

            if (phaseT > 1.4) { phase = 3; phaseT = 0; }
        }

        // ── Phase 3: VIA logo letter-spreads in ───────────────────────────────
        if (phase == 3) {
            ringRot    += dt * 0.8;
            logoAlpha   = easeOut(clamp(phaseT / 0.5, 0, 1));
            logoSpread  = lerp(28, 6, easeOut(clamp(phaseT / 0.6, 0, 1)));

            drawRing(W / 2, H / 2, 1, 1, ringRot);
            drawCorners(1);
            drawLogo(logoAlpha, logoSpread);

            if (phaseT > 0.9) { phase = 4; phaseT = 0; scanLineY = -2; }
        }

        // ── Phase 4: horizontal scanline wipes from top to bottom ─────────────
        if (phase == 4) {
            ringRot      += dt * 0.8;
            finalScanAlpha = clamp(phaseT / 0.1, 0, 1) * clamp((0.6 - phaseT) / 0.3, 0, 1);
            scanLineY    += dt * 520;
            if (scanLineY > H + 2) scanLineY = H + 2;

            drawRing(W / 2, H / 2, 1, 1, ringRot);
            drawCorners(1);
            drawLogo(1, 6);
            drawFinalScanline(scanLineY, finalScanAlpha);

            if (phaseT > 0.9) { phase = 5; phaseT = 0; }
        }

        // ── Phase 5: idle hold → fade to black → onComplete ───────────────────
        if (phase == 5) {
            ringRot += dt * 0.5;
            drawRing(W / 2, H / 2, 1, 1, ringRot);
            drawCorners(1);
            drawLogo(1, 6);

            // Fade out starts after a brief hold
            fadeAlpha = clamp((phaseT - 0.5) / 0.6, 0, 1);
            if (fadeAlpha > 0) {
                gc.save();
                gc.setGlobalAlpha(fadeAlpha);
                gc.setFill(Color.BLACK);
                gc.fillRect(0, 0, W, H);
                gc.restore();
            }

            if (phaseT > 1.2 && !completeFired) {
                completeFired = true;
                timer.stop();
                if (onComplete != null) onComplete.run();
            }
        }

        drawPhosphorFlash(phosphorFlash);
    }

    // ── Draw helpers ──────────────────────────────────────────────────────────

    /**
     * Ring with tick marks and a progress arc.
     * Angles follow the screen-space convention (angle 0 = right, increases clockwise).
     * JavaFX arc angles are math-space (CCW from positive x-axis), so startAngle=90 → top.
     */
    private void drawRing(double cx, double cy, double alpha, double progress, double rot) {
        if (alpha <= 0.01) return;
        gc.save();
        gc.setGlobalAlpha(alpha);

        // Dim background circles
        gc.beginPath();
        gc.arc(cx, cy, 54, 54, 0, 360);
        gc.setStroke(Color.web(GREEN4, 0.8));
        gc.setLineWidth(1);
        gc.stroke();

        gc.beginPath();
        gc.arc(cx, cy, 44, 44, 0, 360);
        gc.setStroke(Color.web(GREEN4, 0.5));
        gc.setLineWidth(0.5);
        gc.stroke();

        // Rotating tick marks (screen-space radians, cos/sin work in y-down coords)
        for (int i = 0; i < 12; i++) {
            double angle = (i / 12.0) * Math.PI * 2 + rot;
            boolean major = (i % 3 == 0);
            gc.save();
            gc.setGlobalAlpha(alpha * (major ? 0.9 : 0.3));
            gc.beginPath();
            gc.moveTo(cx + Math.cos(angle) * 50, cy + Math.sin(angle) * 50);
            gc.lineTo(cx + Math.cos(angle) * 58, cy + Math.sin(angle) * 58);
            gc.setStroke(Color.web(GREEN2));
            gc.setLineWidth(major ? 1.5 : 0.8);
            gc.stroke();
            gc.restore();
        }

        // Bright progress arc: startAngle=90 (top) sweeping clockwise (positive = CW in JavaFX canvas)
        if (progress > 0.001) {
            gc.beginPath();
            gc.arc(cx, cy, 54, 54, 90, progress * 360);
            gc.setStroke(Color.web(GREEN));
            gc.setLineWidth(2.5);
            gc.setLineCap(StrokeLineCap.ROUND);
            gc.stroke();

            // Dot at the arc tip — use screen-space angle for position math
            double arcEndRad = -Math.PI / 2 + Math.PI * 2 * progress;
            double ex = cx + Math.cos(arcEndRad) * 54;
            double ey = cy + Math.sin(arcEndRad) * 54;
            gc.beginPath();
            gc.arc(ex, ey, 3.5, 3.5, 0, 360);
            gc.setFill(Color.web(GREEN));
            gc.fill();
        }

        gc.restore();
    }

    /** Corner bracket decorations. */
    private void drawCorners(double alpha) {
        if (alpha <= 0.01) return;
        double pad = 18, size = 22;
        gc.save();
        gc.setGlobalAlpha(alpha);
        gc.setStroke(Color.web(GREEN2));
        gc.setLineWidth(1.5);

        double[][] corners = {
            {pad,     pad,     1,  1},
            {W - pad, pad,    -1,  1},
            {pad,     H - pad, 1, -1},
            {W - pad, H - pad,-1, -1},
        };
        for (double[] c : corners) {
            double x = c[0], y = c[1], sx = c[2], sy = c[3];
            gc.beginPath();
            gc.moveTo(x + sx * size, y);
            gc.lineTo(x, y);
            gc.lineTo(x, y + sy * size);
            gc.stroke();
        }
        gc.restore();
    }

    /** Scrolling terminal log with blinking cursor. */
    private void drawLog(double alpha) {
        if (alpha <= 0.01) return;
        gc.save();
        gc.setGlobalAlpha(alpha);
        gc.setFont(Font.font("Courier New", 13));
        gc.setTextBaseline(VPos.BASELINE);
        gc.setTextAlign(TextAlignment.LEFT);

        double lh     = 19;
        double startY = H / 2 - 130;
        double x      = W / 2 - 240;

        for (int i = 0; i < logLines.size(); i++) {
            String line = logLines.get(i);
            if (line.isEmpty()) continue;
            boolean header = line.startsWith("BIOS") || line.startsWith("All") || line.startsWith("Starting");
            gc.setFill(Color.web(header ? GREEN : GREEN3));
            gc.fillText(line, x, startY + i * lh);
        }

        // Blinking block cursor while log is still printing
        if (logIndex < BOOT_LINES.length) {
            cursorBlink += 0.06;
            if (Math.sin(cursorBlink * Math.PI) > 0) {
                gc.setFill(Color.web(GREEN));
                gc.fillRect(x, startY + logLines.size() * lh - 3, 8, 13);
            }
        }
        gc.restore();
    }

    /**
     * VIA logo with animated letter-spread.
     * Courier New is monospace so we manually space each character.
     * charW ≈ 52 * 0.606 for Courier New (empirically ~31.5px at 52pt).
     */
    private void drawLogo(double alpha, double spread) {
        if (alpha <= 0.01) return;
        gc.save();

        Font logoFont = Font.font("Courier New", FontWeight.BOLD, 52);
        gc.setFont(logoFont);
        gc.setTextBaseline(VPos.CENTER);
        gc.setTextAlign(TextAlignment.LEFT);

        String text  = "VIA";
        double charW = 31.5;
        double totalW = text.length() * charW + (text.length() - 1) * spread;
        double startX = W / 2 - totalW / 2;
        double cy     = H / 2 + 6;

        // Glow shadow pass
        gc.setGlobalAlpha(alpha * 0.12);
        gc.setFill(Color.web(GREEN));
        for (int i = 0; i < text.length(); i++) {
            gc.fillText(String.valueOf(text.charAt(i)), startX + i * (charW + spread), cy);
        }

        // Main text pass
        gc.setGlobalAlpha(alpha);
        gc.setFill(Color.web(GREEN));
        for (int i = 0; i < text.length(); i++) {
            gc.fillText(String.valueOf(text.charAt(i)), startX + i * (charW + spread), cy);
        }

        // Subtitle
        gc.setGlobalAlpha(alpha * 0.7);
        gc.setFont(Font.font("Courier New", 11));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.web(GREEN3));
        gc.fillText("HEAD UNIT  v2.1.0", W / 2, cy + 38);

        gc.restore();
    }

    /** Full-screen phosphor flash (white bloom that fades, with black bars compressing in). */
    private void drawPhosphorFlash(double v) {
        if (v <= 0.01) return;
        gc.save();
        gc.setGlobalAlpha(v);
        gc.setFill(Color.web("#efffee"));
        gc.fillRect(0, 0, W, H);

        double h = H * v * 0.45;
        gc.setGlobalAlpha(v * 0.6);
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, W, (H - h) / 2);
        gc.fillRect(0, (H + h) / 2, W, (H - h) / 2);
        gc.restore();
    }

    /** Bright horizontal line that sweeps down the screen. */
    private void drawFinalScanline(double y, double alpha) {
        if (alpha <= 0.01) return;
        gc.save();
        gc.setGlobalAlpha(alpha * 0.7);
        LinearGradient grd = new LinearGradient(
                0, y - 2, 0, y + 2,
                false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.TRANSPARENT),
                new Stop(0.5, Color.web(GREEN)),
                new Stop(1, Color.TRANSPARENT)
        );
        gc.setFill(grd);
        gc.fillRect(0, y - 2, W, 4);
        gc.restore();
    }

    /** Darkens the whole frame to simulate random CRT brightness dips. */
    private void applyFlicker(double alpha) {
        if (alpha >= 1) return;
        gc.save();
        gc.setGlobalAlpha(1 - alpha);
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, W, H);
        gc.restore();
    }

    // ── Easing / math ─────────────────────────────────────────────────────────

    private static double easeOut(double t) { t = Math.min(t, 1); return 1 - (1-t)*(1-t)*(1-t); }
    private static double easeIn(double t)  { t = Math.min(t, 1); return t * t; }
    private static double lerp(double a, double b, double t) { return a + (b-a) * clamp(t, 0, 1); }
    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }
}
