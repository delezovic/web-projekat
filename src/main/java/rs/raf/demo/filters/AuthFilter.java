package rs.raf.demo.filters;

import rs.raf.demo.resources.SubjectResource;
import rs.raf.demo.services.UserService;

import javax.inject.Inject;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.List;

@Provider
public class AuthFilter implements ContainerRequestFilter {

    @Inject
    UserService userService;

//    @Override
//    public void filter(ContainerRequestContext requestContext) throws IOException {
//        //!
//        //if (true) return;
//
//        if (!this.isAuthRequired(requestContext)) {
//            return;
//        }
//
//        try {
//            String token = requestContext.getHeaderString("Authorization");
//            if(token != null && token.startsWith("Bearer ")) {
//                token = token.replace("Bearer ", "");
//            }
//
//            if (!this.userService.isAuthorized(token)) {
//                requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
//            }
//        } catch (Exception exception) {
//            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
//        }
//    }
//
//    private boolean isAuthRequired(ContainerRequestContext req) {
//        if (req.getUriInfo().getPath().contains("login")) {
//            return false;
//        }
//
//        List<Object> matchedResources = req.getUriInfo().getMatchedResources();
//        for (Object matchedResource : matchedResources) {
//            if (matchedResource instanceof SubjectResource) {
//                return true;
//            }
//        }
//
//        return false;
//    }

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        if (!isAuthRequired(requestContext)) {
            return;
        }

        try {
            String token = requestContext.getHeaderString("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.replace("Bearer ", "");
            }

            if (token == null || !userService.isAuthorized(token)) {
                requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
            }
        } catch (Exception e) {
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
        }
    }

    private boolean isAuthRequired(ContainerRequestContext req) {
        String path = req.getUriInfo().getPath();

        if (path.contains("users/login")) {
            return false;
        }

        if (path.startsWith("comments") || path.startsWith("rsvps")) {
            return false;
        }

        if (path.startsWith("reactions")) {
            return false;
        }

        if (path.matches("^events/\\d+/view$")) {
            return false;
        }

        return (!path.startsWith("events") && !path.startsWith("categories") && !path.startsWith("tags"))
                || !req.getMethod().equalsIgnoreCase("GET");
    }
}
