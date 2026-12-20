package es.upm.app.resources;

import es.upm.app.data.model.Ticket;
import es.upm.app.services.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
@RequestMapping(TicketResource.TICKETS)
public class TicketResource {
    public static final String TICKETS = "/tickets";
    private final TicketService ticketService;

    public TicketResource(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ticket create(@Valid @RequestBody Ticket ticket) {
        return ticketService.create(ticket);
    }

    @GetMapping
    public List<Ticket> findAll() {
        try (var tickets = this.ticketService.findAll()) {
            return tickets.toList();
        }
    }

    @GetMapping("/by-user-park-type")
    public List<Ticket> findTicketByUserNameParkNameType(@RequestParam String userName,
                                                         @RequestParam String parkName,
                                                         @RequestParam Ticket.TicketType type) {
        try (var tickets = this.ticketService.findByUserNameAndParkNameAndType(userName, parkName, type)) {
            return tickets.toList();
        }
    }
}
