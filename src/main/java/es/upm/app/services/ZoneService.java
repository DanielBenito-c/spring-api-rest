package es.upm.app.services;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Zone;
import es.upm.app.data.model.Attraction;
import es.upm.app.data.repositories.AttractionRepository;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.ZoneRepository;
import es.upm.app.services.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Stream;

@Service
public class ZoneService {
    private final ZoneRepository zoneRepository;
    private final ParkRepository parkRepository;
    private final AttractionRepository attractionRepository;

    public ZoneService(ZoneRepository zoneRepository, ParkRepository parkRepository, AttractionRepository attractionRepository) {
        this.zoneRepository = zoneRepository;
        this.parkRepository = parkRepository;
        this.attractionRepository = attractionRepository;
    }

    @Transactional
    public Zone create(Long parkId, Zone zone, List<Long> attractionIds) {
        Park park = parkRepository.findById(parkId)
                .orElseThrow(() ->
                        new NotFoundException("park not found with id: " + parkId)
                );
        List<Long> ids = attractionIds == null
                ? List.of()
                : attractionIds.stream().distinct().toList();
        if (ids.contains(null)) {
            throw new NotFoundException("attractions not found with ids: " + attractionIds);
        }
        List<Attraction> attractions = ids.isEmpty()
                ? List.of()
                : attractionRepository.findAttractionsById(ids);
        if (attractions.size() != ids.size()) {
            throw new NotFoundException("attractions not found with ids: " + attractionIds);
        }
        Zone newZone = park.addZone(zone.getName(), zone.getTheme());
        attractions.forEach(newZone::addAttraction);

        this.parkRepository.save(park);
        return park.getZones().getLast();
    }

    public Stream<Zone> findAll() {
        return this.zoneRepository.findAll().stream();
    }
}
