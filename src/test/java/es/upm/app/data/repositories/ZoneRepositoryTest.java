package es.upm.app.data.repositories;

import es.upm.app.data.model.Attraction;
import es.upm.app.data.model.Park;
import es.upm.app.data.model.Zone;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ZoneRepositoryTest {
    @Autowired
    private ZoneRepository zoneRepository;
    @Autowired
    private ParkRepository parkRepository;
    @Autowired
    private AttractionRepository attractionRepository;

    private Park park(String name) {
        return Park.builder()
                .name(name)
                .address("Address")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(21, 0))
                .zoneName("Zone")
                .zoneTheme("Theme")
                .build();
    }

    private Attraction attraction(String name) {
        return Attraction.builder()
                .name(name)
                .minHeightCm(100)
                .capacity(20)
                .build();
    }

    @Test
    void testSaveAndFindById() {
        Park park = parkRepository.saveAndFlush(park("Zone Repository Park"));
        Zone saved = park.getZones().getFirst();

        Zone found = zoneRepository.findById(saved.getId()).orElseThrow();

        assertAll(
                () -> assertNotNull(found.getId()),
                () -> assertEquals("Zone", found.getName()),
                () -> assertEquals("Theme", found.getTheme()),
                () -> assertTrue(found.getAttractions().isEmpty())
        );
    }

    @Test
    void testFindByIdNotFound() {
        assertTrue(zoneRepository.findById(-1L).isEmpty());
    }

    @Test
    void testFindAllContainsZone() {
        Park park = parkRepository.saveAndFlush(park("Zone Repository Find All"));
        Zone saved = park.getZones().getFirst();

        Zone found = zoneRepository.findAll().stream()
                .filter(zone -> zone.getId().equals(saved.getId()))
                .findFirst()
                .orElseThrow();

        assertTrue(Hibernate.isInitialized(found.getAttractions()));
        assertTrue(found.getAttractions().isEmpty());
    }

    @Test
    void testFindAllLoadsAttractions() {
        Attraction attraction = attractionRepository.saveAndFlush(attraction("Zone Find All Attraction"));
        Park park = park("Zone Find All With Attraction");
        park.getZones().getFirst().addAttraction(attraction);
        Park savedPark = parkRepository.saveAndFlush(park);
        Long zoneId = savedPark.getZones().getFirst().getId();

        Zone found = zoneRepository.findAll().stream()
                .filter(zone -> zone.getId().equals(zoneId))
                .findFirst()
                .orElseThrow();

        assertTrue(Hibernate.isInitialized(found.getAttractions()));
        assertEquals(List.of(attraction.getId()), found.getAttractions().stream()
                .map(Attraction::getId)
                .toList());
    }

    @Test
    void testSaveZoneWithAttractions() {
        List<Attraction> attractions = attractionRepository.saveAllAndFlush(List.of(
                attraction("Attraction 1"),
                attraction("Attraction 2")
        ));
        Park park = park("Zone Repository With Attractions");
        Zone zone = park.getZones().getFirst();
        attractions.forEach(zone::addAttraction);

        Park savedPark = parkRepository.saveAndFlush(park);
        Zone savedZone = savedPark.getZones().getFirst();

        Zone found = zoneRepository.findById(savedZone.getId()).orElseThrow();

        assertAll(
                () -> assertEquals(2, found.getAttractions().size()),
                () -> assertTrue(found.getAttractions().stream()
                        .anyMatch(attraction -> attraction.getId().equals(attractions.get(0).getId()))),
                () -> assertTrue(found.getAttractions().stream()
                        .anyMatch(attraction -> attraction.getId().equals(attractions.get(1).getId())))
        );
    }

    @Test
    void testSaveMultipleZonesForSamePark() {
        Park park = park("Zone Repository Multiple Zones");
        park.addZone("Second Zone", "Second Theme");

        Park savedPark = parkRepository.saveAndFlush(park);

        assertAll(
                () -> assertEquals(2, savedPark.getZones().size()),
                () -> assertTrue(zoneRepository.findById(savedPark.getZones().get(0).getId()).isPresent()),
                () -> assertTrue(zoneRepository.findById(savedPark.getZones().get(1).getId()).isPresent())
        );
    }
}
