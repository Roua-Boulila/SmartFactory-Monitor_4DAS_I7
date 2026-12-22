package com.smartfactory.event.exception;

import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Toutes les erreurs sont renvoyees au format Problem Details (RFC 9457).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }

    // 404
    @ExceptionHandler(EventNotFoundException.class)
    public ProblemDetail handleEventNotFound(EventNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Evenement introuvable", ex.getMessage());
    }

    // 404 : la machine n'existe pas dans machine-service
    @ExceptionHandler(MachineNotFoundException.class)
    public ProblemDetail handleMachineNotFound(MachineNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Machine introuvable", ex.getMessage());
    }

    // 503 : machine-service ne repond pas
    @ExceptionHandler(MachineServiceUnavailableException.class)
    public ProblemDetail handleMachineUnavailable(MachineServiceUnavailableException ex) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Machine Service indisponible", ex.getMessage());
    }

    // 400 : regle metier non respectee (ex : from apres to)
    @ExceptionHandler(InvalidRequestException.class)
    public ProblemDetail handleInvalidRequest(InvalidRequestException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Requete invalide", ex.getMessage());
    }

    // 400 : champs du corps invalides
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Validation echouee", "Donnees invalides");
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        problem.setProperty("errors", errors);
        return problem;
    }

    // 400 : JSON illisible ou valeur d'enum inconnue
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Corps de requete invalide",
                "JSON illisible ou valeur non autorisee (ex : type inconnu)");
    }

    // 400 : parametre d'URL invalide (type inconnu, date mal formee...)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Parametre invalide",
                "Valeur invalide pour le parametre '" + ex.getName() + "' : " + ex.getValue());
    }

    // 400 : parametre obligatoire manquant (ex : from / to)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParam(MissingServletRequestParameterException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Parametre manquant",
                "Parametre obligatoire manquant : " + ex.getParameterName());
    }

    // 400 : champ de tri inconnu (ex : sort=string)
    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail handleBadSort(PropertyReferenceException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Parametre invalide",
                "Champ de tri inconnu : " + ex.getPropertyName());
    }
}