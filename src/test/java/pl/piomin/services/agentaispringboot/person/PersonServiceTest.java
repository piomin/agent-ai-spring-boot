package pl.piomin.services.agentaispringboot.person;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;

    private PersonService personService;

    @BeforeEach
    void setUp() {
        personService = new PersonService(personRepository);
    }

    @Test
    void shouldReturnAllPersons() {
        when(personRepository.findAll()).thenReturn(List.of(person(1L, "jane.doe@example.com")));

        List<PersonResponse> result = personService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().email()).isEqualTo("jane.doe@example.com");
    }

    @Test
    void shouldCreatePersonWhenEmailAvailable() {
        when(personRepository.existsByEmailIgnoreCase("john.doe@example.com")).thenReturn(false);
        when(personRepository.save(any(Person.class))).thenAnswer(invocation -> {
            Person saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        PersonResponse response = personService.create(request("john.doe@example.com"));

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.email()).isEqualTo("john.doe@example.com");
    }

    @Test
    void shouldRejectDuplicateEmailDuringCreate() {
        when(personRepository.existsByEmailIgnoreCase("john.doe@example.com")).thenReturn(true);

        assertThatThrownBy(() -> personService.create(request("john.doe@example.com")))
                .isInstanceOf(DuplicatePersonEmailException.class)
                .hasMessage("Person with email 'john.doe@example.com' already exists");
    }

    @Test
    void shouldReturnPersonById() {
        when(personRepository.findById(3L)).thenReturn(Optional.of(person(3L, "jane.doe@example.com")));

        PersonResponse response = personService.findById(3L);

        assertThat(response.id()).isEqualTo(3L);
    }

    @Test
    void shouldThrowWhenPersonMissing() {
        when(personRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> personService.findById(99L))
                .isInstanceOf(PersonNotFoundException.class)
                .hasMessage("Person with id 99 was not found");
    }

    @Test
    void shouldUpdatePerson() {
        Person existing = person(5L, "old@example.com");
        when(personRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(personRepository.existsByEmailIgnoreCaseAndIdNot("new@example.com", 5L)).thenReturn(false);
        when(personRepository.save(existing)).thenReturn(existing);

        PersonResponse updated = personService.update(5L, request("new@example.com"));

        assertThat(updated.email()).isEqualTo("new@example.com");
        assertThat(existing.getEmail()).isEqualTo("new@example.com");
    }

    @Test
    void shouldThrowWhenUpdatingMissingPerson() {
        when(personRepository.findById(8L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> personService.update(8L, request("new@example.com")))
                .isInstanceOf(PersonNotFoundException.class);
    }

    @Test
    void shouldDeleteExistingPerson() {
        when(personRepository.existsById(4L)).thenReturn(true);

        personService.delete(4L);

        verify(personRepository).deleteById(4L);
    }

    @Test
    void shouldRejectDeletingMissingPerson() {
        when(personRepository.existsById(4L)).thenReturn(false);

        assertThatThrownBy(() -> personService.delete(4L))
                .isInstanceOf(PersonNotFoundException.class)
                .hasMessage("Person with id 4 was not found");
    }

    private PersonRequest request(String email) {
        return new PersonRequest(
                "John",
                "Doe",
                email,
                "+48123123123",
                "Warsaw",
                "Poland",
                LocalDate.of(1990, 1, 1));
    }

    private Person person(Long id, String email) {
        Person person = new Person();
        person.setId(id);
        person.setFirstName("Jane");
        person.setLastName("Doe");
        person.setEmail(email);
        person.setPhoneNumber("+48123123123");
        person.setCity("Warsaw");
        person.setCountry("Poland");
        person.setBirthDate(LocalDate.of(1990, 5, 1));
        return person;
    }
}
