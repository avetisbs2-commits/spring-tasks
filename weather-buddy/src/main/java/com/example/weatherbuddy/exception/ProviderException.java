package com.example.weatherbuddy.exception;

/**
 * Open-Meteo failed or sent an answer we cannot use.
 * The REST API answers 502 Bad Gateway; the page shows a friendly message.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public class ProviderException extends RuntimeException {
    public ProviderException(String message) {
        super(message);
    }

    public ProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
