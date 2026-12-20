package es.upm.app.resources;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Ticket;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class VisitsReportResourceTest {
    @Autowired
    private VisitsReportResource controller;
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
                .name("visits-report-resource-user")
                .email("visits-report-resource@upm.es")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.FEMALE)
                .active(true)
                .build());
    }

    private Park persistPark() {
        return this.parkRepository.saveAndFlush(Park.builder()
                .name("Visits Report Resource Park")
                .address("Address")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(21, 0))
                .zoneName("Zone")
                .zoneTheme("Theme")
                .build());
    }

    private void persistTicket(User user, Park park, LocalDate purchaseDate) {
        this.ticketRepository.save(Ticket.builder()
                .user(user)
                .park(park)
                .type(Ticket.TicketType.STANDARD)
                .price(new BigDecimal("29.90"))
                .purchaseDate(purchaseDate)
                .validDate(purchaseDate.plusDays(1))
                .build());
    }

    @Test
    void findsVisitsByYearAsJson() throws Exception {
        User user = this.persistUser();
        Park park = this.persistPark();
        this.persistTicket(user, park, LocalDate.of(2042, 1, 1));
        this.persistTicket(user, park, LocalDate.of(2042, 12, 31));
        this.persistTicket(user, park, LocalDate.of(2043, 1, 1));
        this.ticketRepository.flush();

        this.mvc.perform(get("/visits/by-year").queryParam("year", "2042"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("visits-report-resource@upm.es"))
                .andExpect(jsonPath("$[0].visits").value(2));
    }

    @Test
    void returnsEmptyReportWhenYearHasNoVisits() throws Exception {
        this.mvc.perform(get("/visits/by-year").queryParam("year", "2043"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(0)));
    }
}
