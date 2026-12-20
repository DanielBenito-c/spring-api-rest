package es.upm.app.resources;

import es.upm.app.data.model.Park;
import es.upm.app.services.ParkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ParkResource.PARKS)
public class ParkResource {
    public static final String PARKS = "/parks";
    private final ParkService parkService;

    public ParkResource(ParkService parkService) {
        this.parkService = parkService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Park create(@Valid @RequestBody Park park) {
        return this.parkService.create(park);
    }

    @GetMapping
    public List<Park> findAll() {
        try (var parks = this.parkService.findAll()) {
            return parks.toList();
        }
    }
}
