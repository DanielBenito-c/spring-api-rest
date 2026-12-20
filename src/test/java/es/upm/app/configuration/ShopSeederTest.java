package es.upm.app.configuration;

import es.upm.app.data.model.Attraction;
import es.upm.app.data.model.Consent;
import es.upm.app.data.model.Park;
import es.upm.app.data.model.Ticket;
import es.upm.app.data.model.User;
import es.upm.app.data.repositories.AttractionRepository;
import es.upm.app.data.repositories.ConsentRepository;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.TicketRepository;
import es.upm.app.data.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShopSeederTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private ConsentRepository consentRepository;
    @Mock
    private AttractionRepository attractionRepository;
    @Mock
    private ParkRepository parkRepository;
    @Mock
    private TicketRepository ticketRepository;

    @Test
    void constructorSeedsUsersAttractionsParkConsentsAndTickets() {
        when(this.userRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        when(this.attractionRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        when(this.parkRepository.save(any(Park.class))).thenAnswer(invocation -> invocation.getArgument(0));

        new ShopSeeder(this.userRepository, this.consentRepository, this.attractionRepository,
                this.parkRepository, this.ticketRepository);

        verify(this.userRepository).saveAll(anyList());
        verify(this.attractionRepository).saveAll(anyList());
        verify(this.parkRepository).save(any(Park.class));
        verify(this.consentRepository, times(6)).save(any(Consent.class));
        verify(this.ticketRepository).saveAll(anyList());
    }
}
