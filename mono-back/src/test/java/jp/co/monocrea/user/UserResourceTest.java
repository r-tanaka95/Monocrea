package jp.co.monocrea.user;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests of the /users REST API over HTTP with REST Assured.
 *
 * <p>Runs in-process as a {@code @QuarkusTest} ("./mvnw test") and again against the packaged
 * application as a {@code @QuarkusIntegrationTest} ({@link UserResourceIT}, "./mvnw verify").
 * Both use a PostgreSQL container started by Quarkus Dev Services. Every test uses its own unique
 * token in user names, so tests do not depend on each other's data.
 */
@QuarkusTest
class UserResourceTest {

  private String token;

  @BeforeEach
  void newToken() {
    token = "t" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
  }

  // ---------------------------------------------------------------- helpers

  static String createUser(String name, String email) {
    return given()
        .contentType(ContentType.JSON)
        .body(Map.of("name", name, "email", email))
        .when()
        .post("/users")
        .then()
        .statusCode(201)
        .extract()
        .path("id");
  }

  static ValidatableResponse list(Map<String, ?> query) {
    return given().queryParams(query).when().get("/users").then().statusCode(200);
  }

  // ---------------------------------------------------------------- create

  @Nested
  class Create {

    @Test
    void returns201WithTheNewUserAndLocation() {
      given()
          .contentType(ContentType.JSON)
          .body(Map.of("name", "Taro " + token, "email", token + "@example.com"))
          .when()
          .post("/users")
          .then()
          .statusCode(201)
          .contentType(ContentType.JSON)
          .header("Location", matchesPattern(".*/users/\\d+$"))
          .body("id", instanceOf(String.class))
          .body("id", matchesPattern("\\d+"))
          .body("name", equalTo("Taro " + token))
          .body("email", equalTo(token + "@example.com"));
    }

    @Test
    void trimsValuesAndIgnoresAClientSuppliedId() {
      String id =
          given()
              .contentType(ContentType.JSON)
              .body(Map.of("id", "999999", "name", "  Spaced " + token + " ", "email", " " + token + "@example.com "))
              .when()
              .post("/users")
              .then()
              .statusCode(201)
              .body("name", equalTo("Spaced " + token))
              .body("email", equalTo(token + "@example.com"))
              .extract()
              .path("id");

      assertNotEquals("999999", id);
    }

    @Test
    void rejectsMissingAndInvalidValues() {
      given()
          .contentType(ContentType.JSON)
          .body(Map.of("name", " ", "email", "not-an-email"))
          .when()
          .post("/users")
          .then()
          .statusCode(400)
          .body("error", containsString("name is required"))
          .body("error", containsString("email must be a valid email address"));

      given()
          .contentType(ContentType.JSON)
          .body(Map.of("name", "x".repeat(101), "email", token + "@example.com"))
          .when()
          .post("/users")
          .then()
          .statusCode(400)
          .body("error", equalTo("name must be at most 100 characters"));
    }

    @Test
    void rejectsABodyThatIsNotAJsonObject() {
      given()
          .contentType(ContentType.JSON)
          .body("{not json")
          .when()
          .post("/users")
          .then()
          .statusCode(400)
          .body("error", equalTo("Body must be a JSON object"));

      given()
          .contentType(ContentType.JSON)
          .body("[1, 2]")
          .when()
          .post("/users")
          .then()
          .statusCode(400)
          .body("error", equalTo("Body must be a JSON object"));
    }
  }

  // ---------------------------------------------------------------- read one

  @Nested
  class Read {

    @Test
    void returnsTheUser() {
      String id = createUser("Read " + token, token + "@example.com");

      given()
          .when()
          .get("/users/{id}", id)
          .then()
          .statusCode(200)
          .body("id", equalTo(id))
          .body("name", equalTo("Read " + token))
          .body("email", equalTo(token + "@example.com"));
    }

    @Test
    void unknownOrNonNumericIdIs404() {
      given().when().get("/users/{id}", "987654321").then().statusCode(404).body("error", equalTo("Not Found"));
      given().when().get("/users/{id}", "abc").then().statusCode(404).body("error", equalTo("Not Found"));
    }
  }

  // ---------------------------------------------------------------- update

  @Nested
  class Update {

