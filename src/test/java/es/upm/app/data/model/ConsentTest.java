package es.upm.app.data.model;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ConsentTest {

    private static Consent.ConsentBuilder validConsent() {
        return Consent.builder()
                .grantedAt(LocalDateTime.of(2025, 1, 1, 10, 0))
                .source("web")
                .purpose(ConsentPurpose.BASIC)
                .user(User.builder().id(1L).name("name").build());
    }

    @Test
    void testRequiredAttributes() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var properties = factory.getValidator().validate(new Consent()).stream()
                    .map(violation -> violation.getPropertyPath().toString()).collect(Collectors.toSet());
            assertEquals(Set.of("source", "purpose"), properties);
        }
    }

    @Test
    void testValidConsent() {
        Consent consent = Consent.builder().source("test").purpose(ConsentPurpose.BASIC)
                .user(User.builder().name("name").build()).build();
        LocalDateTime before = LocalDateTime.now();
        consent.onCreate();
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(consent.getGrantedAt());
        assertFalse(consent.getGrantedAt().isBefore(before));
        assertFalse(consent.getGrantedAt().isAfter(after));
        assertNull(consent.getRevokedAt());
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(consent).isEmpty());
        }
    }

    @Test
    void testValidConsentWithAllFields() {
        LocalDateTime grantedAt = LocalDateTime.of(2025, 1, 1, 10, 0);
        LocalDateTime revokedAt = LocalDateTime.of(2025, 2, 1, 12, 0);
        Consent consent = validConsent()
                .id(1L)
                .grantedAt(grantedAt)
                .revokedAt(revokedAt)
                .build();

        assertAll(
                () -> assertEquals(1L, consent.getId()),
                () -> assertEquals("web", consent.getSource()),
                () -> assertEquals(ConsentPurpose.BASIC, consent.getPurpose()),
                () -> assertEquals(grantedAt, consent.getGrantedAt()),
                () -> assertEquals(revokedAt, consent.getRevokedAt()),
                () -> assertEquals(1L, consent.getUser().getId())
        );
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(consent).isEmpty());
        }
    }

    @Test
    void testNullSourceIsInvalid() {
        Set<String> properties = invalidProperties(validConsent().source(null).build());
        assertEquals(Set.of("source"), properties);
    }

    @Test
    void testNullPurposeIsInvalid() {
        Set<String> properties = invalidProperties(validConsent().purpose(null).build());
        assertEquals(Set.of("purpose"), properties);
    }

    @Test
    void testNullUserIsValid() {
        Set<String> properties = invalidProperties(validConsent().user(null).build());
        assertTrue(properties.isEmpty());
    }

    @ParameterizedTest
    @EnumSource(ConsentPurpose.class)
    void testAllPurposeValuesAreValid(ConsentPurpose purpose) {
        Consent consent = validConsent().purpose(purpose).build();
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(consent).isEmpty());
        }
    }

    @Test
    void testRevokedAtIsOptional() {
        Consent consentWithoutRevokedAt = validConsent().revokedAt(null).build();
        Consent consentWithRevokedAt = validConsent()
                .revokedAt(LocalDateTime.of(2025, 2, 1, 12, 0))
                .build();

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertAll(
                    () -> assertTrue(validator.validate(consentWithoutRevokedAt).isEmpty()),
                    () -> assertTrue(validator.validate(consentWithRevokedAt).isEmpty())
            );
        }
    }

    @Test
    void testOnCreateSetsGrantedAt() {
        Consent consent = validConsent().grantedAt(null).build();
        LocalDateTime before = LocalDateTime.now();

        consent.onCreate();

        LocalDateTime after = LocalDateTime.now();
        assertNotNull(consent.getGrantedAt());
        assertFalse(consent.getGrantedAt().isBefore(before));
        assertFalse(consent.getGrantedAt().isAfter(after));
    }

    @Test
    void testOnCreatePreservesRevokedAtAndOtherFields() {
        LocalDateTime revokedAt = LocalDateTime.of(2025, 2, 1, 12, 0);
        Consent consent = validConsent()
                .grantedAt(null)
                .revokedAt(revokedAt)
                .build();

        consent.onCreate();

        assertAll(
                () -> assertNotNull(consent.getGrantedAt()),
                () -> assertEquals(revokedAt, consent.getRevokedAt()),
                () -> assertEquals("web", consent.getSource()),
                () -> assertEquals(ConsentPurpose.BASIC, consent.getPurpose()),
                () -> assertEquals(1L, consent.getUser().getId())
        );
    }

    private static Set<String> invalidProperties(Consent consent) {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            return factory.getValidator().validate(consent).stream()
                    .map(violation -> violation.getPropertyPath().toString())
                    .collect(Collectors.toSet());
        }
    }
}
