package pl.piomin.services.agentaispringboot.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import pl.piomin.services.agentaispringboot.dto.request.PersonRequest;
import pl.piomin.services.agentaispringboot.dto.response.PersonResponse;
import pl.piomin.services.agentaispringboot.exception.ResourceNotFoundException;
import pl.piomin.services.agentaispringboot.model.Person;
import pl.piomin.services.agentaispringboot.repository.PersonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PersonServiceImplTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonServiceImpl personService;

    @Test
    void shouldCreatePerson() {
        PersonRequest request = new PersonRequest(
            "Anna",
            "Nowak",
            "anna@demo.io",
            "+48123123123",
            LocalDate.of(1988, 1, 2),
            "Gdansk",
            "Poland"
        );
        Person saved = person(1L, request);
        given(personRepository.save(any(Person.class))).willReturn(saved);

        PersonResponse response = personService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("anna@demo.io");
    }

    @Test
    void shouldReturnAllPersons() {
        PersonRequest request = new PersonRequest(
            "Anna",
            "Nowak",
            "anna@demo.io",
            "+48123123123",
            LocalDate.of(1988, 1, 2),
            "Gdansk",
            "Poland"
        );
        given(personRepository.findAll()).willReturn(List.of(person(1L, request)));

        List<PersonResponse> responses = personService.findAll();

        assertThat(responses).hasSize(1);
        assertThat(responses.getFirst().firstName()).isEqualTo("Anna");
    }

    @Test
    void shouldUpdateExistingPerson() {
        PersonRequest request = new PersonRequest(
            "Jan",
            "Kowalski",
            "jan@demo.io",
            "+48999999999",
            LocalDate.of(1991, 11, 21),
            "Wroclaw",
            "Poland"
        );
        Person existing = person(2L, new PersonRequest(
            "Old",
            "Name",
            "old@demo.io",
            "+48000000000",
            LocalDate.of(1980, 1, 1),
            "Poznan",
            "Poland"
        ));
        given(personRepository.findById(2L)).willReturn(Optional.of(existing));
        given(personRepository.save(existing)).willReturn(person(2L, request));

        PersonResponse response = personService.update(2L, request);

        assertThat(response.firstName()).isEqualTo("Jan");
        assertThat(response.city()).isEqualTo("Wroclaw");
    }

    @Test
    void shouldFailWhenUpdatingMissingPerson() {
        PersonRequest request = new PersonRequest(
            "Jan",
            "Kowalski",
            "jan@demo.io",
            "+48999999999",
            LocalDate.of(1991, 11, 21),
            "Wroclaw",
            "Poland"
        );
        given(personRepository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> personService.update(99L, request))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Person with id 99 was not found");
    }

    @Test
    void shouldDeleteExistingPerson() {
        Person existing = person(3L, new PersonRequest(
            "Marta",
            "Lis",
            "marta@demo.io",
            "+48777777777",
            LocalDate.of(1993, 8, 8),
            "Lodz",
            "Poland"
        ));
        given(personRepository.findById(3L)).willReturn(Optional.of(existing));

        personService.delete(3L);

        verify(personRepository).delete(existing);
    }

    private Person person(Long id, PersonRequest request) {
        Person person = new Person();
        person.setId(id);
        person.setFirstName(request.firstName());
        person.setLastName(request.lastName());
        person.setEmail(request.email());
        person.setPhoneNumber(request.phoneNumber());
        person.setBirthDate(request.birthDate());
        person.setCity(request.city());
        person.setCountry(request.country());
        return person;
    }
}
