package com.example.weatherbuddy.exception;

/**
 * Open-Meteo did not answer in time (read or connect timeout).
 * The REST API answers 504 Gateway Timeout.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public class ProviderTimeoutException extends ProviderException {
    public ProviderTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
