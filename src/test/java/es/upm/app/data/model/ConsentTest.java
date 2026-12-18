package es.upm.app.data.model;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ConsentTest {
    @Test
    void testRequiredAttributes() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var properties = factory.getValidator().validate(new Consent()).stream()
                    .map(violation -> violation.getPropertyPath().toString()).collect(Collectors.toSet());
            assertEquals(Set.of("source", "purpose", "user"), properties);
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
}
