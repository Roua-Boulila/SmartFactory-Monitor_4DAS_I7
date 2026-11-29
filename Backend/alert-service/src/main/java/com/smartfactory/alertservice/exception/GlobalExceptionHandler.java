package com.smartfactory.alertservice.exception;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestionnaire global des exceptions REST.
 * Utilise le format RFC 7807 (ProblemDetail) supporté nativement par Spring 6.
 */
@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // -------------------------------------------------------------------------
    // 404 – Resource Not Found
    // -------------------------------------------------------------------------
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFound(ResourceNotFoundException ex) {
        log.warn("Ressource introuvable : {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Ressource introuvable");
        problem.setType(URI.create("https://smartfactory.local/errors/not-found"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    // -------------------------------------------------------------------------
    // 400 – Invalid Status Transition
    // -------------------------------------------------------------------------
    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ProblemDetail handleInvalidTransition(InvalidStatusTransitionException ex) {
        log.warn("Transition invalide : {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Transition de statut invalide");
        problem.setType(URI.create("https://smartfactory.local/errors/invalid-transition"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    // -------------------------------------------------------------------------
    // 400 – Validation des @RequestBody (@Valid)
    // -------------------------------------------------------------------------
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fe.getField(), fe.getDefaultMessage());
        }
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Données de la requête invalides");
        problem.setDetail("Un ou plusieurs champs contiennent des valeurs incorrectes.");
        problem.setType(URI.create("https://smartfactory.local/errors/validation"));
        problem.setProperty("errors", fieldErrors);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    // -------------------------------------------------------------------------
    // 400 – Validation des @PathVariable / @RequestParam (@Validated)
    // -------------------------------------------------------------------------
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Paramètre invalide");
        problem.setType(URI.create("https://smartfactory.local/errors/constraint"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    // -------------------------------------------------------------------------
    // 500 – Toute autre exception non gérée
    // -------------------------------------------------------------------------
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex) {
        log.error("Erreur interne non gérée", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Une erreur interne est survenue. Veuillez réessayer ultérieurement.");
        problem.setTitle("Erreur interne du serveur");
        problem.setType(URI.create("https://smartfactory.local/errors/internal"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
