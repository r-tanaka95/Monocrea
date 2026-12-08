package jp.co.monocrea.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Body of {@code PATCH /users/{id}}: only the properties that are present are changed. */
public record UserPatchRequest(
    @Pattern(regexp = "(?s).*\\S.*", message = "name must not be blank")
        @Size(max = 100, message = "name must be at most 100 characters")
        String name,
    @Pattern(regexp = "(?s).*\\S.*", message = "email must not be blank")
        @Email(message = "email must be a valid email address")
        @Size(max = 254, message = "email must be at most 254 characters")
        String email) {

  /** Surrounding spaces are removed before validation. */
  public UserPatchRequest {
    name = name == null ? null : name.strip();
    email = email == null ? null : email.strip();
  }
}
