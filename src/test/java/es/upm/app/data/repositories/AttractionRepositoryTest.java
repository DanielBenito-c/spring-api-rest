package es.upm.app.data.repositories;

import es.upm.app.data.model.Attraction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AttractionRepositoryTest {
    @Autowired
    private AttractionRepository attractionRepository;

    private Attraction persistAttraction(String name) {
        return attractionRepository.saveAndFlush(Attraction.builder()
                .name(name)
                .minHeightCm(100)
                .capacity(20)
                .build());
    }

    @Test
    void testSaveAndFindById() {
        Attraction saved = persistAttraction("Saved Attraction");

        Attraction found = attractionRepository.findById(saved.getId()).orElseThrow();

        assertAll(
                () -> assertNotNull(found.getId()),
                () -> assertEquals("Saved Attraction", found.getName()),
                () -> assertEquals(100, found.getMinHeightCm()),
                () -> assertEquals(20, found.getCapacity())
        );
    }

    @Test
    void testFindAttractionsById() {
        Attraction first = persistAttraction("Attraction 1");
        Attraction second = persistAttraction("Attraction 2");

        Optional<List<Attraction>> result = attractionRepository.findAttractionsById(
                List.of(first.getId(), second.getId())
        );

        assertTrue(result.isPresent());
        assertEquals(2, result.get().size());
        assertTrue(result.get().stream().anyMatch(attraction -> attraction.getId().equals(first.getId())));
        assertTrue(result.get().stream().anyMatch(attraction -> attraction.getId().equals(second.getId())));
    }

    @Test
    void testFindAttractionsByIdDeduplicatesIds() {
        Attraction first = persistAttraction("Attraction 1");
        Attraction second = persistAttraction("Attraction 2");

        Optional<List<Attraction>> result = attractionRepository.findAttractionsById(
                List.of(first.getId(), first.getId(), second.getId())
        );

        assertTrue(result.isPresent());
        assertEquals(2, result.get().size());
        assertEquals(2, result.get().stream().map(Attraction::getId).distinct().count());
    }

    @Test
    void testFindAttractionsByIdWithEmptyList() {
        Optional<List<Attraction>> result = attractionRepository.findAttractionsById(List.of());

        assertTrue(result.isPresent());
        assertTrue(result.get().isEmpty());
    }

    @Test
    void testFindAttractionsByIdWithNullElement() {
        Attraction attraction = persistAttraction("Attraction With Null Id");

        Optional<List<Attraction>> result = attractionRepository.findAttractionsById(
                Arrays.asList(attraction.getId(), null)
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void testFindAttractionsByIdWithMissingId() {
        Attraction attraction = persistAttraction("Attraction Missing Id");

        Optional<List<Attraction>> result = attractionRepository.findAttractionsById(
                List.of(attraction.getId(), -1L)
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void testFindAttractionsByIdWhenAllIdsAreMissing() {
        Optional<List<Attraction>> result = attractionRepository.findAttractionsById(List.of(-1L, -2L));

        assertTrue(result.isEmpty());
    }
}
