package es.upm.app.services;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Zone;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.ZoneRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ParkServiceTest {
    @Autowired
    private ParkService parkService;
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
    void testCreate() {
        Park created = parkService.create(park("Park Service"));
        Zone zone = created.getZones().getFirst();

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals("Park Service", created.getName()),
                () -> assertEquals("Address", created.getAddress()),
                () -> assertEquals(LocalTime.of(9, 0), created.getOpeningTime()),
                () -> assertEquals(LocalTime.of(21, 0), created.getClosingTime()),
                () -> assertEquals(1, created.getZones().size()),
                () -> assertNotNull(zone.getId()),
                () -> assertTrue(parkRepository.findById(created.getId()).isPresent()),
                () -> assertTrue(zoneRepository.findById(zone.getId()).isPresent())
        );
    }

    @Test
    void testCreateWithMultipleZones() {
        Park park = park("Park Service Multiple Zones");
        park.addZone("Second Zone", "Second Theme");

        Park created = parkService.create(park);

        assertAll(
                () -> assertEquals(2, created.getZones().size()),
                () -> created.getZones().forEach(zone -> assertTrue(zoneRepository.findById(zone.getId()).isPresent()))
        );
    }

    @Test
    void testFindAll() {
        Park created = parkService.create(park("Park Service Find All"));

        assertTrue(parkService.findAll().anyMatch(p -> p.getId().equals(created.getId())));
    }
}
