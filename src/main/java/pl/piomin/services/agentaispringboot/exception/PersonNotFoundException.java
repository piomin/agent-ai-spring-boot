package pl.piomin.services.agentaispringboot.exception;

public class PersonNotFoundException extends RuntimeException {

    public PersonNotFoundException(Long id) {
        super("Person with id '%s' was not found".formatted(id));
    }
}
