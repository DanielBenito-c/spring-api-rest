package es.upm.app.data.model;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class AttractionTest {

    private static Attraction.AttractionBuilder validAttraction() {
        return Attraction.builder()
                .name("Attraction")
                .minHeightCm(120)
                .capacity(24);
    }

    @Test
    void testValidAttraction() {
        Attraction attraction = validAttraction().id(1L).build();

        assertAll(
                () -> assertEquals(1L, attraction.getId()),
                () -> assertEquals("Attraction", attraction.getName()),
                () -> assertEquals(120, attraction.getMinHeightCm()),
                () -> assertEquals(24, attraction.getCapacity())
        );
        assertValid(attraction);
    }

    @Test
    void testRequiredAttributes() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var properties = factory.getValidator().validate(new Attraction()).stream()
                    .map(violation -> violation.getPropertyPath().toString()).collect(Collectors.toSet());
            assertEquals(Set.of("name", "capacity"), properties);
        }
    }

    @Test
    void testNullNameIsInvalid() {
        assertInvalidProperty(validAttraction().name(null).build(), "name");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void testBlankNameIsInvalid(String name) {
        assertInvalidProperty(validAttraction().name(name).build(), "name");
    }

    @Test
    void testNullMinHeightIsValid() {
        assertValid(validAttraction().minHeightCm(null).build());
    }

    @Test
    void testZeroMinHeightIsValid() {
        assertValid(validAttraction().minHeightCm(0).build());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 50, 120, 200})
    void testPositiveMinHeightIsValid(int minHeightCm) {
        assertValid(validAttraction().minHeightCm(minHeightCm).build());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -50, -200})
    void testNegativeMinHeightIsInvalid(int minHeightCm) {
        assertInvalidProperty(validAttraction().minHeightCm(minHeightCm).build(), "minHeightCm");
    }

    @Test
    void testNullCapacityIsInvalid() {
        assertInvalidProperty(validAttraction().capacity(null).build(), "capacity");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -24})
    void testNonPositiveCapacityIsInvalid(int capacity) {
        assertInvalidProperty(validAttraction().capacity(capacity).build(), "capacity");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 10, 24, 100})
    void testPositiveCapacityIsValid(int capacity) {
        assertValid(validAttraction().capacity(capacity).build());
    }

    private void assertValid(Attraction attraction) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(attraction).isEmpty());
        }
    }

    private void assertInvalidProperty(Attraction attraction, String property) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var violations = factory.getValidator().validate(attraction);
            assertEquals(1, violations.size());
            assertEquals(property, violations.iterator().next().getPropertyPath().toString());
        }
    }
}
