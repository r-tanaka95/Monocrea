package jp.co.monocrea.common;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import java.util.stream.Collectors;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import tools.jackson.core.JacksonException;

/** Turns exceptions into json-server style error bodies: {@code {"error": "..."}}. */
public class ErrorMappers {

  public record ErrorResponse(String error) {}

  @ServerExceptionMapper
  public Response notFound(NotFoundException e) {
    return Response.status(Response.Status.NOT_FOUND).entity(new ErrorResponse("Not Found")).build();
  }

  @ServerExceptionMapper
  public Response invalidJson(JacksonException e) {
    return badRequest("Body must be a JSON object");
  }

  @ServerExceptionMapper
  public Response validation(ConstraintViolationException e) {
    String message =
        e.getConstraintViolations().stream()
            .map(ConstraintViolation::getMessage)
            .sorted()
            .collect(Collectors.joining(", "));
    return badRequest(message);
  }

  private static Response badRequest(String message) {
    return Response.status(Response.Status.BAD_REQUEST).entity(new ErrorResponse(message)).build();
  }
}
