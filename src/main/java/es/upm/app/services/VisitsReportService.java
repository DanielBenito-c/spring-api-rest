package es.upm.app.services;

import es.upm.app.data.repositories.TicketRepository;
import es.upm.app.services.dto.VisitsReport;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class VisitsReportService {
    private final TicketRepository ticketRepository;

    public VisitsReportService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public List<VisitsReport> findVisitsByYear(int year) {
        LocalDate fromDate = LocalDate.of(year, 1, 1);
        LocalDate toDate = fromDate.plusYears(1);
        return this.ticketRepository.countTicketsByPurchaseDate(fromDate, toDate).stream()
                .map(row -> new VisitsReport((String) row[0], ((Number) row[1]).longValue()))
                .toList();
    }
}
