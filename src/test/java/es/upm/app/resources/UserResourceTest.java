package es.upm.app.resources;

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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserResourceTest {
    @Autowired
    private UserResource controller;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        this.mvc = MockMvcBuilders.standaloneSetup(this.controller)
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void listsUsersAsJson() throws Exception {
        this.mvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(6)));
    }

    @Test
    void findsUserByEmail() throws Exception {
        this.mvc.perform(get("/users/by-email").queryParam("email", "user2@upm.es"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("user2"))
                .andExpect(jsonPath("$.email").value("user2@upm.es"));
    }

    @Test
    void returnsNotFoundWhenEmailDoesNotMatchAUser() throws Exception {
        this.mvc.perform(get("/users/by-email").queryParam("email", "missing-user@upm.es"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findsUsersByName() throws Exception {
        this.mvc.perform(get("/users/by-name").queryParam("name", "user2"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("user2@upm.es"));
    }

    @Test
    void returnsEmptyListWhenNameDoesNotMatchAUser() throws Exception {
        this.mvc.perform(get("/users/by-name").queryParam("name", "missing-user-name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void findsUserEmailsByName() throws Exception {
        this.mvc.perform(get("/users/emails-by-name").queryParam("name", "user2"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0]").value("user2@upm.es"));
    }

    @Test
    void returnsEmptyEmailListWhenNameDoesNotMatchAUser() throws Exception {
        this.mvc.perform(get("/users/emails-by-name").queryParam("name", "missing-user-name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void readsUserById() throws Exception {
        this.mvc.perform(get("/users/readUser/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void returnsNotFoundWhenUserDoesNotExist() throws Exception {
        this.mvc.perform(get("/users/readUser/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletesUserById() throws Exception {
        this.mvc.perform(delete("/users/deleteUser/1"))
                .andExpect(status().isNoContent());

        this.mvc.perform(get("/users/readUser/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsNotFoundWhenDeletingUnknownUser() throws Exception {
        this.mvc.perform(delete("/users/deleteUser/9999"))
                .andExpect(status().isNotFound());
    }
    
    @Test
    void preservesExplicitInactive() throws Exception {
        this.mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"inactive-user","email":"inactive-user@upm.es",
                                 "dateOfBirth":"2000-01-01","gender":"OTHER","active":false}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void rejectsInvalidFieldsAndMissingName() throws Exception {
        for (String body : new String[]{"{}", "{\"name\":\"ab\"}",
                "{\"name\":\"valid\",\"email\":\"invalid\"}",
                "{\"name\":\"valid\",\"age\":-1}", "{\"name\":\"valid\",\"age\":151}"}) {
            this.mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        this.mvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
    }


}
