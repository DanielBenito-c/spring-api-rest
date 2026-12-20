package es.upm.app.resources;

import es.upm.app.data.model.Consent;
import es.upm.app.services.ConsentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ConsentResource.CONSENT)
public class ConsentResource {
    public static final String CONSENT = "/consents";
    private final ConsentService consentService;

    public ConsentResource(ConsentService consentService) {
        this.consentService = consentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Consent create(@Valid @RequestBody Consent consent) {
        return this.consentService.create(consent);
    }
}
