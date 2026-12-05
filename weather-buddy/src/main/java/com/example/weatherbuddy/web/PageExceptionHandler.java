package com.example.weatherbuddy.web;

import com.example.weatherbuddy.exception.ProviderException;
import com.example.weatherbuddy.exception.ProviderTimeoutException;
import com.example.weatherbuddy.exception.TaskNotImplementedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;

/**
 * The same errors as ApiExceptionHandler, but as a friendly HTML page
 * with the same HTTP status codes.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@ControllerAdvice(assignableTypes = WeatherPageController.class)
public class PageExceptionHandler {

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ModelAndView invalidParameter(HandlerMethodValidationException exception) {
        return page(HttpStatus.BAD_REQUEST, "Please check your input", ErrorMessages.validation(exception));
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ModelAndView badParameter(Exception exception) {
        return page(HttpStatus.BAD_REQUEST, "Please check your input",
                "The link is missing a value or has a wrong value. Start a new search.");
    }

    @ExceptionHandler(ProviderTimeoutException.class)
    public ModelAndView providerTimeout(ProviderTimeoutException exception) {
        return page(HttpStatus.GATEWAY_TIMEOUT, "The weather service is too slow",
                "Open-Meteo did not answer in time. Please try again in a minute.");
    }

    @ExceptionHandler(ProviderException.class)
    public ModelAndView providerError(ProviderException exception) {
        return page(HttpStatus.BAD_GATEWAY, "The weather service has a problem",
                "We could not get usable data from Open-Meteo. Please try again later.");
    }

    @ExceptionHandler(TaskNotImplementedException.class)
    public ModelAndView notImplemented(TaskNotImplementedException exception) {
        ModelAndView page = page(HttpStatus.NOT_IMPLEMENTED, "Not implemented yet", exception.getMessage());
        page.addObject("notImplemented", true);
        return page;
    }

    private ModelAndView page(HttpStatus status, String title, String message) {
        ModelAndView page = new ModelAndView("index", status);
        page.addObject("errorTitle", title);
        page.addObject("errorMessage", message);
        return page;
    }
}
