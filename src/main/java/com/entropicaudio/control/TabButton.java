package com.entropicaudio.control;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.kordamp.ikonli.javafx.FontIcon;

public class TabButton extends VBox {

    private static final Color COLOR_ACTIVE   = Color.web("#00ff88");
    private static final Color COLOR_INACTIVE = Color.web("#336655");

    private final FontIcon icon  = new FontIcon();
    private final Label    label = new Label();

    public TabButton() {
        super(4);
        setAlignment(Pos.CENTER);
        setStyle("-fx-cursor: hand; -fx-background-color: transparent;");

        icon.setIconSize(24);
        icon.setIconColor(COLOR_INACTIVE);

        label.setStyle("-fx-font-size: 10px; -fx-font-family: 'Courier New'; -fx-text-fill: #336655;");

        getChildren().addAll(icon, label);
    }

    // ── Properties ────────────────────────────────────────────────────────────

    public void setIconLiteral(String literal) { icon.setIconLiteral(literal); }
    public String getIconLiteral()             { return icon.getIconLiteral(); }

    public void setText(String text)           { label.setText(text); }
    public String getText()                    { return label.getText(); }

    // ── Selection state ───────────────────────────────────────────────────────

    public void setSelected(boolean selected) {
        setStyle("-fx-cursor: hand; -fx-background-color: " + (selected ? "#004422" : "transparent") + ";");
        icon.setIconColor(selected ? COLOR_ACTIVE : COLOR_INACTIVE);
        label.setStyle("-fx-font-size: 10px; -fx-font-family: 'Courier New'; -fx-text-fill: " + (selected ? "#00ff88; -fx-font-weight: bold;" : "#336655;"));
    }
}
