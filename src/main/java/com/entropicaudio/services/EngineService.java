package com.entropicaudio.services;

import javafx.beans.property.ReadOnlyIntegerProperty;

public interface EngineService extends Service {
    enum EngineParameter {
        RPM, SPEED, COOLANT_TEMP, THROTTLE, LOAD
    }

    ReadOnlyIntegerProperty getParameterProperty(EngineParameter parameter);
}
