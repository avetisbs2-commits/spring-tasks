package com.example.weatherbuddy.client;

import com.example.weatherbuddy.exception.ProviderException;
import com.example.weatherbuddy.exception.ProviderTimeoutException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import java.net.SocketTimeoutException;

/** Converts low-level RestClient errors into application-level provider errors. */
@Component
public class ProviderErrorTranslator {

    public RuntimeException translate(String operation, RestClientException exception) {
        if (exception instanceof ResourceAccessException && hasSocketTimeoutCause(exception)) {
            return new ProviderTimeoutException("Open-Meteo " + operation + " timed out", exception);
        }
        return new ProviderException("Open-Meteo " + operation + " failed", exception);
    }

    private boolean hasSocketTimeoutCause(Throwable exception) {
        Throwable cause = exception.getCause();
        while (cause != null && cause != exception) {
            if (cause instanceof SocketTimeoutException) {
                return true;
            }
            exception = cause;
            cause = cause.getCause();
        }
        return false;
    }
}
