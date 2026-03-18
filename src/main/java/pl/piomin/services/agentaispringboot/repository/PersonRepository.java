package pl.piomin.services.agentaispringboot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.piomin.services.agentaispringboot.model.Person;

public interface PersonRepository extends JpaRepository<Person, Long> {
}
