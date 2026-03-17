package pl.piomin.services.agentaispringboot.person;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("test")
class PersonControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @MockitoBean
    private PersonService personService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void shouldReturnPersonsForAuthenticatedRequest() throws Exception {
        when(personService.findAll()).thenReturn(List.of(new PersonResponse(
                1L,
                "Jane",
                "Doe",
                "jane.doe@example.com",
                "+48123123123",
                "Warsaw",
                "Poland",
                LocalDate.of(1990, 5, 1))));

        mockMvc.perform(get("/api/v1/persons").with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("jane.doe@example.com"));
    }

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/v1/persons"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldCreatePerson() throws Exception {
        when(personService.create(any(PersonRequest.class))).thenReturn(new PersonResponse(
                7L,
                "John",
                "Doe",
                "john.doe@example.com",
                "+48111222333",
                "Krakow",
                "Poland",
                LocalDate.of(1989, 8, 10)));

        mockMvc.perform(post("/api/v1/persons")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "John",
                                  "lastName": "Doe",
                                  "email": "john.doe@example.com",
                                  "phoneNumber": "+48111222333",
                                  "city": "Krakow",
                                  "country": "Poland",
                                  "birthDate": "1989-08-10"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/persons/7"))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void shouldReturnBadRequestForInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/v1/persons")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "",
                                  "lastName": "Doe",
                                  "email": "not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.firstName").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    void shouldReturnNotFoundWhenPersonMissing() throws Exception {
        when(personService.findById(99L)).thenThrow(new PersonNotFoundException(99L));

        mockMvc.perform(get("/api/v1/persons/99").with(jwt()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Person with id 99 was not found"));
    }

    @Test
    void shouldUpdatePerson() throws Exception {
        when(personService.update(eq(5L), any(PersonRequest.class))).thenReturn(new PersonResponse(
                5L,
                "Jan",
                "Kowalski",
                "jan.kowalski@example.com",
                "+48999888777",
                "Gdansk",
                "Poland",
                LocalDate.of(1991, 1, 3)));

        mockMvc.perform(put("/api/v1/persons/5")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Jan",
                                  "lastName": "Kowalski",
                                  "email": "jan.kowalski@example.com",
                                  "phoneNumber": "+48999888777",
                                  "city": "Gdansk",
                                  "country": "Poland",
                                  "birthDate": "1991-01-03"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Gdansk"));
    }

    @Test
    void shouldDeletePerson() throws Exception {
        doNothing().when(personService).delete(3L);

        mockMvc.perform(delete("/api/v1/persons/3").with(jwt()))
                .andExpect(status().isNoContent());
    }
}
