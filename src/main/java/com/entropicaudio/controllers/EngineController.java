package com.entropicaudio.controllers;

import com.entropicaudio.control.DialControl;
import com.entropicaudio.control.MeterControl;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;

import java.util.Random;

public class EngineController {

    // ── Dials ─────────────────────────────────────────────────────────────────
    @FXML private DialControl  rpmDial;
    @FXML private DialControl  speedDial;
    @FXML private DialControl  coolantDial;

    // ── Meters ────────────────────────────────────────────────────────────────
    @FXML private MeterControl oilTempMeter;
    @FXML private MeterControl oilPressMeter;
    @FXML private MeterControl throttleMeter;
//    @FXML private MeterControl batteryMeter;
//    @FXML private MeterControl iatMeter;
//    @FXML private MeterControl boostMeter;

    // ── Demo animation state ──────────────────────────────────────────────────

    private final Random rng = new Random();
    private long frame = 0;

    // Current smoothed values
    private double rpm = 2800, speed = 72,  coolant = 88;
    private double oilTemp = 102, oilPress = 54, throttle = 28;
    private double battery = 14.2, iat = 34, boost = 6;

    // Lerp targets
    private double rpmT = 2800, speedT = 72,  coolantT = 88;
    private double oilTempT = 102, oilPressT = 54, throttleT = 28;
    private double batteryT = 14.2, iatT = 34, boostT = 6;

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        new AnimationTimer() {
            @Override public void handle(long now) {
//                tick();
            }
        }.start();
    }

    private void tick() {
        frame++;

        // Pick new targets every ~3 s (180 frames @ 60 fps).
        // Throttle and RPM change together so the engine feels coherent.
        if (frame % 180 == 0) {
            throttleT = 5  + rng.nextDouble() * 70;
            rpmT      = 800 + (throttleT / 75.0) * 6400 + (rng.nextDouble() - 0.5) * 600;
            speedT    = clamp(rpmT / 8000.0 * 145 + (rng.nextDouble() - 0.5) * 10, 0, 145);
            boostT    = throttleT > 45 ? rng.nextDouble() * 22 : rng.nextDouble() * 4;
            oilPressT = 35 + rng.nextDouble() * 35;
        }

        // Temperatures drift much more slowly — new target every ~8 s.
        if (frame % 480 == 0) {
            coolantT  = 85 + rng.nextDouble() * 20;
            oilTempT  = 90 + rng.nextDouble() * 40;
            iatT      = 28 + rng.nextDouble() * 22;
            batteryT  = 13.8 + rng.nextDouble() * 1.0;
        }

        // Lerp each value toward its target at an appropriate rate.
//        rpm      = lerp(rpm,      rpmT,      0.04);
//        speed    = lerp(speed,    speedT,    0.04);
//        throttle = lerp(throttle, throttleT, 0.07);
//        boost    = lerp(boost,    boostT,    0.05);
//        oilPress = lerp(oilPress, oilPressT, 0.03);
//        coolant  = lerp(coolant,  coolantT,  0.008);
//        oilTemp  = lerp(oilTemp,  oilTempT,  0.008);
//        iat      = lerp(iat,      iatT,      0.004);
//        battery  = lerp(battery,  batteryT,  0.006);

        // Push to controls
//        updateRpm((float) rpm);
//        updateSpeed((float) speed);
//        updateCoolant((float) coolant);
//        updateOilTemp((float) oilTemp);
//        updateOilPress((float) oilPress);
//        updateThrottle((float) throttle);
//        updateBattery((float) battery);
//        updateIat((float) iat);
//        updateBoost((float) boost);
    }

    // ── Update API (will be called by the OBD service once wired up) ──────────

    public void updateRpm(float v)      { if (rpmDial      != null) rpmDial.setDialValue(v); }
    public void updateSpeed(float v)    { if (speedDial     != null) speedDial.setDialValue(v); }
    public void updateCoolant(float v)  { if (coolantDial   != null) coolantDial.setDialValue(v); }
    public void updateOilTemp(float v)  { if (oilTempMeter  != null) oilTempMeter.setMeterValue(v); }
    public void updateOilPress(float v) { if (oilPressMeter != null) oilPressMeter.setMeterValue(v); }
    public void updateThrottle(float v) { if (throttleMeter != null) throttleMeter.setMeterValue(v); }
//    public void updateBattery(float v)  { if (batteryMeter  != null) batteryMeter.setMeterValue(v); }
//    public void updateIat(float v)      { if (iatMeter      != null) iatMeter.setMeterValue(v); }
//    public void updateBoost(float v)    { if (boostMeter    != null) boostMeter.setMeterValue(v); }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static double lerp(double a, double b, double t)          { return a + (b - a) * t; }
    private static double clamp(double v, double lo, double hi)        { return Math.max(lo, Math.min(hi, v)); }
}
