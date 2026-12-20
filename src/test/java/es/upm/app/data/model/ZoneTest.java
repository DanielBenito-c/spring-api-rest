package es.upm.app.data.model;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ZoneTest {

    private static Zone.ZoneBuilder validZone() {
        return Zone.builder()
                .name("Zone")
                .theme("Theme");
    }

    private static Attraction attraction(Long id, String name) {
        return Attraction.builder()
                .id(id)
                .name(name)
                .capacity(10)
                .build();
    }

    @Test
    void testValidZone() {
        Zone zone = validZone().id(1L).build();

        assertAll(
                () -> assertEquals(1L, zone.getId()),
                () -> assertEquals("Zone", zone.getName()),
                () -> assertEquals("Theme", zone.getTheme()),
                () -> assertNotNull(zone.getAttractions()),
                () -> assertTrue(zone.getAttractions().isEmpty())
        );
        assertValid(zone);
    }

    @Test
    void testRequiredAttributes() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var properties = factory.getValidator().validate(new Zone()).stream()
                    .map(violation -> violation.getPropertyPath().toString()).collect(Collectors.toSet());
            assertEquals(Set.of("name", "theme"), properties);
        }
    }

    @Test
    void testNullNameIsInvalid() {
        assertInvalidProperty(validZone().name(null).build(), "name");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void testBlankNameIsInvalid(String name) {
        assertInvalidProperty(validZone().name(name).build(), "name");
    }

    @Test
    void testNullThemeIsInvalid() {
        assertInvalidProperty(validZone().theme(null).build(), "theme");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void testBlankThemeIsInvalid(String theme) {
        assertInvalidProperty(validZone().theme(theme).build(), "theme");
    }

    @Test
    void testBuilderDefaultsAttractionsToEmptyList() {
        Zone first = validZone().build();
        Zone second = validZone().build();

        assertAll(
                () -> assertNotNull(first.getAttractions()),
                () -> assertTrue(first.getAttractions().isEmpty()),
                () -> assertNotSame(first.getAttractions(), second.getAttractions())
        );
    }

    @Test
    void testAddAttraction() {
        Zone zone = validZone().build();
        Attraction attraction = attraction(1L, "Attraction");

        zone.addAttraction(attraction);

        assertAll(
                () -> assertEquals(1, zone.getAttractions().size()),
                () -> assertSame(attraction, zone.getAttractions().getFirst())
        );
    }

    @Test
    void testAddMultipleAttractions() {
        Zone zone = validZone().build();
        Attraction first = attraction(1L, "First");
        Attraction second = attraction(2L, "Second");

        zone.addAttraction(first);
        zone.addAttraction(second);

        assertEquals(2, zone.getAttractions().size());
        assertTrue(zone.getAttractions().contains(first));
        assertTrue(zone.getAttractions().contains(second));
    }

    @Test
    void testAddNullAttractionThrows() {
        Zone zone = validZone().build();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> zone.addAttraction(null)
        );

        assertEquals("attraction es obligatoria", exception.getMessage());
        assertTrue(zone.getAttractions().isEmpty());
    }

    @Test
    void testAddDuplicateAttractionThrows() {
        Zone zone = validZone().build();
        Attraction attraction = attraction(1L, "Attraction");
        zone.addAttraction(attraction);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> zone.addAttraction(attraction)
        );

        assertEquals("la attraction ya está en la zona", exception.getMessage());
        assertEquals(1, zone.getAttractions().size());
    }

    private void assertValid(Zone zone) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(zone).isEmpty());
        }
    }

    private void assertInvalidProperty(Zone zone, String property) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var violations = factory.getValidator().validate(zone);
            assertEquals(1, violations.size());
            assertEquals(property, violations.iterator().next().getPropertyPath().toString());
        }
    }
}
