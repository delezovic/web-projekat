package rs.raf.demo.resources;

import rs.raf.demo.entities.Tag;
import rs.raf.demo.services.TagService;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/tags")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TagResource {

    @Inject
    private TagService tagService;

    @GET
    public Response getAllTags(@QueryParam("page") @DefaultValue("1") int page) {
        List<Tag> tags = tagService.allTags(page);
        return Response.ok(tags).build();
    }

    @GET
    @Path("/{id}")
    public Response getTag(@PathParam("id") Integer id) {
        Tag tag = tagService.findTag(id);
        if (tag == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("nema taga").build();
        }
        return Response.ok(tag).build();
    }

    @POST
    public Response createTag(@Valid Tag tag) {
        Tag newTag = tagService.addTag(tag);
        return Response.status(Response.Status.CREATED).entity(newTag).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteTag(@PathParam("id") Integer id) {
        Tag existing = tagService.findTag(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("nema taga").build();
        }
        tagService.deleteTag(id);
        return Response.noContent().build();
    }

    @PUT
    @Path("/{id}")
    public Response updateTag(@PathParam("id") Integer id, @Valid Tag tag) {
        Tag existing = tagService.findTag(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("nema taga").build();
        }
        tag.setId(id);
        Tag updated = tagService.updateTag(tag);
        return Response.ok(updated).build();
    }
}
