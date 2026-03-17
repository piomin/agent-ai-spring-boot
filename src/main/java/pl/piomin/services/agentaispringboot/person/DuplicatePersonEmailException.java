package pl.piomin.services.agentaispringboot.person;

public class DuplicatePersonEmailException extends RuntimeException {

    public DuplicatePersonEmailException(String email) {
        super("Person with email '%s' already exists".formatted(email));
    }
}
