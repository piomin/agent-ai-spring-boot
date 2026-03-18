package pl.piomin.services.agentaispringboot.dto;

import java.time.LocalDate;

public record PersonResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        LocalDate birthDate,
        String city,
        String country) {
}
