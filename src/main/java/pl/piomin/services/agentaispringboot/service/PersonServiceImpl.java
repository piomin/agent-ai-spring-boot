package pl.piomin.services.agentaispringboot.service;

import java.util.List;

import jakarta.transaction.Transactional;
import pl.piomin.services.agentaispringboot.dto.request.PersonRequest;
import pl.piomin.services.agentaispringboot.dto.response.PersonResponse;
import pl.piomin.services.agentaispringboot.exception.ResourceNotFoundException;
import pl.piomin.services.agentaispringboot.model.Person;
import pl.piomin.services.agentaispringboot.repository.PersonRepository;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;

    public PersonServiceImpl(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<PersonResponse> findAll() {
        return personRepository.findAll()
            .stream()
            .map(this::mapToResponse)
            .toList();
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public PersonResponse findById(Long id) {
        return mapToResponse(findPerson(id));
    }

    @Override
    public PersonResponse create(PersonRequest request) {
        Person person = mapToEntity(new Person(), request);
        return mapToResponse(personRepository.save(person));
    }

    @Override
    public PersonResponse update(Long id, PersonRequest request) {
        Person person = mapToEntity(findPerson(id), request);
        return mapToResponse(personRepository.save(person));
    }

    @Override
    public void delete(Long id) {
        Person person = findPerson(id);
        personRepository.delete(person);
    }

    private Person findPerson(Long id) {
        return personRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Person", id));
    }

    private Person mapToEntity(Person person, PersonRequest request) {
        person.setFirstName(request.firstName());
        person.setLastName(request.lastName());
        person.setEmail(request.email());
        person.setPhoneNumber(request.phoneNumber());
        person.setBirthDate(request.birthDate());
        person.setCity(request.city());
        person.setCountry(request.country());
        return person;
    }

    private PersonResponse mapToResponse(Person person) {
        return new PersonResponse(
            person.getId(),
            person.getFirstName(),
            person.getLastName(),
            person.getEmail(),
            person.getPhoneNumber(),
            person.getBirthDate(),
            person.getCity(),
            person.getCountry()
        );
    }
}
