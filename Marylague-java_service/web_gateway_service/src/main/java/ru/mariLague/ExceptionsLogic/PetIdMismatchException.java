package ru.mariLague.ExceptionsLogic;

public class PetIdMismatchException extends RuntimeException {
    public PetIdMismatchException(String message) {
        super(message);
    }
}
