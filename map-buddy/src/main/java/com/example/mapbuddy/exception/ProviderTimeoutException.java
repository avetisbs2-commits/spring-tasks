package com.example.mapbuddy.exception;

/**
 * Geoapify did not answer in time (connect or read timeout).
 * The REST API answers 504 Gateway Timeout.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public class ProviderTimeoutException extends ProviderException {
    public ProviderTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
