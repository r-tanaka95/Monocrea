package jp.co.monocrea.user;

/**
 * A user as returned by the API. The ID is a JSON string, as in json-server, so the frontend does
 * not need to change when switching from json-server to this API.
 */
public record UserResponse(String id, String name, String email) {

  public static UserResponse from(User user) {
    return new UserResponse(String.valueOf(user.getId()), user.getName(), user.getEmail());
  }
}
