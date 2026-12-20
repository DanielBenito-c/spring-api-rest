package es.upm.app.services;

import es.upm.app.data.model.Park;
import es.upm.app.data.repositories.ParkRepository;
import org.springframework.stereotype.Service;

import java.util.stream.Stream;

@Service
public class ParkService {
    private final ParkRepository parkRepository;

    public ParkService(ParkRepository parkRepository) {
        this.parkRepository = parkRepository;
    }

    public Park create(Park park) {
        return this.parkRepository.save(park);
    }

    public Stream<Park> findAll() {
        return this.parkRepository.findAll().stream();
    }
}
