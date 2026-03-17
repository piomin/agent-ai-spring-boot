package pl.piomin.services.agentaispringboot.person;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PersonService {

    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public List<PersonResponse> findAll() {
        return personRepository.findAll().stream()
                .map(PersonMapper::toResponse)
                .toList();
    }

    public PersonResponse findById(Long id) {
        return personRepository.findById(id)
                .map(PersonMapper::toResponse)
                .orElseThrow(() -> new PersonNotFoundException(id));
    }

    @Transactional
    public PersonResponse create(PersonRequest request) {
        assertEmailAvailable(request.email(), null);
        Person person = PersonMapper.toEntity(request);
        return PersonMapper.toResponse(personRepository.save(person));
    }

    @Transactional
    public PersonResponse update(Long id, PersonRequest request) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new PersonNotFoundException(id));
        assertEmailAvailable(request.email(), id);
        PersonMapper.updateEntity(person, request);
        return PersonMapper.toResponse(personRepository.save(person));
    }

    @Transactional
    public void delete(Long id) {
        if (!personRepository.existsById(id)) {
            throw new PersonNotFoundException(id);
        }
        personRepository.deleteById(id);
    }

    private void assertEmailAvailable(String email, Long id) {
        boolean exists = id == null
                ? personRepository.existsByEmailIgnoreCase(email)
                : personRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
        if (exists) {
            throw new DuplicatePersonEmailException(email);
        }
    }
}
