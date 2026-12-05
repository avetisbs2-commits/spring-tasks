package com.example.mapbuddy.exception;

/**
 * Geoapify failed or sent an answer we cannot use
 * (4xx or 5xx status, wrong key, broken JSON, missing coordinates, no connection).
 * The REST API answers 502 Bad Gateway with a safe message.
 *
 * Never put the API key, the request URL, or the provider's raw error body
 * in the message. Keep the original exception as the cause instead.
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
