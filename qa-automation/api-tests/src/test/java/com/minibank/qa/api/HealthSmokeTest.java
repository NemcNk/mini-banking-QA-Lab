package com.minibank.qa.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import com.minibank.qa.common.Requirement;
import com.minibank.qa.common.TestConfig;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * The first test of the project: the system is up. If this fails, nothing else is worth running.
 * Smoke test that verifies the backend application is running and accessible.
 *
 * <p>This test performs a health check against the Spring Boot Actuator endpoint.
 * It verifies that the backend responds with HTTP 200 and reports its status as UP.
 *
 * <p>As a smoke test, it provides an initial check of backend availability
 * before executing other tests.
 */
@Tag("smoke")
class HealthSmokeTest {

    /**
     * Verifies that the backend reports its health status as UP.
     *
     * <p>Sends a GET request to the {@code /actuator/health} endpoint
     * and checks the following conditions:
     *
     * <ul>
     *     <li>HTTP response status is {@code 200 OK}.</li>
     *     <li>Response body contains {@code "status": "UP"}.</li>
     * </ul>
     *
     * @see TestConfig#backendUrl()
     */
    @Test
    @Requirement(id = "REQ-070", criteria = "AC-4")
    void backendReportsItIsUp() {
        given()
                .baseUri(TestConfig.backendUrl())
        .when()
                .get("/actuator/health")
        .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }
}
