package pl.piomin.services.agentaispringboot.controller;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import pl.piomin.services.agentaispringboot.config.SecurityConfig;
import pl.piomin.services.agentaispringboot.dto.request.PersonRequest;
import pl.piomin.services.agentaispringboot.dto.response.PersonResponse;
import pl.piomin.services.agentaispringboot.exception.GlobalExceptionHandler;
import pl.piomin.services.agentaispringboot.exception.ResourceNotFoundException;
import pl.piomin.services.agentaispringboot.service.PersonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PersonController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = "app.cors.allowed-origins=http://localhost:5173")
class PersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PersonService personService;

    @MockBean
    private JwtDecoder jwtDecoder;

    @Test
    void shouldReturnPersonsWhenAuthenticated() throws Exception {
        given(personService.findAll()).willReturn(List.of(
            new PersonResponse(1L, "John", "Doe", "john@demo.io", "+48111222333",
                LocalDate.of(1990, 5, 10), "Warsaw", "Poland")
        ));

        mockMvc.perform(get("/api/v1/persons").with(jwt()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].firstName").value("John"));
    }

    @Test
    void shouldReturnUnauthorizedWithoutJwt() throws Exception {
        mockMvc.perform(get("/api/v1/persons"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldCreatePerson() throws Exception {
        PersonRequest request = new PersonRequest(
            "Jane",
            "Doe",
            "jane@demo.io",
            "+48123456789",
            LocalDate.of(1992, 3, 12),
            "Krakow",
            "Poland"
        );

        given(personService.create(any(PersonRequest.class))).willReturn(
            new PersonResponse(10L, "Jane", "Doe", "jane@demo.io", "+48123456789",
                LocalDate.of(1992, 3, 12), "Krakow", "Poland")
        );

        mockMvc.perform(post("/api/v1/persons")
                .with(jwt())
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "http://localhost/api/v1/persons/10"))
            .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void shouldRejectInvalidPayload() throws Exception {
        PersonRequest request = new PersonRequest(
            "",
            "Doe",
            "wrong-email",
            "",
            LocalDate.now().plusDays(1),
            "",
            ""
        );

        mockMvc.perform(post("/api/v1/persons")
                .with(jwt())
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void shouldReturnNotFoundWhenPersonMissing() throws Exception {
        given(personService.findById(eq(77L))).willThrow(new ResourceNotFoundException("Person", 77L));

        mockMvc.perform(get("/api/v1/persons/77").with(jwt()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Person with id 77 was not found"));
    }
}
