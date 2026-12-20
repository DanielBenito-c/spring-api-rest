package es.upm.app.resources;

import es.upm.app.data.model.User;
import es.upm.app.data.repositories.ConsentRepository;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.resources.httperrors.ApiExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ConsentResourceTest {
    @Autowired
    private ConsentResource controller;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ConsentRepository consentRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        this.mvc = MockMvcBuilders.standaloneSetup(this.controller)
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    private User persistUser() {
        return this.userRepository.saveAndFlush(User.builder()
                .name("consent-resource-user")
                .email("consent-resource-user@upm.es")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.FEMALE)
                .active(true)
                .build());
    }

    @Test
    void createsConsentForExistingUser() throws Exception {
        User user = this.persistUser();
        long consentCount = this.consentRepository.count();

        this.mvc.perform(post("/consents").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"source":"web","purpose":"BASIC","user":{"id":%d}}
                                """.formatted(user.getId())))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.source").value("web"))
                .andExpect(jsonPath("$.purpose").value("BASIC"))
                .andExpect(jsonPath("$.grantedAt").isNotEmpty())
                .andExpect(jsonPath("$.user.id").value(user.getId()));

        org.junit.jupiter.api.Assertions.assertEquals(consentCount + 1, this.consentRepository.count());
    }

    @Test
    void returnsNotFoundWhenUserDoesNotExist() throws Exception {
        this.mvc.perform(post("/consents").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"source":"web","purpose":"BASIC","user":{"id":999999}}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsConsentWithoutUser() throws Exception {
        this.mvc.perform(post("/consents").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"source":"web","purpose":"BASIC"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
