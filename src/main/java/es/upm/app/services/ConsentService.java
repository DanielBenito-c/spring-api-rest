package es.upm.app.services;

import es.upm.app.data.model.Consent;
import es.upm.app.data.model.User;
import es.upm.app.data.repositories.ConsentRepository;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.services.exceptions.BadRequestException;
import es.upm.app.services.exceptions.NotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ConsentService {
    private final ConsentRepository consentRepository;
    private final UserRepository userRepository;

    public ConsentService(ConsentRepository consentRepository, UserRepository userRepository) {
        this.consentRepository = consentRepository;
        this.userRepository = userRepository;
    }

    public Consent create(Consent consent) {
        if (consent.getUser() == null || consent.getUser().getId() == null) {
            throw new BadRequestException("user id is required");
        }
        Long userId = consent.getUser().getId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("user not found with id: " + userId));
        consent.setUser(user);
        consent.onCreate();
        return this.consentRepository.save(consent);
    }
}
