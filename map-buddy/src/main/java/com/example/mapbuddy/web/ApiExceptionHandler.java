package com.example.mapbuddy.web;

import com.example.mapbuddy.exception.ProviderException;
import com.example.mapbuddy.exception.ProviderTimeoutException;
import com.example.mapbuddy.exception.TaskNotImplementedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * Errors of the JSON API as ProblemDetail (application/problem+json).
 *
 *   invalid or missing parameter -> 400 Bad Request
 *   ProviderTimeoutException     -> 504 Gateway Timeout
 *   ProviderException            -> 502 Bad Gateway
 *   TaskNotImplementedException  -> 501 Not Implemented, "Integration not implemented yet"
 *
 * Which provider exception is thrown is decided in GeoapifyGeocodingClient (TODO 6).
 *
 * Safety: the answer for 502/504 uses a FIXED text. We never send exception messages,
 * causes, request URLs, the API key, or Geoapify's raw error body to the browser.
 * The log line has only our own exception message, without the cause.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@RestControllerAdvice(assignableTypes = AddressApiController.class)
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail invalidParameter(HandlerMethodValidationException exception) {
        String detail = exception.getAllErrors().stream()
                .map(MessageSourceResolvable::getDefaultMessage)
                .distinct()
                .collect(Collectors.joining(". "));
        return problem(HttpStatus.BAD_REQUEST, "Invalid request", detail);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail missingParameter(MissingServletRequestParameterException exception) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid request",
                "Parameter '" + exception.getParameterName() + "' is required");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail wrongType(MethodArgumentTypeMismatchException exception) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid request",
                "Parameter '" + exception.getName() + "' must be a number");
    }

    @ExceptionHandler(ProviderTimeoutException.class)
    public ProblemDetail providerTimeout(ProviderTimeoutException exception) {
        log.warn("Geocoding provider timeout: {}", exception.getMessage());
        return problem(HttpStatus.GATEWAY_TIMEOUT, "Address service is too slow",
                "The map address service did not answer in time. Please try again.");
    }

    @ExceptionHandler(ProviderException.class)
    public ProblemDetail providerError(ProviderException exception) {
        log.warn("Geocoding provider error: {}", exception.getMessage());
        return problem(HttpStatus.BAD_GATEWAY, "Address service has a problem",
                "We could not get usable data from the map address service. Please try again later.");
    }

    @ExceptionHandler(TaskNotImplementedException.class)
    public ProblemDetail notImplemented(TaskNotImplementedException exception) {
        ProblemDetail problem = problem(HttpStatus.NOT_IMPLEMENTED, "Integration not implemented yet",
                exception.getMessage());
        problem.setProperty("todo", exception.getTaskNumber());
        return problem;
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
