package rs.raf.demo.resources;

import rs.raf.demo.entities.RSVP;
import rs.raf.demo.services.RSVPService;

import javax.inject.Inject;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/rsvps")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RSVPResource {

    @Inject
    private RSVPService rsvpService;

    @POST
    public Response createRSVP(@QueryParam("email") @NotNull @NotEmpty String email,
                               @QueryParam("eventId") @NotNull Integer eventId) {
        try {
            RSVP rsvp = rsvpService.applyToEvent(email, eventId);
            return Response.status(Response.Status.CREATED).entity(rsvp).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @GET
    @Path("/event/{eventId}")
    public Response getRSVPs(@PathParam("eventId") Integer eventId,
                             @QueryParam("page") @DefaultValue("1") int page) {
        List<RSVP> rsvps = rsvpService.getRSVPsForEvent(eventId, page);
        return Response.ok(rsvps).build();
    }

    @GET
    @Path("/event/{eventId}/count")
    public Response getRSVPCount(@PathParam("eventId") Integer eventId) {
        int count = rsvpService.getRSVPCount(eventId);
        return Response.ok(count).build();
    }
}

//TODO: Reactions klase
