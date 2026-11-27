package com.pccwglobal.epicor.proxy.web.controller;

import com.pccwglobal.epicor.proxy.exception.ExceptionMessage;
import com.pccwglobal.epicor.proxy.exception.ValidationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.validation.ConstraintViolationException;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(value
            = { ConstraintViolationException.class })
    protected ResponseEntity<Object> handleConflict(
            RuntimeException ex, WebRequest request) {
        return handleExceptionInternal(ex, null,
                new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(value
            = { ValidationException.class })
    protected ResponseEntity<ExceptionMessage> handleConflict(
            ValidationException ex) {
        return new ResponseEntity<>(new ExceptionMessage(ex.getMsg()), HttpStatus.BAD_REQUEST);
    }
}
