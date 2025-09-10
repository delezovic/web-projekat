package rs.raf.demo.entities;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class RSVP {
    private Integer id;

    @NotNull(message = "Email field is required")
    @NotEmpty(message = "Email field is required")
    private String email;

    private Integer event;
    private LocalDateTime applicationDate;

    public RSVP() {
    }

    public RSVP(String email, Integer event, LocalDateTime applicationDate) {
        this.email = email;
        this.event = event;
        this.applicationDate = applicationDate;
    }

    public RSVP(Integer id, String email, Integer event, LocalDateTime applicationDate) {
        this(email, event, applicationDate);
        this.id = id;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getEvent() {
        return event;
    }

    public void setEvent(Integer event) {
        this.event = event;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDateTime applicationDate) {
        this.applicationDate = applicationDate;
    }
}
