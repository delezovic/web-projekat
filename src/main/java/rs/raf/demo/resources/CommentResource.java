package rs.raf.demo.resources;

import rs.raf.demo.entities.Comment;
import rs.raf.demo.entities.reaction.TargetType;
import rs.raf.demo.services.CommentService;
import rs.raf.demo.services.ReactionService;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/comments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CommentResource {

    @Inject
    private CommentService commentService;
    @Inject
    private ReactionService reactionService;

    @GET
    @Path("/event/{eventId}")
    public Response getCommentsByEvent(@PathParam("eventId") Integer eventId,
                                       @QueryParam("page") @DefaultValue("1") int page) {
        List<Comment> comments = commentService.findCommentsByEvent(eventId, page);
        for (Comment c : comments) {
            int likes = reactionService.countLikes(c.getId(), TargetType.COMMENT);
            int dislikes = reactionService.countDislikes(c.getId(), TargetType.COMMENT);
            c.setLikes(likes);
            c.setDislikes(dislikes);
        }
        return Response.ok(comments).build();
    }

    @POST
    public Response createComment(@Valid Comment comment) {
        Comment newComment = commentService.addComment(comment);
        return Response.status(Response.Status.CREATED).entity(newComment).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateComment(@PathParam("id") Integer id, @Valid Comment comment) {
        Comment existing = commentService.findComment(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("nema komentara").build();
        }
        comment.setId(id);
        Comment updated = commentService.updateComment(comment);
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteComment(@PathParam("id") Integer id) {
        Comment existing = commentService.findComment(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("nema komentara").build();
        }
        commentService.deleteComment(id);
        return Response.noContent().build();
    }
}
