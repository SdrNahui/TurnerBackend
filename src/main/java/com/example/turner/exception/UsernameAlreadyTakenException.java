package com.example.turner.exception;

public class UsernameAlreadyTakenException extends RuntimeException {
    public UsernameAlreadyTakenException(String username) {
        super("El usuario: " + username + " ya esta en uso.");
    }
}
