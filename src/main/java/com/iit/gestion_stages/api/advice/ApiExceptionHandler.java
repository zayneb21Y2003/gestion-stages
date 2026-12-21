package com.iit.gestion_stages.api.advice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.iit.gestion_stages.api.dto.ErreurDTO;
import com.iit.gestion_stages.exception.BusinessException;
import com.iit.gestion_stages.exception.ForbiddenOperationException;
import com.iit.gestion_stages.exception.ResourceNotFoundException;

/**
 * Transforme les exceptions en réponses JSON + code HTTP.
 * Limité au paquetage api : les pages Thymeleaf gardent WebControllerAdvice.
 */
@RestControllerAdvice(basePackages = "com.iit.gestion_stages.api")
public class ApiExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErreurDTO> introuvable(ResourceNotFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<ErreurDTO> interdit(ForbiddenOperationException e) {
        return reponse(HttpStatus.FORBIDDEN, e.getMessage());
    }

    /** Règle métier non respectée (ex. stage TERMINE qu'on veut interrompre). */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErreurDTO> metier(BusinessException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage());
    }

    /** @Valid a échoué : on renvoie le message de chaque champ invalide. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDTO> validation(MethodArgumentNotValidException e) {
        Map<String, String> champs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> champs.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new ErreurDTO(400,
                "Données invalides.", LocalDateTime.now(), champs));
    }

    /** JSON mal formé ou date au mauvais format. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurDTO> illisible(HttpMessageNotReadableException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Corps de requête JSON invalide.");
    }

    /** Ex. /api/admin/stages/abc au lieu d'un nombre. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurDTO> mauvaisType(MethodArgumentTypeMismatchException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Paramètre invalide : " + e.getName());
    }

    private ResponseEntity<ErreurDTO> reponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ErreurDTO.of(status.value(), message));
    }
}
