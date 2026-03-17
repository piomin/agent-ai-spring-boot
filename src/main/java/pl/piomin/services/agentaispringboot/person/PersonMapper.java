package pl.piomin.services.agentaispringboot.person;

final class PersonMapper {

    private PersonMapper() {
    }

    static PersonResponse toResponse(Person person) {
        return new PersonResponse(
                person.getId(),
                person.getFirstName(),
                person.getLastName(),
                person.getEmail(),
                person.getPhoneNumber(),
                person.getCity(),
                person.getCountry(),
                person.getBirthDate());
    }

    static Person toEntity(PersonRequest request) {
        Person person = new Person();
        updateEntity(person, request);
        return person;
    }

    static void updateEntity(Person person, PersonRequest request) {
        person.setFirstName(request.firstName());
        person.setLastName(request.lastName());
        person.setEmail(request.email());
        person.setPhoneNumber(request.phoneNumber());
        person.setCity(request.city());
        person.setCountry(request.country());
        person.setBirthDate(request.birthDate());
    }
}
