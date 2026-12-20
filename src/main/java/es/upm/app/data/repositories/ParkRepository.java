package es.upm.app.data.repositories;

import es.upm.app.data.model.Park;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ParkRepository extends JpaRepository<Park, Long> {
    @Override
    @EntityGraph(attributePaths = "zones")
    @Transactional(readOnly = true)
    List<Park> findAll();
}
