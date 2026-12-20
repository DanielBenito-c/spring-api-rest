package es.upm.app.data.model;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class TicketTest {

    private static Ticket.TicketBuilder validTicket() {
        return Ticket.builder()
                .user(User.builder().id(1L).name("name").build())
                .park(Park.builder()
                        .name("Park")
                        .address("Address")
                        .openingTime(LocalTime.of(9, 0))
                        .closingTime(LocalTime.of(21, 0))
                        .zoneName("Zone")
                        .zoneTheme("Theme")
                        .build())
                .type(Ticket.TicketType.STANDARD)
                .price(new BigDecimal("25.00"))
                .purchaseDate(LocalDate.of(2025, 1, 1))
                .validDate(LocalDate.of(2025, 7, 15));
    }

    @Test
    void testValidTicket() {
        Ticket ticket = validTicket().id(1L).build();

        assertAll(
                () -> assertEquals(1L, ticket.getId()),
                () -> assertEquals(1L, ticket.getUser().getId()),
                () -> assertEquals("Park", ticket.getPark().getName()),
                () -> assertEquals(Ticket.TicketType.STANDARD, ticket.getType()),
                () -> assertEquals(new BigDecimal("25.00"), ticket.getPrice()),
                () -> assertEquals(LocalDate.of(2025, 1, 1), ticket.getPurchaseDate()),
                () -> assertEquals(LocalDate.of(2025, 7, 15), ticket.getValidDate())
        );
        assertValid(ticket);
    }

    @Test
    void testRequiredAttributes() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var properties = factory.getValidator().validate(new Ticket()).stream()
                    .map(violation -> violation.getPropertyPath().toString()).collect(Collectors.toSet());
            assertEquals(Set.of("user", "park", "type", "price", "validDate"), properties);
        }
    }

    @Test
    void testNullUserIsInvalid() {
        assertInvalidProperty(validTicket().user(null).build(), "user");
    }

    @Test
    void testNullParkIsInvalid() {
        assertInvalidProperty(validTicket().park(null).build(), "park");
    }

    @Test
    void testNullTypeIsInvalid() {
        assertInvalidProperty(validTicket().type(null).build(), "type");
    }

    @Test
    void testNullPriceIsInvalid() {
        assertInvalidProperty(validTicket().price(null).build(), "price");
    }

    @Test
    void testNullValidDateIsInvalid() {
        assertInvalidProperty(validTicket().validDate(null).build(), "validDate");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.0", "0.01", "25.00"})
    void testValidPrices(String price) {
        assertValid(validTicket().price(new BigDecimal(price)).build());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "-1", "-100.00"})
    void testNegativePricesAreInvalid(String price) {
        assertInvalidProperty(validTicket().price(new BigDecimal(price)).build(), "price");
    }

    @ParameterizedTest
    @EnumSource(Ticket.TicketType.class)
    void testAllTicketTypesAreValid(Ticket.TicketType type) {
        assertValid(validTicket().type(type).build());
    }

    @Test
    void testPurchaseDateBeforeValidDateIsValid() {
        Ticket ticket = validTicket()
                .purchaseDate(LocalDate.of(2025, 7, 14))
                .validDate(LocalDate.of(2025, 7, 15))
                .build();

        assertValid(ticket);
    }

    @Test
    void testPurchaseDateEqualToValidDateIsValid() {
        Ticket ticket = validTicket()
                .purchaseDate(LocalDate.of(2025, 7, 15))
                .validDate(LocalDate.of(2025, 7, 15))
                .build();

        assertValid(ticket);
    }

    @Test
    void testPurchaseDateAfterValidDateIsInvalid() {
        Ticket ticket = validTicket()
                .purchaseDate(LocalDate.of(2025, 7, 16))
                .validDate(LocalDate.of(2025, 7, 15))
                .build();

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var violations = factory.getValidator().validate(ticket);
            assertEquals(1, violations.size());
            var violation = violations.iterator().next();
            assertEquals("purchaseDate", violation.getPropertyPath().toString());
            assertTrue(violation.getMessage().contains("purchaseDate no puede ser posterior a validDate"));
        }
    }

    @Test
    void testNullPurchaseDateIsValid() {
        assertValid(validTicket().purchaseDate(null).build());
    }

    @Test
    void testOnCreateSetsPurchaseDate() {
        Ticket ticket = validTicket().purchaseDate(null).build();
        LocalDate before = LocalDate.now();

        ticket.onCreate();

        LocalDate after = LocalDate.now();
        assertNotNull(ticket.getPurchaseDate());
        assertFalse(ticket.getPurchaseDate().isBefore(before));
        assertFalse(ticket.getPurchaseDate().isAfter(after));
    }

    private void assertValid(Ticket ticket) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(ticket).isEmpty());
        }
    }

    private void assertInvalidProperty(Ticket ticket, String property) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var violations = factory.getValidator().validate(ticket);
            assertEquals(1, violations.size());
            assertEquals(property, violations.iterator().next().getPropertyPath().toString());
        }
    }
}
