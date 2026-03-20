package com.entropicaudio.control;

import com.entropicaudio.skins.DialSkin;
import javafx.beans.property.FloatProperty;
import javafx.beans.property.SimpleFloatProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Control;
import javafx.scene.control.Skin;

public class DialControl extends Control {
    private final FloatProperty dialValue;
    private final FloatProperty dialMax;
    private final StringProperty dialLabel;

    public DialControl() {
        this.dialValue = new SimpleFloatProperty(0f);
        this.dialMax = new SimpleFloatProperty(100f);
        this.dialLabel = new SimpleStringProperty("");
    }

    public float getDialValue() { return dialValue.get(); }
    public void setDialValue(float v) { dialValue.set(v); }
    public FloatProperty dialValueProperty() { return dialValue; }

    public float getDialMax() { return dialMax.get(); }
    public void setDialMax(float v) { dialMax.set(v); }
    public FloatProperty dialMaxProperty() { return dialMax; }

    public String getDialLabel() { return dialLabel.get(); }
    public void setDialLabel(String v) { dialLabel.set(v); }
    public StringProperty dialLabelProperty() { return dialLabel; }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new DialSkin(this);
    }
}