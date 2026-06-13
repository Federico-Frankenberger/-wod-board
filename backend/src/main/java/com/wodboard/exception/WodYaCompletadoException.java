package com.wodboard.exception;

public class WodYaCompletadoException extends RuntimeException {
    public WodYaCompletadoException(Long wodId) {
        super("Ya completaste el WOD con id: " + wodId);
    }
}
