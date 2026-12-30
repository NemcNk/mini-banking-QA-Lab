package com.minibank.qa.api;

import static org.hamcrest.Matchers.equalTo;

import com.minibank.qa.api.support.Api;
import com.minibank.qa.api.support.Users;
import com.minibank.qa.common.Requirement;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tests of the protection of the API by the access token (REQ-003, REQ-073).
 * The expiry of a token after 15 minutes is covered by the unit test of the token service, because it needs a clock.
 */
@Tag("api")
class TokenApiTest {

    /** REQ-003 AC-1: a request without a token is 401 UNAUTHORIZED. */
    @Test
    @Requirement(id = "REQ-003", criteria = "AC-1")
    void aRequestWithoutATokenIsUnauthorized() {
        Api.request().get("/api/accounts").then()
                .statusCode(401)
                .body("code", equalTo("UNAUTHORIZED"));
    }

    /** REQ-003 AC-1: a malformed token is 401 UNAUTHORIZED. */
    @Test
    @Requirement(id = "REQ-003", criteria = "AC-1")
    void aMalformedTokenIsUnauthorized() {
        Api.request("not-a-token").get("/api/accounts").then()
                .statusCode(401)
                .body("code", equalTo("UNAUTHORIZED"));

        Api.request().header("Authorization", "Basic abc").get("/api/accounts").then()
                .statusCode(401)
                .body("code", equalTo("UNAUTHORIZED"));
    }

    /** REQ-003 AC-1: a token with a changed signature is 401 UNAUTHORIZED. */
    @Test
    @Requirement(id = "REQ-003", criteria = "AC-1")
    void aTamperedTokenIsUnauthorized() {
        String token = Api.login(Users.NURSULTAN);
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("AA") ? "BB" : "AA");

        Api.request(tampered).get("/api/accounts").then()
                .statusCode(401)
                .body("code", equalTo("UNAUTHORIZED"));
    }

    /** REQ-003 AC-3: the PIN endpoints are protected too. */
    @Test
    @Requirement(id = "REQ-003", criteria = "AC-1")
    void thePinEndpointsNeedAToken() {
        Api.request().body("{\"pin\":\"1234\"}").post("/api/auth/pin/verify").then().statusCode(401);
        Api.request().body("{\"pin\":\"1234\"}").post("/api/auth/pin").then().statusCode(401);
    }

    /** REQ-073 AC-2: a token in the address is not accepted. */
    @Test
    @Requirement(id = "REQ-073", criteria = "AC-2")
    void aTokenInTheAddressIsNotAccepted() {
        String token = Api.login(Users.NURSULTAN);

        Api.request().queryParam("access_token", token).get("/api/accounts").then()
                .statusCode(401)
                .body("code", equalTo("UNAUTHORIZED"));
    }
}
