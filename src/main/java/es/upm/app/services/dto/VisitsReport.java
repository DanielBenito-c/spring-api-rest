package es.upm.app.services.dto;

public class VisitsReport {
    private final String email;
    private final long visits;

    public VisitsReport(String email, long visits) {
        this.email = email;
        this.visits = visits;
    }

    public String getEmail() {
        return email;
    }

    public long getVisits() {
        return visits;
    }
}
