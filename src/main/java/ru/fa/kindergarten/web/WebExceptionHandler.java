package ru.fa.kindergarten.web;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.beans.TypeMismatchException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.fa.kindergarten.common.ResourceNotFoundException;

/** Converts web-interface failures to informative HTML pages. */
@ControllerAdvice(basePackages = "ru.fa.kindergarten.web")
public class WebExceptionHandler {

    /** Creates the HTML exception handler. */
    public WebExceptionHandler() {}
    private static final Logger log = LoggerFactory.getLogger(WebExceptionHandler.class);

    /**
     * Displays a not-found page for an absent domain object.
     * @param exception exception associated with the failed request
     * @param model model populated for the template
     * @param response response whose HTTP status is set by the handler
     * @return HTML template for HTTP 404
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public String notFound(ResourceNotFoundException exception, Model model, HttpServletResponse response) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        model.addAttribute("message", exception.getMessage());
        return "error/404";
    }

    /**
     * Displays a bad-request page for an invalid period or query argument.
     * @param exception exception associated with the failed request
     * @param model model populated for the template
     * @param response response whose HTTP status is set by the handler
     * @return HTML template for HTTP 400
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public String badRequest(IllegalArgumentException exception, Model model, HttpServletResponse response) {
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        model.addAttribute("message", exception.getMessage());
        return "error/400";
    }

    /**
     * Reports an invalid parameter without exposing conversion internals.
     * @param response response whose HTTP status is set by the handler
     * @return HTML template for HTTP 400
     */
    @ExceptionHandler(TypeMismatchException.class)
    public String invalidParameter(HttpServletResponse response) {
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        return "error/400";
    }

    /**
     * Logs an unexpected failure and displays a safe generic page.
     * @param exception exception associated with the failed request
     * @param model model populated for the template
     * @param response response whose HTTP status is set by the handler
     * @return HTML template for HTTP 500
     */
    @ExceptionHandler(Exception.class)
    public String unexpected(Exception exception, Model model, HttpServletResponse response) {
        log.error("Unexpected web request failure", exception);
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("message", "Внутренняя ошибка не позволяет выполнить операцию");
        return "error/500";
    }
}