    @Test
    void putReplacesNameAndEmail() {
      String id = createUser("Before " + token, "before." + token + "@example.com");

      given()
          .contentType(ContentType.JSON)
          .body(Map.of("name", "After " + token, "email", "after." + token + "@example.com"))
          .when()
          .put("/users/{id}", id)
          .then()
          .statusCode(200)
          .body("id", equalTo(id))
          .body("name", equalTo("After " + token))
          .body("email", equalTo("after." + token + "@example.com"));

      // The change was committed.
      given().when().get("/users/{id}", id).then().body("name", equalTo("After " + token));
    }

    @Test
    void putValidatesTheBody() {
      String id = createUser("Valid " + token, token + "@example.com");

      given()
          .contentType(ContentType.JSON)
          .body(Map.of("name", "Valid " + token))
          .when()
          .put("/users/{id}", id)
          .then()
          .statusCode(400)
          .body("error", equalTo("email is required"));

      // Nothing was changed.
      given().when().get("/users/{id}", id).then().body("email", equalTo(token + "@example.com"));
    }

    @Test
    void patchChangesOnlyTheGivenProperties() {
      String id = createUser("Patch " + token, token + "@example.com");

      given()
          .contentType(ContentType.JSON)
          .body(Map.of("name", "Patched " + token))
          .when()
          .patch("/users/{id}", id)
          .then()
          .statusCode(200)
          .body("name", equalTo("Patched " + token))
          .body("email", equalTo(token + "@example.com"));
    }

    @Test
    void updatingAnUnknownUserIs404() {
      given()
          .contentType(ContentType.JSON)
          .body(Map.of("name", "Nobody", "email", "nobody@example.com"))
          .when()
          .put("/users/{id}", "987654321")
          .then()
          .statusCode(404)
          .body("error", equalTo("Not Found"));
    }
  }

  // ---------------------------------------------------------------- delete

  @Nested
  class Delete {

    @Test
    void returnsTheDeletedUserAndRemovesIt() {
      String id = createUser("Delete " + token, token + "@example.com");

      given()
          .when()
          .delete("/users/{id}", id)
          .then()
          .statusCode(200)
          .body("id", equalTo(id))
          .body("name", equalTo("Delete " + token));

      given().when().get("/users/{id}", id).then().statusCode(404);
      given().when().delete("/users/{id}", id).then().statusCode(404).body("error", equalTo("Not Found"));
    }
  }

  // ---------------------------------------------------------------- search

  @Nested
  class Search {

    @Test
    void withoutPageReturnsAPlainArray() {
      createUser("Array " + token, token + "@example.com");

      list(Map.of("name:contains", token))
          .body("$", hasSize(1))
          .body("[0].name", equalTo("Array " + token));
    }

    @Test
    void filtersByExactId() {
      String id = createUser("Exact " + token, token + "@example.com");
      createUser("Other " + token, "other." + token + "@example.com");

      list(Map.of("id", id)).body("id", contains(id));
      list(Map.of("id:eq", id)).body("id", contains(id));
      list(Map.of("id", "not-a-number")).body("$", empty());
    }

    @Test
    void filtersByNameCaseInsensitively() {
      createUser("Hanako " + token, "hanako." + token + "@example.com");
      createUser("Ichiro " + token, "ichiro." + token + "@example.com");

      list(Map.of("name:contains", token.toUpperCase()))
          .body("name", containsInAnyOrder("Hanako " + token, "Ichiro " + token));
      list(Map.of("name:startsWith", "hanako " + token)).body("name", contains("Hanako " + token));
      list(Map.of("name:endsWith", token, "email:startsWith", "ichiro.")).body("name", contains("Ichiro " + token));
      list(Map.of("name", "Hanako " + token)).body("name", contains("Hanako " + token));
      list(Map.of("name:contains", token, "name:ne", "Hanako " + token)).body("name", contains("Ichiro " + token));
    }

    @Test
    void filtersByIdList() {
      String a = createUser("A " + token, "a." + token + "@example.com");
      createUser("B " + token, "b." + token + "@example.com");
      String c = createUser("C " + token, "c." + token + "@example.com");

      list(Map.of("id:in", a + "," + c + ",xyz")).body("id", contains(a, c));
    }

