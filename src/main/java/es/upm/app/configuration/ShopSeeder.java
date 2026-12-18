package es.upm.app.configuration;

import es.upm.app.data.model.User;
import es.upm.app.data.model.Consent;
import es.upm.app.data.model.ConsentPurpose;
import es.upm.app.data.repositories.ConsentRepository;
import es.upm.app.data.repositories.UserRepository;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Arrays;

@Repository
public class ShopSeeder {
    private final UserRepository userRepository;
    private final ConsentRepository consentRepository;


    @Autowired
    public ShopSeeder(UserRepository userRepository, ConsentRepository consentRepository) {
        this.userRepository = userRepository;
        this.consentRepository = consentRepository;
        this.seed();
    }

    public void seed() {
        LogManager.getLogger(this.getClass()).info(() -> ">>>>>>>>>> Seed Data Base!!!");
        User[] users = {
                User.builder().name("user1").email("user1@upm.es").age(20).active(true).build(),
                User.builder().name("user2").email("user2@upm.es").age(25).active(true).build(),
                User.builder().name("user3").email("user3@upm.es").age(30).active(true).build(),
                User.builder().name("user4").email("user4@upm.es").age(35).active(false).build(),
                User.builder().name("admin").email("admin@upm.es").age(40).active(true).build(),
                User.builder().name("management").email("management@upm.es").age(45).active(true).build()
        };
        Arrays.stream(users).forEach(User::onCreate);
        this.userRepository.saveAll(Arrays.asList(users)).forEach(user -> {
            Consent consent = Consent.builder().source("seed").purpose(ConsentPurpose.BASIC).user(user).build();
            consent.onCreate();
            this.consentRepository.save(consent);
        });
    }
}
