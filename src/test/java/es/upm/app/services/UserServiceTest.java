package es.upm.app.services;

import es.upm.app.data.model.User;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.services.exceptions.ConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceTest {
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;

    @Test
    void testCreate() {
        this.userService.create(User.builder().name("name").email("name@upm.es").age(25).active(true).build());
        assertTrue(userRepository.findByEmail("name@upm.es").isPresent());
    }

    @Test
    void testCreateDuplicateEmailException() {
        User user = User.builder().name("another-user").email("user1@upm.es").build();
        assertThrows(ConflictException.class, () -> this.userService.create(user));
    }

    @Test
    void testCreateDuplicateNameWithDifferentEmail() {
        User user = User.builder().name("user1").email("another-user@upm.es").build();
        assertThrows(DataIntegrityViolationException.class, () -> {
            this.userService.create(user);
            this.userRepository.flush();
        });
    }

    @Test
    void testCreateWithoutEmail() {
        User user = this.userService.create(User.builder().name("without-email").build());
        assertTrue(userRepository.findById(user.getId()).isPresent());
        assertTrue(user.getActive());
    }

    @Test
    void testFindAll() {
        assertTrue(this.userService.findAll().toList().size() >= 4);
    }

}
