package jp.co.monocrea.user;

import io.quarkus.test.junit.QuarkusIntegrationTest;

/**
 * Integration test: runs every test of {@link UserResourceTest} with REST Assured against the
 * packaged application (target/quarkus-app/quarkus-run.jar), started as a separate process and
 * connected to a PostgreSQL container from Quarkus Dev Services.
 *
 * <p>Run with {@code ./mvnw verify}.
 */
@QuarkusIntegrationTest
class UserResourceIT extends UserResourceTest {}
