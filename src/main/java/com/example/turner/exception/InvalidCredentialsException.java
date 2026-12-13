package com.example.turner.exception;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Por favor revise sus credenciales");
    }
}
