package es.upm.app.data.repositories;

import es.upm.app.data.model.Attraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AttractionRepository extends JpaRepository<Attraction, Long> {
    @Query("select attraction from Attraction attraction where attraction.id in :ids")
    List<Attraction> findAttractionsById(@Param("ids") List<Long> ids);
}
