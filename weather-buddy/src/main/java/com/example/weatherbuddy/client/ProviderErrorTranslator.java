package com.example.weatherbuddy.client;

import com.example.weatherbuddy.exception.ProviderException;
import com.example.weatherbuddy.exception.ProviderTimeoutException;
import com.example.weatherbuddy.exception.TaskNotImplementedException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

/**
 * Turns low-level RestClient errors into our application errors.
 * Both clients use it, so city search and weather fail in the same way.
 *
 * The exception handlers in the web package already turn
 *   ProviderTimeoutException -> 504 Gateway Timeout
 *   ProviderException        -> 502 Bad Gateway
 */
@Component
public class ProviderErrorTranslator {

    /**
     * @param operation short text for the message, for example "city search" or "weather"
     * @param exception the error from RestClient
     * @return the exception to throw (the caller throws it)
     */
    public RuntimeException translate(String operation, RestClientException exception) {
        // TODO 5: Error translation.
        // Return (do not throw) the right application exception, and keep the original as cause:
        // 1. ResourceAccessException whose cause is a java.net.SocketTimeoutException
        //        -> new ProviderTimeoutException("Open-Meteo " + operation + " timed out", exception)
        // 2. Any other RestClientException, for example:
        //        RestClientResponseException (provider answered 4xx or 5xx),
        //        ResourceAccessException (connection refused),
        //        a JSON reading error
        //        -> new ProviderException("Open-Meteo " + operation + " failed", exception)
        // Do not return an empty result here: a failure must stay a failure.
        // ProviderException and ProviderTimeoutException are imported for you.
        return new TaskNotImplementedException(5, "error translation for " + operation);
    }
}
