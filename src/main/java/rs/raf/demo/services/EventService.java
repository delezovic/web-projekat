package rs.raf.demo.services;

import rs.raf.demo.entities.Category;
import rs.raf.demo.entities.Event;
import rs.raf.demo.entities.Tag;
import rs.raf.demo.entities.dto.EventRequestDTO;
import rs.raf.demo.entities.reaction.TargetType;
import rs.raf.demo.repositories.event.EventRepository;

import javax.inject.Inject;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class EventService {

    @Inject
    private EventRepository eventRepository;

    @Inject
    private TagService tagService;
    @Inject
    private ReactionService reactionService;

    public Event addEvent(Event event) { return eventRepository.addEvent(event); }
    public List<Event> allEvents(int page) {
        List<Event> events = eventRepository.allEvents(page);
        for (Event e : events) {
            e.setLikes(reactionService.countLikes(e.getId(), TargetType.EVENT));
            e.setDislikes(reactionService.countDislikes(e.getId(), TargetType.EVENT));
        }
        return events;
    }
    public Event findEvent(Integer id) {
        Event event = eventRepository.findEvent(id);
        if (event != null) {
            event.setLikes(reactionService.countLikes(id, TargetType.EVENT));
            event.setDislikes(reactionService.countDislikes(id, TargetType.EVENT));
        }
        return event;
    }
    public void deleteEvent(Integer id) { eventRepository.deleteEvent(id); }
    public Event updateEvent(Event event) { return eventRepository.updateEvent(event); }
    public List<Tag> getTags(Integer eventId) { return eventRepository.getTags(eventId); }
    public void setTags(Integer eventId, List<Integer> tagIds) { eventRepository.setTags(eventId, tagIds); }
    public List<Event> findByTag(Integer tagId, int page) { return eventRepository.findByTag(tagId, page); }
    public void recordView(Integer eventId) { eventRepository.recordView(eventId); }
    public List<Event> mostViewedLast30Days(int limit) { return eventRepository.mostViewedSince(30, limit); }
    public int countSearchResults(String query) { return eventRepository.countSearchResults(query); }
    public int countByCategory(int categoryId) { return eventRepository.countByCategory(categoryId); }
    public int countByTag(int tagId) { return eventRepository.countByTag(tagId); }

    public List<Event> mostReacted(int limit) {
        List<Event> events = eventRepository.mostReacted(limit);
        for (Event e : events) {
            e.setLikes(reactionService.countLikes(e.getId(), TargetType.EVENT));
            e.setDislikes(reactionService.countDislikes(e.getId(), TargetType.EVENT));
        }
        return events;
    }
    public List<Event> relatedEvents(Integer eventId, int limit) { return eventRepository.relatedEvents(eventId, limit); }
    public List<Event> findByCategory(int categoryId, int page, int limit) { return eventRepository.findByCategory(categoryId, page, limit); }
    public List<Event> search(String query, int page, int limit) { return eventRepository.search(query, page, limit); }

    public Event fromDTO(EventRequestDTO dto) {
        Event event = new Event();
        event.setTitle(dto.getTitle());
        event.setDescription(dto.getDescription());
        event.setLocation(dto.getLocation());

        String[] parts = dto.getEventDateTime().split("T");
        event.setDate(LocalDate.parse(parts[0]));
        event.setCreationTime(LocalTime.parse(parts[1]));

        Category category = new Category();
        category.setId(dto.getCategoryId());
        event.setCategory(category);

        event.setCapacity(dto.getCapacity());

        if (dto.getTags() != null) {
            List<Tag> tagList = Arrays.stream(dto.getTags())
                    .map(name -> {
                        Tag tag = tagService.findByName(name);
                        if (tag == null) {
                            tag = new Tag(name);
                            tag = tagService.addTag(tag);
                        }
                        return tag;
                    })
                    .collect(Collectors.toList());
            event.setTags(tagList);
        }

        return event;
    }

}
