package it.unisa.nc30.EasyClean.exception;

public class PasswordMismatchException extends RuntimeException {

    public PasswordMismatchException() {
        super("Le password inserite non corrispondono.");
    }

    public PasswordMismatchException(String message) {
        super(message);
    }
}