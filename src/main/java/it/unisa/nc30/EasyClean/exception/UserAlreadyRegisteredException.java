package it.unisa.nc30.EasyClean.exception;

public class UserAlreadyRegisteredException extends RuntimeException {

    public UserAlreadyRegisteredException() {
        super("L'utente è già registrato alla piattaforma.");
    }

    public UserAlreadyRegisteredException(String message) {
        super(message);
    }
}