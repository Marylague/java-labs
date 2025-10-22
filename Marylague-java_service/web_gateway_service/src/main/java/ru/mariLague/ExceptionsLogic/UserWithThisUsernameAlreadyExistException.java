package ru.mariLague.ExceptionsLogic;

public class UserWithThisUsernameAlreadyExistException extends RuntimeException {
    public UserWithThisUsernameAlreadyExistException(String message) {
        super(message);
    }
}
