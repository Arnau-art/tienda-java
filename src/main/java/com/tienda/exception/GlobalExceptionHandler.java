package com.tienda.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxSize(MaxUploadSizeExceededException ex, Model model) {
        log.warn("Archivo demasiado grande: {}", ex.getMessage());
        model.addAttribute("errorMessage", "El archivo supera el tamaño máximo permitido (5 MB)");
        return "error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleBadArgument(IllegalArgumentException ex, Model model) {
        log.warn("Petición inválida: {}", ex.getMessage());
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception ex, Model model) {
        log.error("Error no controlado", ex);
        model.addAttribute("errorMessage", "Ha ocurrido un error inesperado");
        return "error";
    }
}
