package rs.raf.demo.resources;

import rs.raf.demo.entities.Category;
import rs.raf.demo.services.CategoryService;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResource {

    @Inject
    private CategoryService categoryService;

    @GET
    public Response getAllCategories(@QueryParam("page") @DefaultValue("1") int page){
        List<Category> categories = categoryService.allCategories(page);
        return Response.ok(categories).build();
    }

    @GET
    @Path("/{id}")
    public Response getCategory(@PathParam("id") Integer id) {
        Category category = categoryService.findCategory(id);
        if (category == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("nije nadjeno").build();
        }
        return Response.ok(category).build();
    }

    @POST
    public Response createCategory(@Valid Category category) {
        Category newCategory = categoryService.addCategory(category);
        return Response.status(Response.Status.CREATED).entity(newCategory).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateCategory(@PathParam("id") Integer id, @Valid Category category) {
        Category existing = categoryService.findCategory(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("nije nadjeno").build();
        }
        category.setId(id);
        Category updated = categoryService.updateCategory(category);
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteCategory(@PathParam("id") Integer id) {
        Category existing = categoryService.findCategory(id);
        if (existing == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("nije nadjeno").build();
        }

        if (categoryService.hasEvents(id)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("ima dogadjaje").build();
        }

        categoryService.deleteCategory(id);
        return Response.noContent().build();
    }
}
