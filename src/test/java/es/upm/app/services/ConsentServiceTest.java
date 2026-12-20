package es.upm.app.services;

import es.upm.app.data.model.Consent;
import es.upm.app.data.model.ConsentPurpose;
import es.upm.app.data.model.User;
import es.upm.app.data.repositories.ConsentRepository;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.services.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ConsentServiceTest {
    @Autowired
    private ConsentService consentService;
    @Autowired
    private ConsentRepository consentRepository;
    @Autowired
    private UserRepository userRepository;

    private User persistUser(String email) {
        return userRepository.saveAndFlush(User.builder()
                .name("consent-service-user")
                .email(email)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.FEMALE)
                .active(true)
                .build());
    }

    @Test
    void testCreate() {
        User user = persistUser("consent-service@upm.es");
        Consent consent = Consent.builder()
                .source("web")
                .purpose(ConsentPurpose.BASIC)
                .user(User.builder().id(user.getId()).build())
                .build();
        LocalDateTime before = LocalDateTime.now();

        Consent created = consentService.create(consent);

        LocalDateTime after = LocalDateTime.now();
        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals("web", created.getSource()),
                () -> assertEquals(ConsentPurpose.BASIC, created.getPurpose()),
                () -> assertNull(created.getRevokedAt()),
                () -> assertNotNull(created.getGrantedAt()),
                () -> assertFalse(created.getGrantedAt().isBefore(before)),
                () -> assertFalse(created.getGrantedAt().isAfter(after)),
                () -> assertEquals(user.getId(), created.getUser().getId()),
                () -> assertEquals("consent-service@upm.es", created.getUser().getEmail()),
                () -> assertTrue(consentRepository.findById(created.getId()).isPresent())
        );
    }

    @Test
    void testCreatePreservesRevokedAt() {
        User user = persistUser("consent-service-revoked@upm.es");
        LocalDateTime revokedAt = LocalDateTime.of(2025, 2, 1, 12, 0);
        Consent consent = Consent.builder()
                .source("mobile")
                .purpose(ConsentPurpose.MARKETING)
                .revokedAt(revokedAt)
                .user(User.builder().id(user.getId()).build())
                .build();

        Consent created = consentService.create(consent);

        assertAll(
                () -> assertEquals(revokedAt, created.getRevokedAt()),
                () -> assertEquals(ConsentPurpose.MARKETING, created.getPurpose()),
                () -> assertNotNull(created.getGrantedAt())
        );
    }

    @Test
    void testCreateUserNotFound() {
        long consentCount = consentRepository.count();
        Consent consent = Consent.builder()
                .source("web")
                .purpose(ConsentPurpose.BASIC)
                .user(User.builder().id(-1L).build())
                .build();

        assertThrows(NotFoundException.class, () -> consentService.create(consent));
        assertEquals(consentCount, consentRepository.count());
        assertNull(consent.getId());
    }
}
