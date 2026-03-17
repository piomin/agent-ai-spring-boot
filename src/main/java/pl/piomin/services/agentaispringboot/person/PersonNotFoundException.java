package pl.piomin.services.agentaispringboot.person;

public class PersonNotFoundException extends RuntimeException {

    public PersonNotFoundException(Long id) {
        super("Person with id %d was not found".formatted(id));
    }
}
