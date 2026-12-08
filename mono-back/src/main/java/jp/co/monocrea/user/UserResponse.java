package jp.co.monocrea.user;

public record UserResponse(String id, String name, String email) {

  public static UserResponse from(User user) {
    return new UserResponse(String.valueOf(user.getId()), user.getName(), user.getEmail());
  }
}
