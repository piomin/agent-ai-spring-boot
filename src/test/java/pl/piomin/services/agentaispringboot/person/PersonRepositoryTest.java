package pl.piomin.services.agentaispringboot.person;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class PersonRepositoryTest {

    @Autowired
    private PersonRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void shouldFindExistingEmailIgnoringCase() {
        Person person = new Person();
        person.setFirstName("Jane");
        person.setLastName("Doe");
        person.setEmail("Jane.Doe@example.com");
        person.setPhoneNumber("+48123456789");
        person.setCity("Warsaw");
        person.setCountry("Poland");
        person.setBirthDate(LocalDate.of(1990, 5, 1));
        repository.save(person);

        boolean exists = repository.existsByEmailIgnoreCase("jane.doe@example.com");

        assertThat(exists).isTrue();
    }

    @Test
    void shouldReturnFalseForUnknownEmail() {
        boolean exists = repository.existsByEmailIgnoreCase("missing@example.com");

        assertThat(exists).isFalse();
    }
}
