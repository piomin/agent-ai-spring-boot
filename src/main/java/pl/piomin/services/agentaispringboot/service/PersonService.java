package pl.piomin.services.agentaispringboot.service;

import java.util.List;

import pl.piomin.services.agentaispringboot.dto.request.PersonRequest;
import pl.piomin.services.agentaispringboot.dto.response.PersonResponse;

public interface PersonService {

    List<PersonResponse> findAll();

    PersonResponse findById(Long id);

    PersonResponse create(PersonRequest request);

    PersonResponse update(Long id, PersonRequest request);

    void delete(Long id);
}
