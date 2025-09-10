package com.example.demo.exception;

public class InvalidActiveException extends RuntimeException {
    public InvalidActiveException(String message) {
        super(message);
    }
}
