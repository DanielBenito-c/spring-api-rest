package es.upm.app.resources;

import es.upm.app.data.model.Zone;
import es.upm.app.services.ZoneService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parks/{parkId}/zones")
public class ZoneResource {
    private final ZoneService zoneService;

    public ZoneResource(ZoneService zoneService) {
        this.zoneService = zoneService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Zone create(@PathVariable Long parkId,
                       @Valid @RequestBody Zone zone,
                       @RequestParam(required = false) List<Long> attractionIds ) {
        return this.zoneService.create(parkId, zone,attractionIds);
    }
}
