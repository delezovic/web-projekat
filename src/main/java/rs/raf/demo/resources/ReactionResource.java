package rs.raf.demo.resources;

import rs.raf.demo.entities.Reaction;
import rs.raf.demo.entities.reaction.ReactionType;
import rs.raf.demo.entities.reaction.TargetType;
import rs.raf.demo.services.ReactionService;

import javax.inject.Inject;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/reactions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReactionResource {

    @Inject
    private ReactionService reactionService;

    @POST
    @Path("/{targetType}/{targetId}/like")
    public Response like(@PathParam("targetType") String targetType,
                         @PathParam("targetId") Integer targetId,
                         @QueryParam("email") @NotNull @NotEmpty String email) {
        try {
            Reaction r = reactionService.react(email, targetId, TargetType.valueOf(targetType.toUpperCase()), ReactionType.LIKE);
            return Response.status(Response.Status.CREATED).entity(r).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @POST
    @Path("/{targetType}/{targetId}/dislike")
    public Response dislike(@PathParam("targetType") String targetType,
                            @PathParam("targetId") Integer targetId,
                            @QueryParam("email") @NotNull @NotEmpty String email) {
        try {
            Reaction r = reactionService.react(email, targetId, TargetType.valueOf(targetType.toUpperCase()), ReactionType.DISLIKE);
            return Response.status(Response.Status.CREATED).entity(r).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @GET
    @Path("/{targetType}/{targetId}")
    public Response getReactions(@PathParam("targetType") String targetType,
                                 @PathParam("targetId") Integer targetId,
                                 @QueryParam("page") @DefaultValue("1") int page) {
        List<Reaction> reactions = reactionService.getReactions(targetId, TargetType.valueOf(targetType.toUpperCase()), page);
        return Response.ok(reactions).build();
    }

    @GET
    @Path("/{targetType}/{targetId}/count")
    public Response getCounts(@PathParam("targetType") String targetType,
                              @PathParam("targetId") Integer targetId) {
        int likes = reactionService.countLikes(targetId, TargetType.valueOf(targetType.toUpperCase()));
        int dislikes = reactionService.countDislikes(targetId, TargetType.valueOf(targetType.toUpperCase()));
        return Response.ok("{\"likes\": " + likes + ", \"dislikes\": " + dislikes + "}").build();
    }
}
