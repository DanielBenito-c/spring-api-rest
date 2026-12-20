package es.upm.app.resources;

import es.upm.app.data.repositories.AttractionRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AttractionResourceTest {
    @Autowired
    private AttractionResource controller;
    @Autowired
    private AttractionRepository attractionRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        this.mvc = MockMvcBuilders.standaloneSetup(this.controller)
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void createsAttractionAsJson() throws Exception {
        long attractionCount = this.attractionRepository.count();

        this.mvc.perform(post("/attractions").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"River Ride","minHeightCm":120,"capacity":24}
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("River Ride"))
                .andExpect(jsonPath("$.minHeightCm").value(120))
                .andExpect(jsonPath("$.capacity").value(24));

        assertEquals(attractionCount + 1, this.attractionRepository.count());
    }

    @Test
    void allowsOmittingOptionalMinimumHeight() throws Exception {
        this.mvc.perform(post("/attractions").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Accessible Ride","capacity":10}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.minHeightCm").doesNotExist())
                .andExpect(jsonPath("$.capacity").value(10));
    }

    @Test
    void rejectsInvalidAttractionFields() throws Exception {
        for (String body : new String[]{
                "{}",
                "{\"name\":\"\",\"capacity\":10}",
                "{\"name\":\"Ride\"}",
                "{\"name\":\"Ride\",\"capacity\":0}",
                "{\"name\":\"Ride\",\"minHeightCm\":-1,\"capacity\":10}"
        }) {
            this.mvc.perform(post("/attractions").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        this.mvc.perform(post("/attractions").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listsAttractionsAsJson() throws Exception {
        this.mvc.perform(get("/attractions"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(3)))
                .andExpect(jsonPath("$[*].name", org.hamcrest.Matchers.hasItem("Montaña Rusa")));
    }

}
