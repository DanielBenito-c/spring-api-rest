package es.upm.app.services;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Ticket;
import es.upm.app.data.model.User;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.TicketRepository;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.services.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TicketServiceTest {
    @Autowired
    private TicketService ticketService;
    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ParkRepository parkRepository;

    private User persistUser(String email) {
        return persistUser("ticket-service-user", email);
    }

    private User persistUser(String name, String email) {
        return userRepository.saveAndFlush(User.builder()
                .name(name)
                .email(email)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.FEMALE)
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

    private Ticket ticket(Long userId, Long parkId, Ticket.TicketType type, String price, LocalDate validDate) {
        Park parkReference = Park.builder().build();
        parkReference.setId(parkId);
        return Ticket.builder()
                .user(User.builder().id(userId).build())
                .park(parkReference)
                .type(type)
                .price(new BigDecimal(price))
                .validDate(validDate)
                .build();
    }

    @Test
    void testCreate() {
        User user = persistUser("ticket-service@upm.es");
        Park park = persistPark("Ticket Service Park");
        LocalDate validDate = LocalDate.now().plusDays(1);
        Ticket ticket = ticket(user.getId(), park.getId(), Ticket.TicketType.STANDARD, "29.90", validDate);

        Ticket created = ticketService.create(ticket);

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals(user.getId(), created.getUser().getId()),
                () -> assertEquals("ticket-service@upm.es", created.getUser().getEmail()),
                () -> assertEquals(park.getId(), created.getPark().getId()),
                () -> assertEquals("Ticket Service Park", created.getPark().getName()),
                () -> assertEquals(Ticket.TicketType.STANDARD, created.getType()),
                () -> assertEquals(0, created.getPrice().compareTo(new BigDecimal("29.90"))),
                () -> assertEquals(validDate, created.getValidDate()),
                () -> assertEquals(LocalDate.now(), created.getPurchaseDate()),
                () -> assertTrue(ticketRepository.findById(created.getId()).isPresent())
        );
    }

    @Test
    void testCreateUserNotFound() {
        long ticketCount = ticketRepository.count();
        Ticket ticket = ticket(-1L, -1L, Ticket.TicketType.STANDARD, "29.90", LocalDate.now().plusDays(1));

        assertThrows(NotFoundException.class, () -> ticketService.create(ticket));
        assertEquals(ticketCount, ticketRepository.count());
        assertNull(ticket.getId());
    }

    @Test
    void testCreateParkNotFound() {
        User user = persistUser("ticket-service-no-park@upm.es");
        long ticketCount = ticketRepository.count();
        Ticket ticket = ticket(user.getId(), -1L, Ticket.TicketType.FAST_PASS, "49.90", LocalDate.now().plusDays(1));

        assertThrows(NotFoundException.class, () -> ticketService.create(ticket));
        assertEquals(ticketCount, ticketRepository.count());
        assertNull(ticket.getId());
    }

    @Test
    void testCreateAllowsMultipleTicketsForSameUserAndPark() {
        User user = persistUser("ticket-service-multiple@upm.es");
        Park park = persistPark("Ticket Service Multiple Park");

        Ticket first = ticketService.create(
                ticket(user.getId(), park.getId(), Ticket.TicketType.STANDARD, "29.90", LocalDate.now().plusDays(1)));
        Ticket second = ticketService.create(
                ticket(user.getId(), park.getId(), Ticket.TicketType.FAST_PASS, "49.90", LocalDate.now().plusDays(2)));

        assertAll(
                () -> assertNotNull(first.getId()),
                () -> assertNotNull(second.getId()),
                () -> assertNotEquals(first.getId(), second.getId()),
                () -> assertTrue(ticketRepository.findById(first.getId()).isPresent()),
                () -> assertTrue(ticketRepository.findById(second.getId()).isPresent())
        );
    }

    @Test
    void testFindAll() {
        User user = persistUser("ticket-service-find-all@upm.es");
        Park park = persistPark("Ticket Service Find All Park");
        Ticket created = ticketService.create(
                ticket(user.getId(), park.getId(), Ticket.TicketType.STANDARD, "29.90", LocalDate.now().plusDays(1)));

        assertTrue(ticketService.findAll().anyMatch(t -> t.getId().equals(created.getId())));
    }

    @Test
    void testFindByUserNameAndParkNameAndTypeMatchesAllCriteria() {
        User matchingUser = persistUser("matching-user", "ticket-service-matching@upm.es");
        User otherUser = persistUser("other-user", "ticket-service-other@upm.es");
        Park matchingPark = persistPark("Ticket Service Filter Park");
        Park otherPark = persistPark("Other Ticket Service Filter Park");

        Ticket match = ticketService.create(ticket(matchingUser.getId(), matchingPark.getId(),
                Ticket.TicketType.STANDARD, "29.90", LocalDate.now().plusDays(1)));
        ticketService.create(ticket(otherUser.getId(), matchingPark.getId(),
                Ticket.TicketType.STANDARD, "29.90", LocalDate.now().plusDays(1)));
        ticketService.create(ticket(matchingUser.getId(), otherPark.getId(),
                Ticket.TicketType.STANDARD, "29.90", LocalDate.now().plusDays(1)));
        ticketService.create(ticket(matchingUser.getId(), matchingPark.getId(),
                Ticket.TicketType.FAST_PASS, "49.90", LocalDate.now().plusDays(1)));

        var results = ticketService.findByUserNameAndParkNameAndType(
                "matching-user", "Ticket Service Filter Park", Ticket.TicketType.STANDARD).toList();

        assertEquals(1, results.size());
        assertEquals(match.getId(), results.getFirst().getId());
    }

    @Test
    void testFindByUserNameAndParkNameAndTypeReturnsEmptyWhenNoMatch() {
        assertTrue(ticketService.findByUserNameAndParkNameAndType(
                "missing-user", "missing-park", Ticket.TicketType.STANDARD).toList().isEmpty());
    }
}
