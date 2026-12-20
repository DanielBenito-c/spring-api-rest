package es.upm.app.data.repositories;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Zone;
import org.junit.jupiter.api.Test;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ParkRepositoryTest {
    @Autowired
    private ParkRepository parkRepository;
    @Autowired
    private ZoneRepository zoneRepository;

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

    @Test
    void testSaveAndFindById() {
        Park saved = parkRepository.saveAndFlush(park("Park Repository"));
        Park found = parkRepository.findById(saved.getId()).orElseThrow();
        Zone zone = found.getZones().getFirst();

        assertAll(
                () -> assertNotNull(found.getId()),
                () -> assertEquals("Park Repository", found.getName()),
                () -> assertEquals("Address", found.getAddress()),
                () -> assertEquals(LocalTime.of(9, 0), found.getOpeningTime()),
                () -> assertEquals(LocalTime.of(21, 0), found.getClosingTime()),
                () -> assertEquals(1, found.getZones().size()),
                () -> assertEquals("Zone", zone.getName()),
                () -> assertEquals("Theme", zone.getTheme()),
                () -> assertNotNull(zone.getId()),
                () -> assertTrue(zoneRepository.findById(zone.getId()).isPresent())
        );
    }

    @Test
    void testFindByIdNotFound() {
        assertTrue(parkRepository.findById(-1L).isEmpty());
    }

    @Test
    void testFindAllLoadsZones() {
        Park saved = parkRepository.saveAndFlush(park("Park Find All Entity Graph"));

        Park found = parkRepository.findAll().stream()
                .filter(candidate -> candidate.getId().equals(saved.getId()))
                .findFirst()
                .orElseThrow();

        assertTrue(Hibernate.isInitialized(found.getZones()));
        assertEquals("Zone", found.getZones().getFirst().getName());
    }

    @Test
    void testSaveCascadesMultipleZones() {
        Park park = park("Park Multiple Zones");
        park.addZone("Second Zone", "Second Theme");

        Park saved = parkRepository.saveAndFlush(park);

        assertAll(
                () -> assertEquals(2, saved.getZones().size()),
                () -> saved.getZones().forEach(zone -> {
                    assertNotNull(zone.getId());
                    assertTrue(zoneRepository.findById(zone.getId()).isPresent());
                })
        );
    }

    @Test
    void testOrphanRemovalDeletesRemovedZone() {
        Park park = park("Park Orphan Removal");
        park.addZone("Second Zone", "Second Theme");
        park = parkRepository.saveAndFlush(park);
        Long removedZoneId = park.getZones().getFirst().getId();
        Long remainingZoneId = park.getZones().get(1).getId();

        park.getZones().removeFirst();
        parkRepository.saveAndFlush(park);

        assertTrue(zoneRepository.findById(removedZoneId).isEmpty());
        assertTrue(zoneRepository.findById(remainingZoneId).isPresent());
    }

    @Test
    void testDeleteParkCascadesZones() {
        Park saved = parkRepository.saveAndFlush(park("Park Delete Cascade"));
        Long zoneId = saved.getZones().getFirst().getId();

        parkRepository.deleteById(saved.getId());
        parkRepository.flush();

        assertTrue(parkRepository.findById(saved.getId()).isEmpty());
        assertTrue(zoneRepository.findById(zoneId).isEmpty());
    }
}
