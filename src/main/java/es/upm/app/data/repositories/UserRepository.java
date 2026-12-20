package es.upm.app.data.repositories;

import es.upm.app.data.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByName(String name);

    @Query("select user.email from User user where user.name = :name")
    List<String> findEmailsByName(@Param("name") String name);
}
