package es.upm.app.services;

import es.upm.app.data.model.User;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.services.exceptions.ConflictException;
import es.upm.app.services.exceptions.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Stream;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User create(User user) {
        this.assertUniqueEmail(user.getEmail());
        user.onCreate();
        return this.userRepository.save(user);
    }

    public Stream<User> findAll() {
        return this.userRepository.findAll().stream();
    }

    public Stream<User> findUsersByName(String name) {
        return this.userRepository.findByName(name).stream();
    }

    public List<String> findUsersEmailByName(String name) {
        return this.userRepository.findEmailsByName(name);
    }

    private void assertUniqueEmail(String email) {
        if (email != null && this.userRepository.findByEmail(email).isPresent()) {
            throw new ConflictException("email already exists: " + email);
        }
    }

    public User readUser(Long id) {
        return this.userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("user not found with id: " + id));
    }

    public User findUserByEmail(String email) {
        return this.userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("user not found with email: " + email));
    }

    public void deleteUser(Long id) {
        this.readUser(id);
        this.userRepository.deleteById(id);
    }
}
