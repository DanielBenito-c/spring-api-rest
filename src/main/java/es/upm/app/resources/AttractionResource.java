package es.upm.app.resources;

import es.upm.app.data.model.Attraction;
import es.upm.app.services.AttractionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(AttractionResource.ATTRACTIONS)
public class AttractionResource {
    public static final String ATTRACTIONS = "/attractions";
    private final AttractionService attractionService;

    public AttractionResource(AttractionService attractionService) {
        this.attractionService = attractionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Attraction create(@Valid @RequestBody Attraction attraction) {
        return this.attractionService.create(attraction);
    }

    @GetMapping
    public List<Attraction> findAll() {
        try (var attractions = this.attractionService.findAll()) {
            return attractions.toList();
        }
    }
}
