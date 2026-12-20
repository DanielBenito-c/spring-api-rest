package es.upm.app.data.model;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalTime;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ParkTest {

    private static Park.ParkBuilder validPark() {
        return Park.builder()
                .name("Park")
                .address("Address")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(21, 0))
                .zoneName("Zone")
                .zoneTheme("Theme");
    }

    @Test
    void testValidPark() {
        Park park = validPark().build();
        park.setId(1L);

        assertAll(
                () -> assertEquals(1L, park.getId()),
                () -> assertEquals("Park", park.getName()),
                () -> assertEquals("Address", park.getAddress()),
                () -> assertEquals(LocalTime.of(9, 0), park.getOpeningTime()),
                () -> assertEquals(LocalTime.of(21, 0), park.getClosingTime()),
                () -> assertEquals(1, park.getZones().size()),
                () -> assertEquals("Zone", park.getZones().getFirst().getName()),
                () -> assertEquals("Theme", park.getZones().getFirst().getTheme())
        );
        assertValid(park);
    }

    @Test
    void testRequiredAttributes() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var properties = factory.getValidator().validate(new Park()).stream()
                    .map(violation -> violation.getPropertyPath().toString()).collect(Collectors.toSet());
            assertEquals(Set.of("name", "address", "openingTime", "closingTime", "zones"), properties);
        }
    }

    @Test
    void testNullNameIsInvalid() {
        assertInvalidProperty(validPark().name(null).build(), "name");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void testBlankNameIsInvalid(String name) {
        assertInvalidProperty(validPark().name(name).build(), "name");
    }

    @Test
    void testNullAddressIsInvalid() {
        assertInvalidProperty(validPark().address(null).build(), "address");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void testBlankAddressIsInvalid(String address) {
        assertInvalidProperty(validPark().address(address).build(), "address");
    }

    @Test
    void testNullOpeningTimeIsInvalid() {
        assertInvalidProperty(validPark().openingTime(null).build(), "openingTime");
    }

    @Test
    void testNullClosingTimeIsInvalid() {
        assertInvalidProperty(validPark().closingTime(null).build(), "closingTime");
    }

    @Test
    void testEmptyZonesIsInvalid() {
        Park park = new Park();
        park.setName("Park");
        park.setAddress("Address");
        park.setOpeningTime(LocalTime.of(9, 0));
        park.setClosingTime(LocalTime.of(21, 0));

        assertInvalidProperty(park, "zones");
    }

    @Test
    void testAddZone() {
        Park park = validPark().build();

        Zone added = park.addZone("Second Zone", "Second Theme");

        assertAll(
                () -> assertEquals(2, park.getZones().size()),
                () -> assertSame(added, park.getZones().get(1)),
                () -> assertEquals("Second Zone", added.getName()),
                () -> assertEquals("Second Theme", added.getTheme()),
                () -> assertNotNull(added.getAttractions()),
                () -> assertTrue(added.getAttractions().isEmpty())
        );
    }

    @Test
    void testInitialZoneIsValidated() {
        Park park = validPark()
                .zoneName(" ")
                .zoneTheme(null)
                .build();

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var properties = factory.getValidator().validate(park).stream()
                    .map(violation -> violation.getPropertyPath().toString()).collect(Collectors.toSet());
            assertTrue(properties.contains("zones[0].name"));
            assertTrue(properties.contains("zones[0].theme"));
        }
    }

    private void assertValid(Park park) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(park).isEmpty());
        }
    }

    private void assertInvalidProperty(Park park, String property) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var violations = factory.getValidator().validate(park);
            assertEquals(1, violations.size());
            assertEquals(property, violations.iterator().next().getPropertyPath().toString());
        }
    }
}
