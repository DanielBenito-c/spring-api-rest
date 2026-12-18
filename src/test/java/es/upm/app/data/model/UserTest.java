package es.upm.app.data.model;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {
    @Test
    void testValidUser() {
        User user = User.builder().id(1L).name("name").email("name@upm.es").age(25).active(true).build();
        assertAll(
                () -> assertEquals(1L, user.getId()),
                () -> assertEquals("name", user.getName()),
                () -> assertEquals("name@upm.es", user.getEmail()),
                () -> assertEquals(25, user.getAge()),
                () -> assertTrue(user.getActive())
        );
        assertValid(user);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 150})
    void testValidAgeBoundaries(int age) {
        assertValid(User.builder().name("name").age(age).build());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 151})
    void testInvalidAge(int age) {
        assertInvalidProperty(User.builder().name("name").age(age).build(), "age");
    }

    @ParameterizedTest
    @ValueSource(strings = {"ab", "123456789012345678901"})
    void testInvalidName(String name) {
        assertInvalidProperty(User.builder().name(name).build(), "name");
    }

    @Test
    void testInvalidEmail() {
        assertInvalidProperty(User.builder().name("name").email("invalid-email").build(), "email");
    }

    @Test
    void testNullName() {
        assertInvalidProperty(User.builder().build(), "name");
    }

    @Test
    void testNullableEmailAndAge() {
        assertValid(User.builder().name("name").build());
    }

    @Test
    void testOnCreateDefaultsActive() {
        User user = User.builder().name("name").build();
        user.onCreate();
        assertTrue(user.getActive());
    }

    @Test
    void testOnCreatePreservesInactive() {
        User user = User.builder().name("name").active(false).build();
        user.onCreate();
        assertFalse(user.getActive());
    }

    private void assertValid(User user) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(user).isEmpty());
        }
    }

    private void assertInvalidProperty(User user, String property) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var violations = factory.getValidator().validate(user);
            assertEquals(1, violations.size());
            assertEquals(property, violations.iterator().next().getPropertyPath().toString());
        }
    }
}
