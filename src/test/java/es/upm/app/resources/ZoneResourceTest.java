package es.upm.app.resources;

import es.upm.app.data.model.Attraction;
import es.upm.app.data.model.Park;
import es.upm.app.data.repositories.AttractionRepository;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.resources.httperrors.ApiExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ZoneResourceTest {
    @Autowired
    private ZoneResource controller;
    @Autowired
    private ParkRepository parkRepository;
    @Autowired
    private AttractionRepository attractionRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        this.mvc = MockMvcBuilders.standaloneSetup(this.controller)
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    private Park persistPark() {
        return this.parkRepository.saveAndFlush(Park.builder()
                .name("Zone Resource Park")
                .address("Test address")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(21, 0))
                .zoneName("Initial zone")
                .zoneTheme("Initial theme")
                .build());
    }

    private Attraction persistAttraction(String name) {
        return this.attractionRepository.saveAndFlush(Attraction.builder()
                .name(name)
                .capacity(20)
                .build());
    }

    @Test
    void createsZoneForParkWithAttractionsFromRequestParameters() throws Exception {
        Park park = this.persistPark();
        Attraction first = this.persistAttraction("Zone Resource Attraction 1");
        Attraction second = this.persistAttraction("Zone Resource Attraction 2");

        this.mvc.perform(post("/zones")
                        .queryParam("parkId", park.getId().toString())
                        .queryParam("attractionIds", first.getId().toString(), second.getId().toString())
                        .queryParam("name", "New Zone")
                        .queryParam("theme", "Adventure"))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("New Zone"))
                .andExpect(jsonPath("$.theme").value("Adventure"))
                .andExpect(jsonPath("$.attractions.length()").value(2));
    }

    @Test
    void createsZoneWithoutAttractions() throws Exception {
        Park park = this.persistPark();

        this.mvc.perform(post("/zones")
                        .queryParam("parkId", park.getId().toString())
                        .queryParam("name", "Empty Zone")
                        .queryParam("theme", "Quiet"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Empty Zone"))
                .andExpect(jsonPath("$.attractions", org.hamcrest.Matchers.hasSize(0)));
    }

    @Test
    void returnsNotFoundWhenParkDoesNotExist() throws Exception {
        this.mvc.perform(post("/zones")
                        .queryParam("parkId", "999999")
                        .queryParam("name", "Orphan Zone")
                        .queryParam("theme", "Adventure"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsNotFoundWhenAnAttractionDoesNotExist() throws Exception {
        Park park = this.persistPark();

        this.mvc.perform(post("/zones")
                        .queryParam("parkId", park.getId().toString())
                        .queryParam("attractionIds", "999999")
                        .queryParam("name", "Invalid Zone")
                        .queryParam("theme", "Adventure"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsZoneWithoutNameOrTheme() throws Exception {
        Park park = this.persistPark();

        this.mvc.perform(post("/zones")
                        .queryParam("parkId", park.getId().toString())
                        .queryParam("name", "")
                        .queryParam("theme", ""))
                .andExpect(status().isBadRequest());
    }
}
