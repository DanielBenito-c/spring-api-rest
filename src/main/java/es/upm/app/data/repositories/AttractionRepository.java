package es.upm.app.data.repositories;

import es.upm.app.data.model.Attraction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttractionRepository extends JpaRepository<Attraction, Long> {
    default Optional<List<Attraction>> findAttractionsById(List<Long> attractionIds) {
        List<Long> ids = attractionIds == null
                ? List.of()
                : attractionIds.stream().distinct().toList();

        if (ids.contains(null)) {
            return Optional.empty();
        }

        List<Attraction> attractions = findAllById(ids);

        if (attractions.size() != ids.size()) {
            return Optional.empty();
        }

        return Optional.of(attractions);
    }
}
