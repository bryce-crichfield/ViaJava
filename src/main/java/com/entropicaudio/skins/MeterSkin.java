package com.entropicaudio.skins;

import com.entropicaudio.control.MeterControl;
import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.geometry.size.FloatSize;
import com.github.weisj.jsvg.parser.SVGLoader;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.SkinBase;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class MeterSkin extends SkinBase<MeterControl> {

    // ── Layout constants ──────────────────────────────────────────────────────

    private static final double FACE_W  = 200;
    private static final double FACE_H  = 20;
    private static final double PIP_W   = 7;
    private static final double PIP_H   = 12;
    private static final double PIP_GAP = 2;

    // ── Palette (mirrors BootScene) ───────────────────────────────────────────
    //   active normal  → GREEN2  #00cc66
    //   active warn    → GREEN   #00ff88
    //   inactive       → GREEN4  #003318  (slightly lighter than #004422 for visibility)

    private static final int[] COL_ACTIVE   = { 0x00, 0xcc, 0x66 };
    private static final int[] COL_WARN     = { 0x00, 0xff, 0x88 };
    private static final int[] COL_INACTIVE = { 0x00, 0x33, 0x18 };

    // ── State ─────────────────────────────────────────────────────────────────

    private final List<ImageView> pipViews = new ArrayList<>();
    private Image activeImage;
    private Image warnImage;
    private Image inactiveImage;

    // ── Construction ──────────────────────────────────────────────────────────

    public MeterSkin(MeterControl control) {
        super(control);

        // Face background
        ImageView faceView = renderSVG("/com/entropicaudio/assets/gauge_face.svg", FACE_W, FACE_H);

        // Pip images — white pip SVG colorized to three variants
        BufferedImage pipSrc = renderSVGToBuffer("/com/entropicaudio/assets/gauge_pip.svg", PIP_W, PIP_H);
        activeImage   = colorize(pipSrc, COL_ACTIVE);
        warnImage     = colorize(pipSrc, COL_WARN);
        inactiveImage = colorize(pipSrc, COL_INACTIVE);

        // Build pip ImageViews positioned over the face
        int   count  = control.getPipCount();
        double totalW = count * PIP_W + (count - 1) * PIP_GAP;
        double startX = (FACE_W - totalW) / 2.0;
        double pipY   = (FACE_H - PIP_H)  / 2.0;

        Pane pipLayer = new Pane();
        pipLayer.setPrefSize(FACE_W, FACE_H);
        pipLayer.setMaxSize(FACE_W, FACE_H);

        for (int i = 0; i < count; i++) {
            ImageView pip = new ImageView(inactiveImage);
            pip.setLayoutX(startX + i * (PIP_W + PIP_GAP));
            pip.setLayoutY(pipY);
            pipViews.add(pip);
            pipLayer.getChildren().add(pip);
        }

        // Overlay face + pips in a Pane
        Pane gauge = new Pane(faceView, pipLayer);
        gauge.setPrefSize(FACE_W, FACE_H);
        gauge.setMaxSize(FACE_W, FACE_H);

        // Label below
        Label label = new Label();
        label.textProperty().bind(control.meterLabelProperty());
        label.setTextFill(Color.web("#009944"));
        label.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 10px;");

        VBox root = new VBox(4, gauge, label);
        root.setAlignment(Pos.CENTER);
        getChildren().add(root);

        // Respond to value/max/threshold changes
        control.meterValueProperty().addListener((obs, o, n) -> updatePips());
        control.meterMaxProperty().addListener((obs, o, n)   -> updatePips());
        control.warnThresholdProperty().addListener((obs, o, n) -> updatePips());

        updatePips();
    }

    // ── Pip update ────────────────────────────────────────────────────────────

    private void updatePips() {
        MeterControl c       = getSkinnable();
        int          count   = c.getPipCount();
        float        max     = c.getMeterMax();
        float        val     = Math.max(0, Math.min(c.getMeterValue(), max));
        float        warn    = c.getWarnThreshold();
        int          litCount = max > 0 ? Math.round(val / max * count) : 0;

        for (int i = 0; i < pipViews.size(); i++) {
            boolean lit        = i < litCount;
            boolean isWarnZone = (i + 1f) / count > warn;
            pipViews.get(i).setImage(lit ? (isWarnZone ? warnImage : activeImage) : inactiveImage);
        }
    }

    // ── SVG rendering ─────────────────────────────────────────────────────────

    private ImageView renderSVG(String path, double w, double h) {
        BufferedImage img = renderSVGToBuffer(path, w, h);
        return img != null ? new ImageView(SwingFXUtils.toFXImage(img, null)) : new ImageView();
    }

    private BufferedImage renderSVGToBuffer(String path, double w, double h) {
        try {
            var stream = getClass().getResourceAsStream(path);
            if (stream == null) throw new IllegalArgumentException("SVG not found: " + path);

            SVGDocument doc = new SVGLoader().load(stream);
            FloatSize   sz  = doc.size();

            BufferedImage img = new BufferedImage((int) w, (int) h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D    g   = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_RENDERING,    RenderingHints.VALUE_RENDER_QUALITY);
            g.scale(w / sz.width, h / sz.height);
            doc.render(null, g);
            g.dispose();
            return img;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ── Colorize ──────────────────────────────────────────────────────────────

    /**
     * Multiplies every pixel of src (assumed white fill on transparent bg)
     * by the given RGB tint.  Alpha is preserved unchanged.
     */
    private Image colorize(BufferedImage src, int[] rgb) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a  = (argb >> 24) & 0xff;
                int sr = (argb >> 16) & 0xff;
                int sg = (argb >>  8) & 0xff;
                int sb =  argb        & 0xff;
                int nr = rgb[0] * sr / 255;
                int ng = rgb[1] * sg / 255;
                int nb = rgb[2] * sb / 255;
                out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
        return SwingFXUtils.toFXImage(out, null);
    }
}
