package com.example.weatherbuddy.web;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.stream.Collectors;

/** Builds one readable sentence from validation errors. PROVIDED CODE. */
final class ErrorMessages {

    private ErrorMessages() {
    }

    static String validation(HandlerMethodValidationException exception) {
        return exception.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .distinct()
                .collect(Collectors.joining(". "));
    }
}
