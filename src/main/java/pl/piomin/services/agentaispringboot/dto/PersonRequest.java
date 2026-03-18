package pl.piomin.services.agentaispringboot.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PersonRequest(
        @NotBlank(message = "firstName is required")
        @Size(max = 50, message = "firstName must be at most 50 characters")
        String firstName,
        @NotBlank(message = "lastName is required")
        @Size(max = 50, message = "lastName must be at most 50 characters")
        String lastName,
        @NotBlank(message = "email is required")
        @Email(message = "email must be valid")
        @Size(max = 120, message = "email must be at most 120 characters")
        String email,
        @Pattern(regexp = "^[0-9+() -]{7,20}$", message = "phoneNumber must contain 7 to 20 valid phone characters")
        String phoneNumber,
        @Past(message = "birthDate must be in the past")
        LocalDate birthDate,
        @Size(max = 80, message = "city must be at most 80 characters")
        String city,
        @Size(max = 80, message = "country must be at most 80 characters")
        String country) {
}
