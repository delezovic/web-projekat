package rs.raf.demo.resources;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import rs.raf.demo.entities.Event;
import rs.raf.demo.entities.Tag;
import rs.raf.demo.entities.User;
import rs.raf.demo.entities.dto.EventRequestDTO;
import rs.raf.demo.entities.dto.PaginationResponse;
import rs.raf.demo.services.EventService;
import rs.raf.demo.services.UserService;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Collections;
import java.util.List;

@Path("/events")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EventResource {

    @Inject
    private EventService eventService;
    @Inject
    private UserService userService;

    @GET
    public Response getAllEvents(@QueryParam("page") @DefaultValue("1") int page) {
        List<Event> events = eventService.allEvents(page);
        return Response.ok(events).build();
    }

    @GET
    @Path("/{id}")
    public Response getEvent(@PathParam("id") Integer id) {
        Event event = eventService.findEvent(id);
        if (event == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("nije nadjeno").build();
        }

        return Response.ok(event).build();
    }

    @POST
    public Response createEvent(@Valid EventRequestDTO dto, @Context HttpHeaders headers) {
        String authHeader = headers.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        String token = authHeader.substring("Bearer ".length());

        DecodedJWT jwt = JWT.require(Algorithm.HMAC256("secret"))
                .build()
                .verify(token);
        String email = jwt.getSubject();

        User author = userService.findByEmail(email);
        if (author == null) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("Nepostojeci korisnik").build();
        }

        Event event = eventService.fromDTO(dto);
        event.setAuthor(author);

        Event newEvent = eventService.addEvent(event);
        return Response.status(Response.Status.CREATED).entity(newEvent).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateEvent(@PathParam("id") Integer id, @Valid EventRequestDTO dto, @Context HttpHeaders headers) {
        Event existing = eventService.findEvent(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("nije nadjeno").build();
        }

        String authHeader = headers.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        String token = authHeader.substring("Bearer ".length());
        DecodedJWT jwt = JWT.require(Algorithm.HMAC256("secret"))
                .build()
                .verify(token);
        String email = jwt.getSubject();
        User author = userService.findByEmail(email);
        if (author == null) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("Nepostojeci korisnik").build();
        }

        Event event = eventService.fromDTO(dto);
        event.setId(id);
        event.setAuthor(author);

        Event updated = eventService.updateEvent(event);
        return Response.ok(updated).build();
    }


    @DELETE
    @Path("/{id}")
    public Response deleteEvent(@PathParam("id") Integer id) {
        Event existing = eventService.findEvent(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("nije nadjeno").build();
        }
        eventService.deleteEvent(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/tags")
    public Response getTags(@PathParam("id") Integer eventId) {
        List<Tag> tags = eventService.getTags(eventId);
        return Response.ok(tags).build();
    }

    @PUT
    @Path("/{id}/tags")
    public Response setTags(@PathParam("id") Integer eventId, List<Integer> tagIds) {
        eventService.setTags(eventId, tagIds);
        return Response.noContent().build();
    }

    @GET
    @Path("/by-tag/{tagId}")
    public Response getEventsByTag(@PathParam("tagId") Integer tagId,
                                   @QueryParam("page") @DefaultValue("1") int page,
                                   @QueryParam("limit") @DefaultValue("10") int limit) {
        int total = eventService.countByTag(tagId);
        int totalPages = (int) Math.ceil((double) total / limit);

        List<Event> events = eventService.findByTag(tagId, page);
        return Response.ok(new PaginationResponse<>(events, totalPages)).build();
    }

    @GET
    @Path("/most-viewed")
    public Response mostViewed(@QueryParam("limit") @DefaultValue("10") int limit) {
        return Response.ok(eventService.mostViewedLast30Days(limit)).build();
    }

    @GET
    @Path("/most-reacted")
    public Response mostReacted(@QueryParam("limit") @DefaultValue("3") int limit) {
        return Response.ok(eventService.mostReacted(limit)).build();
    }

    @GET
    @Path("/{id}/related")
    public Response relatedEvents(@PathParam("id") Integer eventId,
                                  @QueryParam("limit") @DefaultValue("3") int limit) {
        return Response.ok(eventService.relatedEvents(eventId, limit)).build();
    }

    @GET
    @Path("/category/{id}")
    public Response getEventsByCategory(@PathParam("id") int categoryId,
                                        @QueryParam("page") @DefaultValue("1") int page,
                                        @QueryParam("limit") @DefaultValue("10") int limit) {
        int total = eventService.countByCategory(categoryId);
        int totalPages = (int) Math.ceil((double) total / limit);

        List<Event> events = eventService.findByCategory(categoryId, page, limit);
        return Response.ok(new PaginationResponse<>(events, totalPages)).build();
    }

    @GET
    @Path("/search")
    public Response searchEvents(@QueryParam("q") String query,
                                 @QueryParam("page") @DefaultValue("1") int page,
                                 @QueryParam("limit") @DefaultValue("10") int limit) {
        if (query == null || query.trim().isEmpty()) {
            return Response.ok(new PaginationResponse<>(Collections.emptyList(), 0)).build();
        }

        int total = eventService.countSearchResults(query);
        int totalPages = (int) Math.ceil((double) total / limit);

        List<Event> events = eventService.search(query, page, limit);
        return Response.ok(new PaginationResponse<>(events, totalPages)).build();
    }


    @POST
    @Path("/{id}/view")
    public Response addView(@PathParam("id") Integer id) {
        eventService.recordView(id);
        return Response.noContent().build();
    }


}
