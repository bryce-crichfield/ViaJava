package com.entropicaudio.skins;

import com.entropicaudio.control.DialControl;
import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.geometry.size.FloatSize;
import com.github.weisj.jsvg.parser.SVGLoader;
import javafx.scene.control.Label;
import javafx.scene.control.SkinBase;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.transform.Rotate;
import javafx.embed.swing.SwingFXUtils;
import javax.xml.parsers.DocumentBuilderFactory;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javafx.scene.image.ImageView;
import javafx.scene.Group;

public class DialSkin extends SkinBase<DialControl> {

    private static final double SIZE = 100;

    public DialSkin(DialControl control) {
        super(control);

        // --- Dial face via JSVG ---
        ImageView dialFaceView = loadSVGAsImageView("/com/entropicaudio/assets/dial_face.svg", SIZE, SIZE);

        // --- Needle via SVGPath (single path, no color info needed from file) ---
        ImageView needleView = loadSVGAsImageView("/com/entropicaudio/assets/dial_needle.svg", SIZE, SIZE);

        // Needle image is 100x100, pivot is at its center (50,50)
        Rotate rotate = new Rotate(0, 50, 50);
        rotate.angleProperty().bind(
                control.dialValueProperty()
                        .multiply(270.0)
                        .divide(control.dialMaxProperty())
                        .subtract(135.0)  // -135° = 7 o'clock start position
        );

        Group needleGroup = new Group(needleView);
        needleGroup.getTransforms().add(rotate);

        // --- Overlay pane ---
        Pane overlayPane = new Pane(dialFaceView, needleGroup);
        overlayPane.setPrefSize(SIZE, SIZE);
        overlayPane.setMaxSize(SIZE, SIZE);

        // --- Label ---
        Label label = new Label();
        label.textProperty().bind(control.dialLabelProperty());
        label.setTextFill(Color.WHITE);

        // --- Root ---
        VBox root = new VBox(4, overlayPane, label);
        root.setAlignment(javafx.geometry.Pos.CENTER);

        getChildren().add(root);
    }

    private ImageView loadSVGAsImageView(String resourcePath, double width, double height) {
        try {
            var stream = getClass().getResourceAsStream(resourcePath);
            if (stream == null) throw new IllegalArgumentException("SVG not found: " + resourcePath);

            SVGLoader loader = new SVGLoader();
            SVGDocument document = loader.load(stream);

            BufferedImage image = new BufferedImage((int) width, (int) height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = image.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Scale to fit the target size
            FloatSize svgSize = document.size();
            double scaleX = width / svgSize.width;
            double scaleY = height / svgSize.height;
            g2d.scale(scaleX, scaleY);

            document.render(null, g2d);
            g2d.dispose();

            return new ImageView(SwingFXUtils.toFXImage(image, null));

        } catch (Exception e) {
            e.printStackTrace();
            return new ImageView();
        }
    }

    private String loadSVGPathData(String resourcePath, int pathIndex) throws Exception {
        var stream = getClass().getResourceAsStream(resourcePath);
        if (stream == null) throw new IllegalArgumentException("SVG not found: " + resourcePath);
        var doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(stream);
        var pathNodes = doc.getElementsByTagName("path");
        if (pathNodes.getLength() <= pathIndex)
            throw new IllegalArgumentException("No path at index " + pathIndex + ": " + resourcePath);
        return pathNodes.item(pathIndex)
                .getAttributes()
                .getNamedItem("d")
                .getNodeValue();
    }
}
