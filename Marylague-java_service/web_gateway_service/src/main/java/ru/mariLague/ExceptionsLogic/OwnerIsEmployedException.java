package ru.mariLague.ExceptionsLogic;

public class OwnerIsEmployedException extends RuntimeException {
    public OwnerIsEmployedException(String message) {
        super(message);
    }
}