    @Test
    void treatsLikeWildcardsAsPlainCharacters() {
      createUser("100% " + token, "percent." + token + "@example.com");
      createUser("100X " + token, "x." + token + "@example.com");

      list(Map.of("name:contains", "100% " + token)).body("name", contains("100% " + token));
      list(Map.of("name:contains", "_" + token)).body("$", empty());
    }

    @Test
    void sortsAscendingDescendingAndByMultipleKeys() {
      createUser(token + " Bravo", "2." + token + "@example.com");
      createUser(token + " Alpha", "3." + token + "@example.com");
      createUser(token + " Alpha", "1." + token + "@example.com");

      list(Map.of("name:contains", token, "_sort", "name,email"))
          .body("email", contains("1." + token + "@example.com", "3." + token + "@example.com", "2." + token + "@example.com"));
      list(Map.of("name:contains", token, "_sort", "-name,-email"))
          .body("email", contains("2." + token + "@example.com", "3." + token + "@example.com", "1." + token + "@example.com"));
      // Unknown sort keys are ignored; the default order is by ID.
      list(Map.of("name:contains", token, "_sort", "password"))
          .body("email", contains("2." + token + "@example.com", "3." + token + "@example.com", "1." + token + "@example.com"));
    }
  }

  // ---------------------------------------------------------------- pagination

  @Nested
  class Pagination {

    private void createSeven() {
      for (int i = 1; i <= 7; i++) {
        createUser("%s User %02d".formatted(token, i), "u%d.%s@example.com".formatted(i, token));
      }
    }

    @Test
    void returnsTheJsonServerEnvelope() {
      createSeven();

      list(Map.of("name:contains", token, "_sort", "name", "_page", 2, "_per_page", 3))
          .body("first", equalTo(1))
          .body("prev", equalTo(1))
          .body("next", equalTo(3))
          .body("last", equalTo(3))
          .body("pages", equalTo(3))
          .body("items", equalTo(7))
          .body("data.name", contains(token + " User 04", token + " User 05", token + " User 06"));

      list(Map.of("name:contains", token, "_sort", "name", "_page", 3, "_per_page", 3))
          .body("prev", equalTo(2))
          .body("next", nullValue())
          .body("data.name", contains(token + " User 07"));
    }

    @Test
    void defaultsAndOutOfRangeValuesAreNormalized() {
      createSeven();

      // _per_page defaults to 10.
      list(Map.of("name:contains", token, "_page", 1)).body("pages", equalTo(1)).body("data", hasSize(7));
      // A page past the end is clamped to the last page.
      list(Map.of("name:contains", token, "_sort", "name", "_page", 99, "_per_page", 5))
          .body("data.name", contains(token + " User 06", token + " User 07"))
          .body("prev", equalTo(1))
          .body("next", nullValue());
      // Page 0 becomes 1, and _per_page below 1 becomes 1.
      list(Map.of("name:contains", token, "_page", 0, "_per_page", 0))
          .body("pages", equalTo(7))
          .body("prev", nullValue())
          .body("data", hasSize(1));
    }

    @Test
    void anEmptyResultStillHasOnePage() {
      list(Map.of("name:contains", token, "_page", 1))
          .body("first", equalTo(1))
          .body("last", equalTo(1))
          .body("pages", equalTo(1))
          .body("items", equalTo(0))
          .body("data", empty());
    }
  }

  // ---------------------------------------------------------------- CORS

  @Test
  void allowsCallsFromTheFrontendDevServer() {
    given()
        .header("Origin", "http://localhost:5173")
        .header("Access-Control-Request-Method", "PUT")
        .header("Access-Control-Request-Headers", "content-type")
        .when()
        .options("/users/1")
        .then()
        .statusCode(200)
        .header("Access-Control-Allow-Origin", equalTo("http://localhost:5173"))
        .header("Access-Control-Allow-Methods", containsString("PUT"));

    given()
        .header("Origin", "http://localhost:5173")
        .when()
        .get("/users")
        .then()
        .statusCode(200)
        .header("Access-Control-Allow-Origin", notNullValue());
  }

  @Test
  void healthEndpointIsUp() {
    given().when().get("/q/health/ready").then().statusCode(200).body("status", equalTo("UP"));
  }
}
