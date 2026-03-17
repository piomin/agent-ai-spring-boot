package pl.piomin.services.agentaispringboot.person;

import java.time.LocalDate;

public record PersonResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String city,
        String country,
        LocalDate birthDate) {
}
