package com.wodboard.exception;

public class WodNotFoundException extends RuntimeException {
    public WodNotFoundException(Long id) {
        super("WOD no encontrado con id: " + id);
    }
}
