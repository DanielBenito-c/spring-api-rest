package es.upm.app.services;

import es.upm.app.data.model.Attraction;
import es.upm.app.data.model.Park;
import es.upm.app.data.model.Zone;
import es.upm.app.data.repositories.AttractionRepository;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.ZoneRepository;
import es.upm.app.services.exceptions.NotFoundException;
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
class ZoneServiceTest {
    @Autowired
    private ZoneService zoneService;
    @Autowired
    private ZoneRepository zoneRepository;
    @Autowired
    private ParkRepository parkRepository;
    @Autowired
    private AttractionRepository attractionRepository;

    private Park persistPark(String name) {
        return parkRepository.saveAndFlush(Park.builder()
                .name(name)
                .address("Address")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(21, 0))
                .zoneName("Initial Zone")
                .zoneTheme("Initial Theme")
                .build());
    }

    private Attraction persistAttraction(String name) {
        return attractionRepository.saveAndFlush(Attraction.builder()
                .name(name)
                .minHeightCm(100)
                .capacity(20)
                .build());
    }

    private Zone zone(String name, String theme) {
        return Zone.builder()
                .name(name)
                .theme(theme)
                .build();
    }

    private Zone persistedZone(Park park, String name) {
        return parkRepository.findById(park.getId()).orElseThrow().getZones().stream()
                .filter(zone -> zone.getName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void testCreate() {
        Park park = persistPark("Zone Service Park");
        Attraction first = persistAttraction("Attraction 1");
        Attraction second = persistAttraction("Attraction 2");

        Zone created = zoneService.create(
                park.getId(),
                zone("New Zone", "New Theme"),
                List.of(first.getId(), second.getId())
        );
        Zone persisted = persistedZone(park, "New Zone");

        assertAll(
                () -> assertNotNull(persisted.getId()),
                () -> assertEquals("New Zone", created.getName()),
                () -> assertEquals("New Theme", created.getTheme()),
                () -> assertEquals(2, created.getAttractions().size()),
                () -> assertEquals(2, persisted.getAttractions().size()),
                () -> assertEquals(2, parkRepository.findById(park.getId()).orElseThrow().getZones().size()),
                () -> assertTrue(zoneRepository.findById(persisted.getId()).isPresent()),
                () -> assertTrue(created.getAttractions().stream()
                        .anyMatch(attraction -> attraction.getId().equals(first.getId()))),
                () -> assertTrue(created.getAttractions().stream()
                        .anyMatch(attraction -> attraction.getId().equals(second.getId())))
        );
    }

    @Test
    void testCreateWithoutAttractions() {
        Park park = persistPark("Zone Service No Attractions");

        Zone created = zoneService.create(
                park.getId(),
                zone("Empty Zone", "Empty Theme"),
                List.of()
        );
        Zone persisted = persistedZone(park, "Empty Zone");

        assertAll(
                () -> assertNotNull(persisted.getId()),
                () -> assertTrue(created.getAttractions().isEmpty()),
                () -> assertTrue(persisted.getAttractions().isEmpty()),
                () -> assertTrue(zoneRepository.findById(persisted.getId()).isPresent()),
                () -> assertEquals(2, parkRepository.findById(park.getId()).orElseThrow().getZones().size())
        );
    }

    @Test
    void testCreateDeduplicatesAttractionIds() {
        Park park = persistPark("Zone Service Duplicate Attractions");
        Attraction first = persistAttraction("Attraction 1");
        Attraction second = persistAttraction("Attraction 2");

        Zone created = zoneService.create(
                park.getId(),
                zone("Duplicates Zone", "Theme"),
                List.of(first.getId(), first.getId(), second.getId())
        );
        Zone persisted = persistedZone(park, "Duplicates Zone");

        assertAll(
                () -> assertNotNull(persisted.getId()),
                () -> assertEquals(2, created.getAttractions().size()),
                () -> assertEquals(2, persisted.getAttractions().size()),
                () -> assertTrue(created.getAttractions().stream()
                        .anyMatch(attraction -> attraction.getId().equals(first.getId()))),
                () -> assertTrue(created.getAttractions().stream()
                        .anyMatch(attraction -> attraction.getId().equals(second.getId())))
        );
    }

    @Test
    void testCreateParkNotFound() {
        long zoneCount = zoneRepository.count();
        Zone zone = zone("Orphan Zone", "Theme");

        assertThrows(NotFoundException.class, () -> zoneService.create(-1L, zone, List.of()));
        assertEquals(zoneCount, zoneRepository.count());
        assertNull(zone.getId());
    }

    @Test
    void testCreateAttractionNotFound() {
        Park park = persistPark("Zone Service Missing Attraction");
        long zoneCount = zoneRepository.count();
        int parkZoneCount = park.getZones().size();

        assertThrows(NotFoundException.class, () -> zoneService.create(
                park.getId(),
                zone("Invalid Zone", "Theme"),
                List.of(-1L)
        ));
        assertEquals(zoneCount, zoneRepository.count());
        assertEquals(parkZoneCount, parkRepository.findById(park.getId()).orElseThrow().getZones().size());
    }

    @Test
    void testFindAll() {
        Park park = persistPark("Zone Service Find All");
        zoneService.create(
                park.getId(),
                zone("Find All Zone", "Theme"),
                List.of()
        );
        Zone persisted = persistedZone(park, "Find All Zone");

        assertTrue(zoneService.findAll().anyMatch(zone -> zone.getId().equals(persisted.getId())));
    }
}
