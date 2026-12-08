package jp.co.monocrea.user;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.util.Optional;
import java.util.function.LongFunction;
import jp.co.monocrea.common.PageRequest;

/**
 * REST endpoint for users, compatible with json-server v1's {@code /users} resource.
 *
 * <pre>
 * GET    /users              list (filter, _sort; paginated envelope when _page is given)
 * GET    /users/{id}         one user
 * POST   /users              create (201)
 * PUT    /users/{id}         replace name and email
 * PATCH  /users/{id}         change some properties
 * DELETE /users/{id}         delete, returns the deleted user
 * </pre>
 *
 * An unknown or non-numeric ID returns 404 {@code {"error":"Not Found"}}.
 */
@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

  private final UserService service;

  public UserResource(UserService service) {
    this.service = service;
  }

  @GET
  public Response list(@Context UriInfo uriInfo) {
    MultivaluedMap<String, String> query = uriInfo.getQueryParameters();
    UserSearchCriteria criteria = UserSearchCriteria.from(query);

    // Like json-server, a list without _page is a plain array.
    Integer page = parseIntOrNull(query.getFirst("_page"));
    if (page == null) {
      return Response.ok(service.search(criteria)).build();
    }
    PageRequest pageRequest = PageRequest.of(page, parseIntOrNull(query.getFirst("_per_page")));
    return Response.ok(service.search(criteria, pageRequest)).build();
  }

  @GET
  @Path("{id}")
  public UserResponse get(@PathParam("id") String id) {
    return withId(id, service::findById);
  }

  @POST
  public Response create(@NotNull(message = "Body must be a JSON object") @Valid UserRequest request) {
    UserResponse created = service.create(request);
    return Response.status(Response.Status.CREATED)
        .header("Location", "/users/" + created.id())
        .entity(created)
        .build();
  }

  @PUT
  @Path("{id}")
  public UserResponse update(
      @PathParam("id") String id,
      @NotNull(message = "Body must be a JSON object") @Valid UserRequest request) {
    return withId(id, userId -> service.update(userId, request));
  }

  @PATCH
  @Path("{id}")
  public UserResponse patch(
      @PathParam("id") String id,
      @NotNull(message = "Body must be a JSON object") @Valid UserPatchRequest request) {
    return withId(id, userId -> service.patch(userId, request));
  }

  @DELETE
  @Path("{id}")
  public UserResponse delete(@PathParam("id") String id) {
    return withId(id, service::delete);
  }

  /**
   * Runs {@code action} with the numeric ID, or answers 404 when the ID is not a number or the
   * action finds no user. IDs are numbers in the database but strings in JSON.
   */
  private static UserResponse withId(String id, LongFunction<Optional<UserResponse>> action) {
    long userId;
    try {
      userId = Long.parseLong(id);
    } catch (NumberFormatException e) {
      throw new NotFoundException();
    }
    return action.apply(userId).orElseThrow(NotFoundException::new);
  }

  private static Integer parseIntOrNull(String value) {
    if (value == null) {
      return null;
    }
    try {
      return Integer.valueOf(value.strip());
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
