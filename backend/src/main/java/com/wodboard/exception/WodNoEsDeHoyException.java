package com.wodboard.exception;

public class WodNoEsDeHoyException extends RuntimeException {
    public WodNoEsDeHoyException() {
        super("Solo se puede completar el WOD del día actual");
    }
}
