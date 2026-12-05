package com.example.weatherbuddy.exception;

/**
 * Open-Meteo answered, but a field we need is missing.
 * This is also a provider failure: the REST API answers 502.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public class ProviderDataException extends ProviderException {
    public ProviderDataException(String message) {
        super(message);
    }
}
