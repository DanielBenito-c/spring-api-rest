package es.upm.app.data.model;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private static User.UserBuilder validUser() {
        return User.builder()
                .name("name")
                .email("name@upm.es")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.MALE);
    }

    @Test
    void testValidUser() {
        User user = validUser().id(1L).active(true).build();
        assertAll(
                () -> assertEquals(1L, user.getId()),
                () -> assertEquals("name", user.getName()),
                () -> assertEquals("name@upm.es", user.getEmail()),
                () -> assertEquals(LocalDate.of(1990, 1, 1), user.getDateOfBirth()),
                () -> assertEquals(User.Gender.MALE, user.getGender()),
                () -> assertTrue(user.getActive())
        );
        assertValid(user);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1900-01-01", "2000-06-15"})
    void testValidDateOfBirth(String dateOfBirth) {
        assertValid(validUser().dateOfBirth(LocalDate.parse(dateOfBirth)).build());
    }

    @Test
    void testInvalidDateOfBirthBeforeMinYear() {
        assertInvalidProperty(validUser().dateOfBirth(LocalDate.of(1899, 12, 31)).build(), "dateOfBirth");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void testBlankName(String name) {
        assertInvalidProperty(validUser().name(name).build(), "name");
    }

    @Test
    void testNameTooLong() {
        assertInvalidProperty(validUser().name("a".repeat(51)).build(), "name");
    }

    @Test
    void testValidNameAtMaxLength() {
        assertValid(validUser().name("a".repeat(50)).build());
    }

    @Test
    void testNullName() {
        assertInvalidProperty(validUser().name(null).build(), "name");
    }

    @Test
    void testInvalidEmail() {
        assertInvalidProperty(validUser().email("invalid-email").build(), "email");
    }

    @Test
    void testNullEmail() {
        assertInvalidProperty(validUser().email(null).build(), "email");
    }

    @Test
    void testNullDateOfBirth() {
        assertInvalidProperty(validUser().dateOfBirth(null).build(), "dateOfBirth");
    }

    @Test
    void testNullGender() {
        assertInvalidProperty(validUser().gender(null).build(), "gender");
    }

    @Test
    void testOnCreateDefaultsActive() {
        User user = validUser().build();
        user.onCreate();
        assertTrue(user.getActive());
    }

    @Test
    void testOnCreatePreservesInactive() {
        User user = validUser().active(false).build();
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
