package com.entropicaudio.control;

import com.entropicaudio.skins.MeterSkin;
import javafx.beans.property.*;
import javafx.scene.control.Control;
import javafx.scene.control.Skin;

public class MeterControl extends Control {

    private final FloatProperty   meterValue    = new SimpleFloatProperty(0f);
    private final FloatProperty   meterMax      = new SimpleFloatProperty(100f);
    private final StringProperty  meterLabel    = new SimpleStringProperty("");
    private final IntegerProperty pipCount      = new SimpleIntegerProperty(20);
    /** Fraction (0–1) above which lit pips render in the warning colour. */
    private final FloatProperty   warnThreshold = new SimpleFloatProperty(0.75f);

    @Override protected Skin<?> createDefaultSkin() { return new MeterSkin(this); }

    // ── value ─────────────────────────────────────────────────────────────────
    public float         getMeterValue()                  { return meterValue.get(); }
    public void          setMeterValue(float v)           { meterValue.set(v); }
    public FloatProperty meterValueProperty()             { return meterValue; }

    // ── max ───────────────────────────────────────────────────────────────────
    public float         getMeterMax()                    { return meterMax.get(); }
    public void          setMeterMax(float v)             { meterMax.set(v); }
    public FloatProperty meterMaxProperty()               { return meterMax; }

    // ── label ─────────────────────────────────────────────────────────────────
    public String         getMeterLabel()                 { return meterLabel.get(); }
    public void           setMeterLabel(String v)         { meterLabel.set(v); }
    public StringProperty meterLabelProperty()            { return meterLabel; }

    // ── pipCount ──────────────────────────────────────────────────────────────
    public int             getPipCount()                  { return pipCount.get(); }
    public void            setPipCount(int v)             { pipCount.set(v); }
    public IntegerProperty pipCountProperty()             { return pipCount; }

    // ── warnThreshold ─────────────────────────────────────────────────────────
    public float         getWarnThreshold()               { return warnThreshold.get(); }
    public void          setWarnThreshold(float v)        { warnThreshold.set(v); }
    public FloatProperty warnThresholdProperty()          { return warnThreshold; }
}
