package rs.raf.demo.resources;

import rs.raf.demo.entities.dto.UserRequestDTO;
import rs.raf.demo.requests.LoginRequest;
import rs.raf.demo.services.UserService;
import rs.raf.demo.entities.User;
import rs.raf.demo.entities.user.Status;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/users")
public class UserResource {

    @Inject
    private UserService userService;

    @POST
    @Path("/login")
    @Produces({MediaType.APPLICATION_JSON})
    public Response login(@Valid LoginRequest loginRequest)
    {
        Map<String, String> response = new HashMap<>();

        String jwt = this.userService.login(loginRequest.getEmail(), loginRequest.getPassword());
        if (jwt == null) {
            response.put("message", "These credentials do not match our records");
            return Response.status(422, "Unprocessable Entity").entity(response).build();
        }

        User user = userService.findByEmail(loginRequest.getEmail());

        response.put("jwt", jwt);
        response.put("email", user.getEmail());
        response.put("firstName", user.getFirstName());
        response.put("lastName", user.getLastName());
        response.put("type", user.getType().toString());
        response.put("status", user.getStatus().toString());

        return Response.ok(response).build();
    }

    //novo, admin

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllUsers(@HeaderParam("Authorization") String authHeader) {
        if (!userService.isAdmin(extractToken(authHeader))) {
            return Response.status(Response.Status.FORBIDDEN).entity("Admin only").build();
        }
        List<User> users = userService.getAllUsers();
        return Response.ok(users).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response addUser(@HeaderParam("Authorization") String authHeader, @Valid UserRequestDTO user) {
        if (!userService.isAdmin(extractToken(authHeader))) {
            return Response.status(Response.Status.FORBIDDEN).entity("Admin only").build();
        }
        userService.addUser(user);
        return Response.status(Response.Status.CREATED).build();
    }

    @PUT
    @Path("/{email}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateUser(@HeaderParam("Authorization") String authHeader, @PathParam("email") String email, @Valid User user) {
        if (!userService.isAdmin(extractToken(authHeader))) {
            return Response.status(Response.Status.FORBIDDEN).entity("Admin only").build();
        }
        user.setEmail(email);
        userService.updateUser(user);
        return Response.ok().build();
    }

    @PATCH
    @Path("/{email}/status")
    public Response changeStatus(@HeaderParam("Authorization") String authHeader, @PathParam("email") String email, @QueryParam("status") String status) {
        if (!userService.isAdmin(extractToken(authHeader))) {
            return Response.status(Response.Status.FORBIDDEN).entity("Admin only").build();
        }
        userService.changeStatus(email, Status.valueOf(status.toUpperCase()));
        return Response.ok().build();
    }

    private String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

}
