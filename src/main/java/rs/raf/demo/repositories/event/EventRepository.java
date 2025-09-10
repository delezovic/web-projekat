package rs.raf.demo.repositories.event;

import rs.raf.demo.entities.Event;
import rs.raf.demo.entities.Tag;

import java.util.List;

public interface EventRepository {
    Event addEvent(Event event);
    List<Event> allEvents(int page);
    Event findEvent(Integer id);
    void deleteEvent(Integer id);
    Event updateEvent(Event event);
    List<Tag> getTags(Integer eventId);
    void setTags(Integer eventId, List<Integer> tagIds);
    List<Event> findByTag(Integer tagId, int page);
    List<Event> mostViewedSince(int daysBack, int limit);
    void recordView(Integer eventId);
    List<Event> mostReacted(int limit);
    List<Event> relatedEvents(Integer eventId, int limit);
    List<Event> findByCategory(int categoryId, int page, int limit);
    List<Event> search(String query, int page, int limit);
    int countSearchResults(String query);
    int countByCategory(int categoryId);
    int countByTag(int tagId);

}
