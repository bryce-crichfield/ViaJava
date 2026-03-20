package com.entropicaudio.services;

import java.util.HashMap;
import java.util.Map;

public class ServiceRegistry {
    private Map<Class<?>, Object> services = new HashMap<>();

    public static ServiceRegistry instance = new ServiceRegistry();

    public ServiceRegistry() {}

    public void registerService(Class<?> clazz, Object service) {
        services.put(clazz, service);
    }

    public <T> T getService(Class<T> clazz) {
        return clazz.cast(services.get(clazz));
    }
}
