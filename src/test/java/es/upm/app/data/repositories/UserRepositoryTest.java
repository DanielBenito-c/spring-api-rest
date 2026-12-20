package es.upm.app.data.repositories;

import es.upm.app.data.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    void testFindByEmail() {
        Optional<User> dbUser = userRepository.findByEmail("user2@upm.es");
        assertTrue(dbUser.isPresent());
        assertEquals("user2", dbUser.get().getName());
        assertEquals("user2@upm.es", dbUser.get().getEmail());
    }

    @Test
    void testFindByEmailNotFound() {
        assertFalse(userRepository.findByEmail("missing-user@upm.es").isPresent());
    }

    @Test
    void testFindByName() {
        List<User> users = userRepository.findByName("user2");

        assertEquals(1, users.size());
        assertEquals("user2@upm.es", users.getFirst().getEmail());
    }

    @Test
    void testFindByNameNotFound() {
        assertTrue(userRepository.findByName("missing-user-name").isEmpty());
    }

    @Test
    void testFindEmailsByName() {
        assertEquals(List.of("user2@upm.es"), userRepository.findEmailsByName("user2"));
    }

    @Test
    void testFindEmailsByNameNotFound() {
        assertTrue(userRepository.findEmailsByName("missing-user-name").isEmpty());
    }

}
