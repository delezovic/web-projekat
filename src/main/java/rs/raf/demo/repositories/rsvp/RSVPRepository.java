package rs.raf.demo.repositories.rsvp;

import rs.raf.demo.entities.RSVP;
import java.util.List;

public interface RSVPRepository {
    RSVP addRSVP(RSVP rsvp) throws Exception;
    List<RSVP> findByEvent(Integer eventId, int page);
    int countRSVPs(Integer eventId);
}
