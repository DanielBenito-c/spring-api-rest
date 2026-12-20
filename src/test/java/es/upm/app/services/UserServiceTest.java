package es.upm.app.services;

import es.upm.app.data.model.User;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.services.exceptions.ConflictException;
import es.upm.app.services.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

    private static User.UserBuilder validUser() {
        return User.builder()
                .name("name")
                .email("name@upm.es")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .gender(User.Gender.MALE);
    }

    @Test
    void testCreate() {
        User created = this.userService.create(validUser().active(true).build());
        assertNotNull(created.getId());
        assertTrue(userRepository.findByEmail("name@upm.es").isPresent());
    }

    @Test
    void testCreateDefaultsActiveToTrue() {
        User created = this.userService.create(validUser().email("default-active@upm.es").build());
        assertTrue(created.getActive());
        assertTrue(userRepository.findById(created.getId()).orElseThrow().getActive());
    }

    @Test
    void testCreatePreservesInactive() {
        User created = this.userService.create(validUser()
                .email("inactive@upm.es")
                .active(false)
                .build());
        assertFalse(created.getActive());
        assertFalse(userRepository.findById(created.getId()).orElseThrow().getActive());
    }

    @Test
    void testCreateDuplicateEmailException() {
        User user = validUser().email("user1@upm.es").build();
        assertThrows(ConflictException.class, () -> this.userService.create(user));
    }

    @Test
    void testCreateDuplicateNameWithDifferentEmail() {
        User created = this.userService.create(validUser()
                .name("user1")
                .email("another-user@upm.es")
                .build());
        assertTrue(userRepository.findById(created.getId()).isPresent());
    }

    @Test
    void testFindAll() {
        assertTrue(this.userService.findAll().toList().size() >= 4);
    }

    @Test
    void testFindUsersByName() {
        User first = this.userService.create(validUser()
                .name("same-name")
                .email("same-name-first@upm.es")
                .build());
        User second = this.userService.create(validUser()
                .name("same-name")
                .email("same-name-second@upm.es")
                .build());

        var users = this.userService.findUsersByName("same-name").toList();

        assertEquals(2, users.size());
        assertTrue(users.stream().anyMatch(user -> user.getId().equals(first.getId())));
        assertTrue(users.stream().anyMatch(user -> user.getId().equals(second.getId())));
    }

    @Test
    void testFindUsersByNameReturnsEmptyWhenNoMatch() {
        assertTrue(this.userService.findUsersByName("missing-user-name").toList().isEmpty());
    }

    @Test
    void testFindUsersEmailByName() {
        this.userService.create(validUser()
                .name("email-search-name")
                .email("email-search@upm.es")
                .build());

        assertEquals(java.util.List.of("email-search@upm.es"),
                this.userService.findUsersEmailByName("email-search-name"));
    }

    @Test
    void testFindUsersEmailByNameReturnsEmptyWhenNoMatch() {
        assertTrue(this.userService.findUsersEmailByName("missing-user-name").isEmpty());
    }

    @Test
    void testReadUser() {
        User created = this.userService.create(validUser().email("read-user@upm.es").build());
        User read = this.userService.readUser(created.getId());
        assertEquals(created.getId(), read.getId());
        assertEquals("read-user@upm.es", read.getEmail());
    }

    @Test
    void testReadUserNotFound() {
        assertThrows(NotFoundException.class, () -> this.userService.readUser(-1L));
    }

    @Test
    void testFindUserByEmail() {
        User created = this.userService.create(validUser()
                .email("find-user-by-email@upm.es")
                .build());

        User found = this.userService.findUserByEmail("find-user-by-email@upm.es");

        assertEquals(created.getId(), found.getId());
    }

    @Test
    void testFindUserByEmailNotFound() {
        assertThrows(NotFoundException.class,
                () -> this.userService.findUserByEmail("missing-user@upm.es"));
    }

    @Test
    void testDeleteUser() {
        User created = this.userService.create(validUser().email("delete-user@upm.es").build());
        assertTrue(userRepository.findById(created.getId()).isPresent());

        this.userService.deleteUser(created.getId());
        assertTrue(userRepository.findById(created.getId()).isEmpty());
        assertThrows(NotFoundException.class, () -> this.userService.readUser(created.getId()));
    }

    @Test
    void testDeleteUserNotFound() {
        assertThrows(NotFoundException.class, () -> this.userService.deleteUser(-1L));
    }

}
