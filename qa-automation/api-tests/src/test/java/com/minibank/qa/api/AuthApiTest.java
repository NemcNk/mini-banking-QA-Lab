package com.minibank.qa.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.notNullValue;

import com.minibank.qa.api.support.Api;
import com.minibank.qa.api.support.Users;
import com.minibank.qa.common.Requirement;
import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tests of the sign-in endpoint (EPIC-01): the answers, the format of errors and the sign-in lock.
 */
@Tag("api")
class AuthApiTest {

    /** REQ-001 AC-1: a correct sign-in returns the token, its lifetime of 900 seconds and pinSet. */
    @Test
    @Requirement(id = "REQ-001", criteria = "AC-1")
    void signInReturnsTokenLifetimeAndPinSet() {
        Api.loginRaw(Users.NURSULTAN, Users.PASSWORD).then()
                .statusCode(200)
                .body("accessToken", notNullValue())
                .body("expiresIn", equalTo(900))
                .body("pinSet", equalTo(false));

        Api.loginRaw(Users.AIGERIM, Users.PASSWORD).then()
                .statusCode(200)
                .body("pinSet", equalTo(true));
    }

    /** REQ-001 AC-2: a wrong password and an unknown phone number give the same answer. */
    @Test
    @Requirement(id = "REQ-001", criteria = "AC-2")
    void wrongPasswordAndUnknownPhoneGiveTheSameAnswer() {
        Response wrongPassword = Api.loginRaw(Users.NURSULTAN, "not-the-password");
        Response unknownPhone = Api.loginRaw("+77019999999", Users.PASSWORD);

        assertThat(wrongPassword.statusCode()).isEqualTo(401);
        assertThat(unknownPhone.statusCode()).isEqualTo(401);
        assertThat(wrongPassword.path("code").toString()).isEqualTo("INVALID_CREDENTIALS");
        assertThat(unknownPhone.path("code").toString()).isEqualTo("INVALID_CREDENTIALS");
        assertThat(unknownPhone.path("message").toString()).isEqualTo(wrongPassword.path("message").toString());
    }

    /** REQ-001 AC-3: a malformed phone number or a missing password is 400 with the field name. */
    @Test
    @Requirement(id = "REQ-001", criteria = "AC-3")
    void malformedInputIsAValidationErrorWithTheFieldName() {
        Api.request().body(Api.json("phone", "abc", "password", Users.PASSWORD)).post("/api/auth/login").then()
                .statusCode(400)
                .body("code", equalTo("VALIDATION_ERROR"))
                .body("details.field", equalTo("phone"));

        Api.request().body(Api.json("phone", Users.NURSULTAN)).post("/api/auth/login").then()
                .statusCode(400)
                .body("code", equalTo("VALIDATION_ERROR"))
                .body("details.field", equalTo("password"));
    }

    /** REQ-071 AC-3 and the body check: a body that is not JSON is 400 VALIDATION_ERROR, not 500. */
    @Test
    @Requirement(id = "REQ-071", criteria = "AC-4")
    void aBodyThatIsNotJsonIsAValidationError() {
        Api.request().body("this is not json").post("/api/auth/login").then()
                .statusCode(400)
                .body("code", equalTo("VALIDATION_ERROR"));
    }

    /** REQ-001 AC-5: neither the password nor a hash is returned in any response. */
    @Test
    @Requirement(id = "REQ-001", criteria = "AC-5")
    void noResponseContainsThePasswordOrAHash() {
        String success = Api.loginRaw(Users.NURSULTAN, Users.PASSWORD).asString();
        String failure = Api.loginRaw(Users.NURSULTAN, "not-the-password").asString();

        for (String body : new String[] {success, failure}) {
            assertThat(body.contains(Users.PASSWORD)).isFalse();
            assertThat(body.contains("not-the-password")).isFalse();
            assertThat(body.contains("$2")).isFalse();
            assertThat(body.toLowerCase().contains("hash")).isFalse();
        }
    }

    /** REQ-071 AC-1: an error response has the fields code, message and details. */
    @Test
    @Requirement(id = "REQ-071", criteria = "AC-1")
    void anErrorResponseHasCodeMessageAndDetails() {
        Api.loginRaw(Users.NURSULTAN, "not-the-password").then()
                .statusCode(401)
                .body("$", hasKey("code"))
                .body("$", hasKey("message"))
                .body("$", hasKey("details"));
    }

    /** REQ-070 AC-1: every response has an X-Request-Id; a safe identifier sent by the caller is returned as it is. */
    @Test
    @Requirement(id = "REQ-070", criteria = "AC-1")
    void everyResponseCarriesTheRequestId() {
        String generated = Api.loginRaw(Users.NURSULTAN, Users.PASSWORD).header("X-Request-Id");
        assertThat(generated).isNotBlank();

        String echoed = Api.request().header("X-Request-Id", "qa-trace-12345")
                .body(Api.json("phone", Users.NURSULTAN, "password", Users.PASSWORD))
                .post("/api/auth/login").header("X-Request-Id");
        assertThat(echoed).isEqualTo("qa-trace-12345");

        String replaced = Api.request().header("X-Request-Id", "bad id with spaces")
                .body(Api.json("phone", Users.NURSULTAN, "password", Users.PASSWORD))
                .post("/api/auth/login").header("X-Request-Id");
        assertThat(replaced).isNotEqualTo("bad id with spaces");
    }

    /**
     * REQ-002 AC-1: the fifth failed attempt is still answered 401, the next one is 423 even with the correct
     * password. The customer stays locked for 30 minutes, so the test needs a fresh database (make down, make up).
     */
    @Test
    @Tag("stateful")
    @Requirement(id = "REQ-002", criteria = "AC-1")
    void afterFiveFailedAttemptsTheAccountIsLocked() {
        for (int i = 1; i <= 5; i++) {
            Api.loginRaw(Users.MADINA, "not-the-password").then()
                    .statusCode(401)
                    .body("code", equalTo("INVALID_CREDENTIALS"));
        }

        Api.loginRaw(Users.MADINA, Users.PASSWORD).then()
                .statusCode(423)
                .body("code", equalTo("ACCOUNT_LOCKED"));
    }
}
