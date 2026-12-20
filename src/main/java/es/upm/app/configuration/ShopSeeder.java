package es.upm.app.configuration;

import es.upm.app.data.model.*;
import es.upm.app.data.repositories.AttractionRepository;
import es.upm.app.data.repositories.ConsentRepository;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.TicketRepository;
import es.upm.app.data.repositories.UserRepository;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

@Repository
public class ShopSeeder {
    private final UserRepository userRepository;
    private final ConsentRepository consentRepository;
    private final AttractionRepository attractionRepository;
    private final ParkRepository parkRepository;
    private final TicketRepository ticketRepository;

    @Autowired
    public ShopSeeder(UserRepository userRepository,
                      ConsentRepository consentRepository,
                      AttractionRepository attractionRepository,
                      ParkRepository parkRepository,
                      TicketRepository ticketRepository) {
        this.userRepository = userRepository;
        this.consentRepository = consentRepository;
        this.attractionRepository = attractionRepository;
        this.parkRepository = parkRepository;
        this.ticketRepository = ticketRepository;
        this.seed();
    }

    public void seed() {
        LogManager.getLogger(this.getClass()).info(() -> ">>>>>>>>>> Seed Data Base!!!");

        List<User> users = Arrays.asList(
                User.builder().name("user1").email("user1@upm.es").dateOfBirth(LocalDate.of(1990, 3, 3)).gender(User.Gender.MALE).active(true).build(),
                User.builder().name("user2").email("user2@upm.es").dateOfBirth(LocalDate.of(2000, 5, 14)).gender(User.Gender.FEMALE).active(true).build(),
                User.builder().name("user3").email("user3@upm.es").dateOfBirth(LocalDate.of(2007, 3, 6)).gender(User.Gender.NON_BINARY).active(true).build(),
                User.builder().name("user4").email("user4@upm.es").dateOfBirth(LocalDate.of(1968, 6, 20)).gender(User.Gender.OTHER).active(false).build(),
                User.builder().name("admin").email("admin@upm.es").dateOfBirth(LocalDate.of(1957, 6, 21)).gender(User.Gender.PREFER_NOT_TO_SAY).active(true).build(),
                User.builder().name("management").email("management@upm.es").dateOfBirth(LocalDate.of(2010, 10, 9)).gender(User.Gender.MALE).active(true).build()
        );
        users.forEach(User::onCreate);
        users = userRepository.saveAll(users);

        List<Attraction> attractions = attractionRepository.saveAll(List.of(
                Attraction.builder().name("Montaña Rusa").minHeightCm(120).capacity(24).build(),
                Attraction.builder().name("Noria").minHeightCm(0).capacity(40).build(),
                Attraction.builder().name("Río Rápido").minHeightCm(100).capacity(16).build()
        ));

        Park park = Park.builder()
                .name("Parque UPM")
                .address("Campus de Montegancedo, Madrid")
                .openingTime(LocalTime.of(10, 0))
                .closingTime(LocalTime.of(20, 0))
                .zoneName("Aventura")
                .zoneTheme("Exploración")
                .build();
        Zone adventure = park.getZones().get(0);
        adventure.addAttraction(attractions.get(0));
        adventure.addAttraction(attractions.get(2));

        Zone family = park.addZone("Familiar", "Diversión para todos");
        family.addAttraction(attractions.get(1));

        park = parkRepository.save(park);

        for (User user : users) {
            Consent consent = Consent.builder().source("seed").purpose(ConsentPurpose.BASIC).user(user).build();
            consent.onCreate();
            consentRepository.save(consent);
        }

        List<Ticket> tickets = List.of(
                ticket(users.get(0), park, Ticket.TicketType.STANDARD, "29.90", LocalDate.now().plusDays(1)),
                ticket(users.get(1), park, Ticket.TicketType.FAST_PASS, "49.90", LocalDate.now().plusDays(2))
        );
        ticketRepository.saveAll(tickets);
    }

    private Ticket ticket(User user, Park park, Ticket.TicketType type, String price, LocalDate validDate) {
        Ticket ticket = Ticket.builder()
                .user(user)
                .park(park)
                .type(type)
                .price(new BigDecimal(price))
                .validDate(validDate)
                .build();
        ticket.onCreate();
        return ticket;
    }
}
