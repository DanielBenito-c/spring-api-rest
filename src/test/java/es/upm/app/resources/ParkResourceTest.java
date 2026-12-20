package es.upm.app.resources;

import es.upm.app.data.repositories.ParkRepository;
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
class ParkResourceTest {
    @Autowired
    private ParkResource controller;
    @Autowired
    private ParkRepository parkRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        this.mvc = MockMvcBuilders.standaloneSetup(this.controller)
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void createsParkWithInitialZone() throws Exception {
        long parkCount = this.parkRepository.count();

        this.mvc.perform(post("/parks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Resource Park",
                                  "address": "Main Street 1",
                                  "openingTime": "09:00:00",
                                  "closingTime": "21:00:00",
                                  "zones": [
                                    {"name": "Fantasy Zone", "theme": "FANTASY"}
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Resource Park"))
                .andExpect(jsonPath("$.address").value("Main Street 1"))
                .andExpect(jsonPath("$.openingTime").value("09:00:00"))
                .andExpect(jsonPath("$.closingTime").value("21:00:00"))
                .andExpect(jsonPath("$.zones", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$.zones[0].name").value("Fantasy Zone"))
                .andExpect(jsonPath("$.zones[0].theme").value("FANTASY"));

        assertEquals(parkCount + 1, this.parkRepository.count());
    }

    @Test
    void rejectsBlankParkFields() throws Exception {
        this.mvc.perform(post("/parks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " ",
                                  "address": "Main Street 1",
                                  "openingTime": "09:00:00",
                                  "closingTime": "21:00:00",
                                  "zones": [{"name": "Fantasy Zone", "theme": "FANTASY"}]
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidTimeFormat() throws Exception {
        this.mvc.perform(post("/parks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Resource Park",
                                  "address": "Main Street 1",
                                  "openingTime": "morning",
                                  "closingTime": "21:00:00",
                                  "zones": [{"name": "Fantasy Zone", "theme": "FANTASY"}]
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsParkWithoutZones() throws Exception {
        this.mvc.perform(post("/parks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Zone-less Park",
                                  "address": "Main Street 1",
                                  "openingTime": "09:00:00",
                                  "closingTime": "21:00:00",
                                  "zones": []
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listsParksAsJsonWithTheirZones() throws Exception {
        this.mvc.perform(get("/parks"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", org.hamcrest.Matchers.not(org.hamcrest.Matchers.empty())))
                .andExpect(jsonPath("$[0].zones", org.hamcrest.Matchers.not(org.hamcrest.Matchers.empty())));
    }

}
