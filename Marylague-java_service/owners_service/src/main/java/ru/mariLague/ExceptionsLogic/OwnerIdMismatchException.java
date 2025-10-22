package ru.mariLague.ExceptionsLogic;

public class OwnerIdMismatchException extends RuntimeException{
    public OwnerIdMismatchException(String message) {
        super(message);
    }
}
