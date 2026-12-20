package es.upm.app.services;

import es.upm.app.data.model.Attraction;
import es.upm.app.data.repositories.AttractionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AttractionServiceTest {
    @Autowired
    private AttractionService attractionService;
    @Autowired
    private AttractionRepository attractionRepository;

    @Test
    void testCreate() {
        Attraction created = attractionService.create(Attraction.builder()
                .name("Attraction Service")
                .minHeightCm(120)
                .capacity(24)
                .build());

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals("Attraction Service", created.getName()),
                () -> assertEquals(120, created.getMinHeightCm()),
                () -> assertEquals(24, created.getCapacity()),
                () -> assertTrue(attractionRepository.findById(created.getId()).isPresent())
        );
    }

    @Test
    void testCreateWithoutMinHeight() {
        Attraction created = attractionService.create(Attraction.builder()
                .name("Attraction Without Min Height")
                .capacity(10)
                .build());

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertNull(created.getMinHeightCm()),
                () -> assertEquals(10, created.getCapacity()),
                () -> assertTrue(attractionRepository.findById(created.getId()).isPresent())
        );
    }

    @Test
    void testFindAll() {
        Attraction created = attractionService.create(Attraction.builder()
                .name("Attraction Find All")
                .minHeightCm(100)
                .capacity(20)
                .build());

        assertTrue(attractionService.findAll().anyMatch(attraction -> attraction.getId().equals(created.getId())));
    }
}
