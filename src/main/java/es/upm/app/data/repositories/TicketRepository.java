package es.upm.app.data.repositories;

import es.upm.app.data.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByUserNameAndParkNameAndType(String userName, String parkName, Ticket.TicketType type);

    @Query("select ticket.user.email, count(ticket) " +
            "from Ticket ticket " +
            "where ticket.purchaseDate >= :fromDate and ticket.purchaseDate < :toDate " +
            "group by ticket.user.email " +
            "order by ticket.user.email")
    List<Object[]> countTicketsByPurchaseDate(@Param("fromDate") LocalDate fromDate,
                                              @Param("toDate") LocalDate toDate);
}
