package es.upm.app.resources;

import es.upm.app.data.model.User;
import es.upm.app.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(UserResource.USERS)
public class UserResource {
    public static final String USERS = "/users";
    private final UserService userService;

    public UserResource(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User create(@Valid @RequestBody User user) {
        return this.userService.create(user);
    }

    @GetMapping
    public List<User> findAll() {
        try (var users = this.userService.findAll()) {
            return users.toList();
        }
    }

    @GetMapping("/by-email")
    public User findUserByEmail(@RequestParam String email) {
        return this.userService.findUserByEmail(email);
    }

    @GetMapping("/by-name")
    public List<User> findUsersByName(@RequestParam String name) {
        try (var users = this.userService.findUsersByName(name)) {
            return users.toList();
        }
    }

    @GetMapping("/emails-by-name")
    public List<String> findUsersEmailByName(@RequestParam String name) {
        return this.userService.findUsersEmailByName(name);
    }

    @GetMapping("/readUser/{id}")
    public User readUser(@PathVariable Long id) {
        return this.userService.readUser(id);
    }

    @DeleteMapping("/deleteUser/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        this.userService.deleteUser(id);
    }

}
