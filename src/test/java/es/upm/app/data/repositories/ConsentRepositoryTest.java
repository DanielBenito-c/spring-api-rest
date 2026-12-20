package es.upm.app.data.repositories;

import es.upm.app.data.model.Consent;
import es.upm.app.data.model.ConsentPurpose;
import es.upm.app.data.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ConsentRepositoryTest {
    @Autowired
    private ConsentRepository consentRepository;
    @Autowired
    private UserRepository userRepository;

    private User persistUser(String email) {
        return userRepository.saveAndFlush(User.builder()
                .name("consent-repository-user")
                .email(email)
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.MALE)
                .active(true)
                .build());
    }

    private Consent consent(User user, ConsentPurpose purpose) {
        return Consent.builder()
                .grantedAt(LocalDateTime.of(2025, 1, 1, 10, 0))
                .source("web")
                .purpose(purpose)
                .revokedAt(LocalDateTime.of(2025, 2, 1, 12, 0))
                .user(user)
                .build();
    }

    @Test
    void testSaveAndFindById() {
        User user = persistUser("consent-repository@upm.es");
        Consent saved = consentRepository.saveAndFlush(consent(user, ConsentPurpose.BASIC));

        Consent found = consentRepository.findById(saved.getId()).orElseThrow();

        assertAll(
                () -> assertNotNull(found.getId()),
                () -> assertEquals("web", found.getSource()),
                () -> assertEquals(ConsentPurpose.BASIC, found.getPurpose()),
                () -> assertEquals(LocalDateTime.of(2025, 1, 1, 10, 0), found.getGrantedAt()),
                () -> assertEquals(LocalDateTime.of(2025, 2, 1, 12, 0), found.getRevokedAt()),
                () -> assertEquals(user.getId(), found.getUser().getId())
        );
    }

    @Test
    void testFindByIdNotFound() {
        assertTrue(consentRepository.findById(-1L).isEmpty());
    }

    @Test
    void testSaveDuplicateConsentForSameUserThrows() {
        User user = persistUser("consent-duplicate@upm.es");
        consentRepository.saveAndFlush(consent(user, ConsentPurpose.BASIC));

        assertThrows(DataIntegrityViolationException.class,
                () -> consentRepository.saveAndFlush(consent(user, ConsentPurpose.MARKETING)));
    }
}
