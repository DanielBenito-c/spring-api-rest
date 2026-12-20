package es.upm.app.services;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Ticket;
import es.upm.app.data.model.User;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.TicketRepository;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.services.dto.VisitsReport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class VisitsReportServiceTest {
    @Autowired
    private VisitsReportService visitsReportService;
    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ParkRepository parkRepository;

    private User persistUser(String name, String email) {
        return userRepository.saveAndFlush(User.builder()
                .name(name)
                .email(email)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.FEMALE)
                .active(true)
                .build());
    }

    private Park persistPark() {
        return parkRepository.saveAndFlush(Park.builder()
                .name("Visits Report Test Park")
                .address("Address")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(21, 0))
                .zoneName("Zone")
                .zoneTheme("Theme")
                .build());
    }

    private void persistTicket(User user, Park park, LocalDate purchaseDate) {
        ticketRepository.save(Ticket.builder()
                .user(user)
                .park(park)
                .type(Ticket.TicketType.STANDARD)
                .price(new BigDecimal("29.90"))
                .purchaseDate(purchaseDate)
                .validDate(purchaseDate.plusDays(1))
                .build());
    }

    @Test
    void testFindVisitsByYearGroupsTicketsByUserEmailAndIncludesYearBoundaries() {
        User firstUser = persistUser("report-user-one", "report-one@upm.es");
        User secondUser = persistUser("report-user-two", "report-two@upm.es");
        Park park = persistPark();
        persistTicket(firstUser, park, LocalDate.of(2039, 12, 31));
        persistTicket(firstUser, park, LocalDate.of(2040, 1, 1));
        persistTicket(firstUser, park, LocalDate.of(2040, 12, 31));
        persistTicket(secondUser, park, LocalDate.of(2040, 6, 1));
        persistTicket(secondUser, park, LocalDate.of(2041, 1, 1));
        ticketRepository.flush();

        List<VisitsReport> report = visitsReportService.findVisitsByYear(2040);

        assertEquals(2, report.size());
        assertEquals("report-one@upm.es", report.get(0).getEmail());
        assertEquals(2L, report.get(0).getVisits());
        assertEquals("report-two@upm.es", report.get(1).getEmail());
        assertEquals(1L, report.get(1).getVisits());
    }

    @Test
    void testFindVisitsByYearReturnsEmptyWhenThereAreNoVisits() {
        assertTrue(visitsReportService.findVisitsByYear(2037).isEmpty());
    }
}
