package pl.piomin.services.agentaispringboot.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("Person with email '%s' already exists".formatted(email));
    }
}
