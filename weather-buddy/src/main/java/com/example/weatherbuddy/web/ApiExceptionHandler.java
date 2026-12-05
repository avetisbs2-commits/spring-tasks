package com.example.weatherbuddy.web;

import com.example.weatherbuddy.exception.ProviderException;
import com.example.weatherbuddy.exception.ProviderTimeoutException;
import com.example.weatherbuddy.exception.TaskNotImplementedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

/**
 * Errors of the JSON API as ProblemDetail (application/problem+json).
 *
 *   invalid or missing parameter -> 400 Bad Request
 *   ProviderTimeoutException     -> 504 Gateway Timeout
 *   ProviderException            -> 502 Bad Gateway  (also ProviderDataException)
 *   TaskNotImplementedException  -> 501 Not Implemented (only until the TODOs are done)
 *
 * Which exception is thrown is decided by ProviderErrorTranslator (TODO 5)
 * and the mappers.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@RestControllerAdvice(assignableTypes = WeatherApiController.class)
public class ApiExceptionHandler {

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail invalidParameter(HandlerMethodValidationException exception) {
        return badRequest(ErrorMessages.validation(exception));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail missingParameter(MissingServletRequestParameterException exception) {
        return badRequest("Parameter '" + exception.getParameterName() + "' is required");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail wrongType(MethodArgumentTypeMismatchException exception) {
        return badRequest("Parameter '" + exception.getName() + "' has a wrong value");
    }

    @ExceptionHandler(ProviderTimeoutException.class)
    public ProblemDetail providerTimeout(ProviderTimeoutException exception) {
        return problem(HttpStatus.GATEWAY_TIMEOUT, "Weather provider timeout", exception.getMessage());
    }

    @ExceptionHandler(ProviderException.class)
    public ProblemDetail providerError(ProviderException exception) {
        return problem(HttpStatus.BAD_GATEWAY, "Weather provider error", exception.getMessage());
    }

    @ExceptionHandler(TaskNotImplementedException.class)
    public ProblemDetail notImplemented(TaskNotImplementedException exception) {
        ProblemDetail problem = problem(HttpStatus.NOT_IMPLEMENTED, "Not implemented yet", exception.getMessage());
        problem.setProperty("todo", exception.getTaskNumber());
        return problem;
    }

    private ProblemDetail badRequest(String detail) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid request", detail);
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
