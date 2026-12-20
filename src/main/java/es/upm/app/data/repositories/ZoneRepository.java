package es.upm.app.data.repositories;

import es.upm.app.data.model.Zone;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ZoneRepository extends JpaRepository<Zone, Long> {
    @Override
    @EntityGraph(attributePaths = "attractions")
    @Transactional(readOnly = true)
    List<Zone> findAll();
}
