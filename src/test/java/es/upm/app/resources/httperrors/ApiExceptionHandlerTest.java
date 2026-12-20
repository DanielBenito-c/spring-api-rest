package es.upm.app.resources.httperrors;

import es.upm.app.services.exceptions.BadRequestException;
import es.upm.app.services.exceptions.ConflictException;
import es.upm.app.services.exceptions.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiExceptionHandlerTest {
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        this.mvc = MockMvcBuilders.standaloneSetup(new ExceptionThrowingController())
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void mapsNotFoundExceptionToNotFoundResponse() throws Exception {
        this.mvc.perform(get("/errors/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NotFoundException"))
                .andExpect(jsonPath("$.message").value("missing user"));
    }

    @Test
    void mapsBadRequestExceptionToBadRequestResponse() throws Exception {
        this.mvc.perform(get("/errors/bad-request"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BadRequestException"))
                .andExpect(jsonPath("$.message").value("invalid input"));
    }

    @Test
    void mapsConflictExceptionToConflictResponse() throws Exception {
        this.mvc.perform(get("/errors/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("ConflictException"))
                .andExpect(jsonPath("$.message").value("duplicate item"));
    }

    @Test
    void mapsUnexpectedExceptionToInternalServerErrorResponse() throws Exception {
        this.mvc.perform(get("/errors/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("IllegalStateException"))
                .andExpect(jsonPath("$.message").value("unexpected failure"));
    }

    @Test
    void createsNotFoundErrorMessageForMissingResource() {
        ErrorMessage message = new ApiExceptionHandler().noResourceFoundRequest(
                new ResponseStatusException(HttpStatus.NOT_FOUND));

        assertEquals("NotFoundException", message.getError());
        assertEquals("Path no encontrado... **/actuator/info, **/swagger-ui.html, **/v3/api-docs, .well-known/openid-configuration",
                message.getMessage());
    }

    @RestController
    static class ExceptionThrowingController {
        @GetMapping("/errors/not-found")
        public String notFound() {
            throw new NotFoundException("missing user");
        }

        @GetMapping("/errors/bad-request")
        public String badRequest() {
            throw new BadRequestException("invalid input");
        }

        @GetMapping("/errors/conflict")
        public String conflict() {
            throw new ConflictException("duplicate item");
        }

        @GetMapping("/errors/unexpected")
        public String unexpected() {
            throw new IllegalStateException("unexpected failure");
        }
    }
}
