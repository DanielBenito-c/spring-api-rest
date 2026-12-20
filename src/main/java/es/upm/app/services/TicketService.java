package es.upm.app.services;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Ticket;
import es.upm.app.data.model.User;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.TicketRepository;
import es.upm.app.data.repositories.UserRepository;
import es.upm.app.services.exceptions.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Stream;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final ParkRepository parkRepository;

    public TicketService(TicketRepository ticketRepository,
                         UserRepository userRepository,
                         ParkRepository parkRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.parkRepository = parkRepository;
    }

    public Ticket create(Ticket ticket) {
        Long userId = ticket.getUser().getId();
        User user = this.userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("user not found with id: " + userId));
        Long parkId = ticket.getPark().getId();
        Park park = this.parkRepository.findById(parkId)
                .orElseThrow(() -> new NotFoundException("park not found with id: " + parkId));
        ticket.setUser(user);
        ticket.setPark(park);
        ticket.onCreate();
        return this.ticketRepository.save(ticket);
    }

    public Stream<Ticket> findAll() {
        return this.ticketRepository.findAll().stream();
    }

    public Stream<Ticket> findByUserNameAndParkNameAndType(String userName, String parkName, Ticket.TicketType type) {
        return this.ticketRepository.findByUserNameAndParkNameAndType(userName, parkName, type).stream();
    }
}
