package rs.raf.demo.services;

import rs.raf.demo.entities.Event;
import rs.raf.demo.entities.RSVP;
import rs.raf.demo.repositories.event.EventRepository;
import rs.raf.demo.repositories.rsvp.RSVPRepository;

import javax.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;

public class RSVPService {

    @Inject
    private RSVPRepository rsvpRepository;

    @Inject
    private EventRepository eventRepository;

    public RSVP applyToEvent(String email, Integer eventId) throws Exception {
        Event event = eventRepository.findEvent(eventId);
        if (event == null) {
            throw new Exception("dogadjaj ne postoji");
        }

        if (event.getCapacity() != null) {
            int currentRSVPs = rsvpRepository.countRSVPs(eventId);
            if (currentRSVPs >= event.getCapacity()) {
                throw new Exception("dogadjaj je popunjen");
            }
        }

        RSVP rsvp = new RSVP(email, eventId, LocalDateTime.now());
        return rsvpRepository.addRSVP(rsvp);
    }

    public List<RSVP> getRSVPsForEvent(Integer eventId, int page) {
        return rsvpRepository.findByEvent(eventId, page);
    }

    public int getRSVPCount(Integer eventId) {
        return rsvpRepository.countRSVPs(eventId);
    }
}
