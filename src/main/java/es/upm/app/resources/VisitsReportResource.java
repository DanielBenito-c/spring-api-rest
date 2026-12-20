package es.upm.app.resources;

import es.upm.app.services.VisitsReportService;
import es.upm.app.services.dto.VisitsReport;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(VisitsReportResource.VISITS)
public class VisitsReportResource {
    public static final String VISITS = "/visits";
    private final VisitsReportService visitsReportService;

    public VisitsReportResource(VisitsReportService visitsReportService) {
        this.visitsReportService = visitsReportService;
    }

    @GetMapping("/by-year")
    public List<VisitsReport> findVisitsByYear(@RequestParam int year) {
        return this.visitsReportService.findVisitsByYear(year);
    }
}
