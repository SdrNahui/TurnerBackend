package com.example.turner.exception;

public class IncorrectCurrentPasswordException extends RuntimeException {
    public IncorrectCurrentPasswordException() {
        super("La contraseña actual es incorrecta.");
    }

}
