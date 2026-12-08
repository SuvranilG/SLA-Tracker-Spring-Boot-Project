package com.devlabs.servicedesk.exception;

import org.springframework.http.HttpStatus;

import org.springframework.http.ProblemDetail;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;

import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

import java.util.LinkedHashMap;

@RestControllerAdvice

public class GlobalExceptionHandler {

    // Handle ticket not found

    @ExceptionHandler(TicketNotFoundException.class)

    public ResponseEntity<ProblemDetail> handleTicketNotFound(

            TicketNotFoundException ex) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(

                HttpStatus.NOT_FOUND,

                ex.getMessage()

        );

        problem.setTitle("Ticket Not Found");

        return ResponseEntity

                .status(HttpStatus.NOT_FOUND)

                .body(problem);

    }

    // Handle validation errors

    @ExceptionHandler(MethodArgumentNotValidException.class)

    public ResponseEntity<ProblemDetail> handleValidationErrors(

            MethodArgumentNotValidException ex) {

        ProblemDetail problem = ProblemDetail.forStatus(

                HttpStatus.BAD_REQUEST

        );

        problem.setTitle("Validation Failed");

        problem.setDetail("Please correct the invalid input fields.");

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->

                errors.put(error.getField(), error.getDefaultMessage())

        );

        problem.setProperty("errors", errors);

        return ResponseEntity

                .badRequest()

                .body(problem);

    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleBadRequest(
            IllegalArgumentException ex) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        problem.setTitle("Invalid Request");

        return ResponseEntity.badRequest().body(problem);
    }

} 