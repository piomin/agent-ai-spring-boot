package pl.piomin.services.agentaispringboot.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

public record PersonRequest(
    @NotBlank @Size(max = 60) String firstName,
    @NotBlank @Size(max = 60) String lastName,
    @NotBlank @Email @Size(max = 120) String email,
    @NotBlank @Size(max = 30) String phoneNumber,
    @NotNull @Past LocalDate birthDate,
    @NotBlank @Size(max = 80) String city,
    @NotBlank @Size(max = 80) String country
) {
}
