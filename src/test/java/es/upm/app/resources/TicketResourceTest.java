package es.upm.app.resources;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.User;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.TicketRepository;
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
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TicketResourceTest {
    @Autowired
    private TicketResource controller;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ParkRepository parkRepository;
    @Autowired
    private TicketRepository ticketRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        this.mvc = MockMvcBuilders.standaloneSetup(this.controller)
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    private User persistUser() {
        return this.userRepository.saveAndFlush(User.builder()
                .name("ticket-resource-user")
                .email("ticket-resource-user@upm.es")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.FEMALE)
                .active(true)
                .build());
    }

    private Park persistPark() {
        return this.parkRepository.saveAndFlush(Park.builder()
                .name("Ticket Resource Park")
                .address("Main Street 1")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(21, 0))
                .zoneName("Initial Zone")
                .zoneTheme("Initial Theme")
                .build());
    }

    @Test
    void createsTicketForExistingUserAndPark() throws Exception {
        User user = this.persistUser();
        Park park = this.persistPark();
        long ticketCount = this.ticketRepository.count();
        LocalDate validDate = LocalDate.now().plusDays(1);
        this.mvc.perform(post("/tickets").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user":{"id":%d},"park":{"id":%d},"type":"STANDARD","price":25.00,"validDate":"%s"}
                                """.formatted(user.getId(), park.getId(), validDate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.user.id").value(user.getId()))
                .andExpect(jsonPath("$.park.id").value(park.getId()))
                .andExpect(jsonPath("$.type").value("STANDARD"))
                .andExpect(jsonPath("$.price").value(25.00))
                .andExpect(jsonPath("$.validDate").value(validDate.toString()))
                .andExpect(jsonPath("$.purchaseDate").value(LocalDate.now().toString()));

        assertEquals(ticketCount + 1, this.ticketRepository.count());
    }

    @Test
    void returnsNotFoundWhenUserDoesNotExist() throws Exception {
        Park park = this.persistPark();

        this.mvc.perform(post("/tickets").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user":{"id":999999},"park":{"id":%d},"type":"STANDARD","price":25.00,"validDate":"%s"}
                                """.formatted(park.getId(), LocalDate.now().plusDays(1))))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsNotFoundWhenParkDoesNotExist() throws Exception {
        User user = this.persistUser();

        this.mvc.perform(post("/tickets").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user":{"id":%d},"park":{"id":999999},"type":"STANDARD","price":25.00,"validDate":"%s"}
                                """.formatted(user.getId(), LocalDate.now().plusDays(1))))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidPrice() throws Exception {
        User user = this.persistUser();
        Park park = this.persistPark();

        this.mvc.perform(post("/tickets").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user":{"id":%d},"park":{"id":%d},"type":"STANDARD","price":-1,"validDate":"%s"}
                                """.formatted(user.getId(), park.getId(), LocalDate.now().plusDays(1))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsInvalidDateFormat() throws Exception {
        User user = this.persistUser();
        Park park = this.persistPark();

        this.mvc.perform(post("/tickets").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user":{"id":%d},"park":{"id":%d},"type":"STANDARD","price":25.00,"validDate":"15-07-2026"}
                                """.formatted(user.getId(), park.getId())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listsTicketsAsJson() throws Exception {
        this.mvc.perform(get("/tickets"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(2)));
    }

    @Test
    void findsTicketsByUserNameParkNameAndType() throws Exception {
        this.mvc.perform(get("/tickets/by-user-park-type")
                        .queryParam("userName", "user2")
                        .queryParam("parkName", "Parque UPM")
                        .queryParam("type", "FAST_PASS"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].user.name").value("user2"))
                .andExpect(jsonPath("$[0].park.name").value("Parque UPM"))
                .andExpect(jsonPath("$[0].type").value("FAST_PASS"));
    }

    @Test
    void returnsEmptyWhenTicketFilterDoesNotMatch() throws Exception {
        this.mvc.perform(get("/tickets/by-user-park-type")
                        .queryParam("userName", "missing-user")
                        .queryParam("parkName", "missing-park")
                        .queryParam("type", "STANDARD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(0)));
    }

    @Test
    void rejectsInvalidTicketFilterType() throws Exception {
        this.mvc.perform(get("/tickets/by-user-park-type")
                        .queryParam("userName", "user2")
                        .queryParam("parkName", "Parque UPM")
                        .queryParam("type", "UNKNOWN"))
                .andExpect(status().isBadRequest());
    }
}
