package es.upm.app.resources;

import es.upm.app.data.model.Zone;
import es.upm.app.services.ZoneService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Validated
@RequestMapping(ZoneResource.ZONES)
public class ZoneResource {
    public static final String ZONES = "/zones";
    private final ZoneService zoneService;

    public ZoneResource(ZoneService zoneService) {
        this.zoneService = zoneService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Zone create(@RequestParam Long parkId,
                       @RequestParam(required = false) List<Long> attractionIds,
                       @RequestParam @NotBlank String name,
                       @RequestParam @NotBlank String theme) {
        Zone zone = Zone.builder().name(name).theme(theme).build();
        return this.zoneService.create(parkId, zone, attractionIds);
    }
}
