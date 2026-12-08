package jp.co.monocrea.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body of {@code POST /users} and {@code PUT /users/{id}}. Unknown properties (including {@code
 * id}) are ignored, so the client can send back a user it received.
 */
public record UserRequest(
    @NotBlank(message = "name is required") @Size(max = 100, message = "name must be at most 100 characters")
        String name,
    @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        @Size(max = 254, message = "email must be at most 254 characters")
        String email) {

  /** Surrounding spaces are removed before validation, so " a@example.com " is accepted. */
  public UserRequest {
    name = name == null ? null : name.strip();
    email = email == null ? null : email.strip();
  }
}
