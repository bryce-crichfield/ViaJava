package com.entropicaudio.services;

import com.fazecast.jSerialComm.SerialPort;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ELM327EngineService implements EngineService {
    private final Map<EngineParameter, ReadOnlyIntegerWrapper> properties = new EnumMap<>(EngineParameter.class);
    private SerialPort port;
    private ScheduledExecutorService poller;

    @Override
    public void initialize() {
        for (EngineParameter p : EngineParameter.values())
            properties.put(p, new ReadOnlyIntegerWrapper(0));

        port = SerialPort.getCommPort("COM3"); // or /dev/ttyUSB0
        port.setBaudRate(38400);
        port.openPort();

        sendCommand("ATZ");   // reset
        sendCommand("ATE0");  // echo off
        sendCommand("ATL0");  // linefeeds off
        sendCommand("ATSP0"); // auto protocol

        poller = Executors.newSingleThreadScheduledExecutor();
        poller.scheduleAtFixedRate(this::pollAll, 0, 100, TimeUnit.MILLISECONDS);
    }

    public String sendCommand(String command) { return ""; }

    public int parseRpm(String response) { return 0; }

    public int parseInt(String response) { return 0; }

    private void pollAll() {
        updateProperty(EngineParameter.RPM,      parseRpm(sendCommand("010C")));
        updateProperty(EngineParameter.SPEED,    parseInt(sendCommand("010D")));
        updateProperty(EngineParameter.THROTTLE, parseInt(sendCommand("0111")));
    }

    private void updateProperty(EngineParameter p, int value) {
        Platform.runLater(() -> properties.get(p).set(value));
    }

    @Override
    public ReadOnlyIntegerProperty getParameterProperty(EngineParameter p) {
        return properties.get(p).getReadOnlyProperty();
    }

    @Override
    public void shutdown() {
        poller.shutdown();
        port.closePort();
    }
}
