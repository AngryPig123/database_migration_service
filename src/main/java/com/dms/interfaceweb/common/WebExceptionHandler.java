package com.dms.interfaceweb.common;

import com.dms.common.error.AccessDeniedBusinessException;
import com.dms.common.error.BusinessRuleViolationException;
import com.dms.common.error.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice(basePackages = "com.dms.interfaceweb")
public class WebExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return buildErrorView(HttpStatus.NOT_FOUND, "Requested resource was not found.", ex.getMessage(), request);
    }

    @ExceptionHandler({
            AccessDeniedBusinessException.class,
            BusinessRuleViolationException.class,
            IllegalArgumentException.class
    })
    public ModelAndView handleBadRequest(RuntimeException ex, HttpServletRequest request) {
        HttpStatus status = ex instanceof AccessDeniedBusinessException ? HttpStatus.FORBIDDEN : HttpStatus.BAD_REQUEST;
        return buildErrorView(status, "The request could not be completed.", ex.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpected(Exception ex, HttpServletRequest request) {
        return buildErrorView(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred while processing the page.",
                "Check the server logs for the underlying exception.",
                request
        );
    }

    private ModelAndView buildErrorView(HttpStatus status,
                                        String title,
                                        String message,
                                        HttpServletRequest request) {
        ModelAndView modelAndView = new ModelAndView("error");
        modelAndView.setStatus(status);
        modelAndView.addObject("pageTitle", "Error");
        modelAndView.addObject("status", status.value());
        modelAndView.addObject("error", title);
        modelAndView.addObject("message", message);
        modelAndView.addObject("path", request.getRequestURI());
        return modelAndView;
    }
}
