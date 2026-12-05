package com.example.weatherbuddy;

import com.example.weatherbuddy.client.ProviderErrorTranslator;
import com.example.weatherbuddy.exception.ProviderException;
import com.example.weatherbuddy.exception.ProviderTimeoutException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.net.ConnectException;
import java.net.SocketTimeoutException;

import static org.assertj.core.api.Assertions.assertThat;

/** STUDENT TASK - TODO 5 (unit level). Red until ProviderErrorTranslator.translate(...) is written. */
class ProviderErrorTranslatorTest {

    private final ProviderErrorTranslator translator = new ProviderErrorTranslator();

    @Test
    @DisplayName("TODO 5: read timeout becomes ProviderTimeoutException")
    void timeout() {
        ResourceAccessException error = new ResourceAccessException("I/O error",
                new SocketTimeoutException("Read timed out"));

        RuntimeException result = translator.translate("weather", error);

        assertThat(result).isInstanceOf(ProviderTimeoutException.class).hasCause(error);
    }

    @Test
    @DisplayName("TODO 5: provider 5xx becomes ProviderException (not timeout)")
    void serverError() {
        HttpServerErrorException error = new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR);

        RuntimeException result = translator.translate("weather", error);

        assertThat(result).isInstanceOf(ProviderException.class)
                .isNotInstanceOf(ProviderTimeoutException.class)
                .hasCause(error);
    }

    @Test
    @DisplayName("TODO 5: connection refused becomes ProviderException (not timeout)")
    void connectionRefused() {
        ResourceAccessException error = new ResourceAccessException("I/O error",
                new ConnectException("Connection refused"));

        RuntimeException result = translator.translate("city search", error);

        assertThat(result).isInstanceOf(ProviderException.class)
                .isNotInstanceOf(ProviderTimeoutException.class);
    }
}
