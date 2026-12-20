package es.upm.app.data.repositories;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Ticket;
import es.upm.app.data.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TicketRepositoryTest {
    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ParkRepository parkRepository;

    private User persistUser(String email) {
        return userRepository.saveAndFlush(User.builder()
                .name("ticket-repository-user")
                .email(email)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.MALE)
                .active(true)
                .build());
    }

    private Park persistPark(String name) {
        return parkRepository.saveAndFlush(Park.builder()
                .name(name)
                .address("Address")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(21, 0))
                .zoneName("Zone")
                .zoneTheme("Theme")
                .build());
    }

    private Ticket ticket(User user, Park park, Ticket.TicketType type) {
        return Ticket.builder()
                .user(user)
                .park(park)
                .type(type)
                .price(new BigDecimal("29.90"))
                .purchaseDate(LocalDate.of(2025, 1, 1))
                .validDate(LocalDate.of(2025, 7, 15))
                .build();
    }

    @Test
    void testSaveAndFindById() {
        User user = persistUser("ticket-repository@upm.es");
        Park park = persistPark("Ticket Repository Park");

        Ticket saved = ticketRepository.saveAndFlush(ticket(user, park, Ticket.TicketType.FAST_PASS));
        Ticket found = ticketRepository.findById(saved.getId()).orElseThrow();

        assertAll(
                () -> assertNotNull(found.getId()),
                () -> assertEquals(user.getId(), found.getUser().getId()),
                () -> assertEquals(park.getId(), found.getPark().getId()),
                () -> assertEquals(Ticket.TicketType.FAST_PASS, found.getType()),
                () -> assertEquals(0, found.getPrice().compareTo(new BigDecimal("29.90"))),
                () -> assertEquals(LocalDate.of(2025, 1, 1), found.getPurchaseDate()),
                () -> assertEquals(LocalDate.of(2025, 7, 15), found.getValidDate())
        );
    }

    @Test
    void testFindByIdNotFound() {
        assertTrue(ticketRepository.findById(-1L).isEmpty());
    }

    @Test
    void testSaveMultipleTicketsForSameUserAndPark() {
        User user = persistUser("ticket-repository-multiple@upm.es");
        Park park = persistPark("Ticket Multiple Park");

        Ticket first = ticketRepository.saveAndFlush(ticket(user, park, Ticket.TicketType.STANDARD));
        Ticket second = ticketRepository.saveAndFlush(ticket(user, park, Ticket.TicketType.FAST_PASS));

        assertAll(
                () -> assertNotNull(first.getId()),
                () -> assertNotNull(second.getId()),
                () -> assertNotEquals(first.getId(), second.getId()),
                () -> assertEquals(2, ticketRepository.findAll().stream()
                        .filter(t -> t.getUser().getId().equals(user.getId()))
                        .filter(t -> t.getPark().getId().equals(park.getId()))
                        .count())
        );
    }

    @Test
    void testCountTicketsByPurchaseDateGroupsByUserEmailAndYear() {
        User user = persistUser("ticket-repository-report@upm.es");
        Park park = persistPark("Ticket Report Park");
        Ticket inYear = ticket(user, park, Ticket.TicketType.STANDARD);
        inYear.setPurchaseDate(LocalDate.of(2025, 6, 1));
        ticketRepository.save(inYear);
        Ticket outsideYear = ticket(user, park, Ticket.TicketType.FAST_PASS);
        outsideYear.setPurchaseDate(LocalDate.of(2026, 1, 1));
        ticketRepository.saveAndFlush(outsideYear);

        List<Object[]> counts = ticketRepository.countTicketsByPurchaseDate(
                LocalDate.of(2025, 1, 1), LocalDate.of(2026, 1, 1));

        assertEquals(1, counts.size());
        assertEquals("ticket-repository-report@upm.es", counts.getFirst()[0]);
        assertEquals(1L, ((Number) counts.getFirst()[1]).longValue());
    }

    @Test
    void testFindByUserNameAndParkNameAndTypeMatchesAllCriteria() {
        User matchingUser = persistUser("ticket-filter-user@upm.es");
        User otherUser = persistUser("ticket-filter-other-user@upm.es");
        Park matchingPark = persistPark("Ticket Filter Park");
        Park otherPark = persistPark("Other Ticket Filter Park");

        Ticket match = ticket(matchingUser, matchingPark, Ticket.TicketType.STANDARD);
        Ticket wrongUser = ticket(otherUser, matchingPark, Ticket.TicketType.STANDARD);
        Ticket wrongPark = ticket(matchingUser, otherPark, Ticket.TicketType.STANDARD);
        Ticket wrongType = ticket(matchingUser, matchingPark, Ticket.TicketType.FAST_PASS);
        ticketRepository.saveAllAndFlush(List.of(match, wrongUser, wrongPark, wrongType));

        List<Ticket> results = ticketRepository.findByUserNameAndParkNameAndType(
                "ticket-repository-user", "Ticket Filter Park", Ticket.TicketType.STANDARD);

        assertEquals(1, results.size());
        assertEquals(match.getId(), results.getFirst().getId());
    }

    @Test
    void testFindByUserNameAndParkNameAndTypeReturnsEmptyWhenNoMatch() {
        assertTrue(ticketRepository.findByUserNameAndParkNameAndType(
                "missing-user", "missing-park", Ticket.TicketType.STANDARD).isEmpty());
    }
}
