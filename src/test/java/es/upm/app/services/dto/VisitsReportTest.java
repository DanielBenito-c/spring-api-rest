package es.upm.app.services.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VisitsReportTest {
    @Test
    void exposesEmailAndVisitCount() {
        VisitsReport report = new VisitsReport("visitor@upm.es", 7L);

        assertEquals("visitor@upm.es", report.getEmail());
        assertEquals(7L, report.getVisits());
    }
}
