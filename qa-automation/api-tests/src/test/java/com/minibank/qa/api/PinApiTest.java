package com.minibank.qa.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

import com.minibank.qa.api.support.Api;
import com.minibank.qa.api.support.Users;
import com.minibank.qa.common.Requirement;
import io.restassured.response.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tests of the PIN endpoints (REQ-004, REQ-005, REQ-006). The tests tagged {@code stateful} change a customer for
 * good (a PIN is created or locked), so they need a fresh database: make down, make up.
 */
@Tag("api")
class PinApiTest {

    /** REQ-005 AC-3: a customer without a PIN gets 409 PIN_NOT_SET. */
    @Test
    @Requirement(id = "REQ-005", criteria = "AC-3")
    void verifyWithoutAPinIsPinNotSet() {
        Api.verifyPin(Api.login(Users.NURSULTAN), Users.PIN).then()
                .statusCode(409)
                .body("code", equalTo("PIN_NOT_SET"));
    }

    /** REQ-005 AC-1: the correct PIN is answered with 204. */
    @Test
    @Requirement(id = "REQ-005", criteria = "AC-1")
    void theCorrectPinIsAccepted() {
        Api.verifyPin(Api.login(Users.AIGERIM), Users.PIN).then().statusCode(204);
    }

    /** REQ-004 AC-2: a PIN that is not four digits is 400 with the field name; nothing is created. */
    @Test
    @Tag("stateful")
    @Requirement(id = "REQ-004", criteria = "AC-2")
    void aMalformedPinIsAValidationError() {
        String token = Api.login(Users.ASEL);
        for (String bad : new String[] {"123", "12345", "12a4", ""}) {
            Api.request(token).body(Api.json("pin", bad)).post("/api/auth/pin").then()
                    .statusCode(400)
                    .body("code", equalTo("VALIDATION_ERROR"))
                    .body("details.field", equalTo("pin"));
        }
        Api.verifyPin(token, Users.PIN).then().statusCode(409).body("code", equalTo("PIN_NOT_SET"));
    }

    /** REQ-004 AC-1, AC-3: a PIN is created once; a second creation is 409 and keeps the first PIN. */
    @Test
    @Tag("stateful")
    @Requirement(id = "REQ-004", criteria = "AC-1")
    void aPinIsCreatedOnceAndNotChanged() {
        String token = Api.login(Users.ASEL);

        Api.request(token).body(Api.json("pin", Users.PIN)).post("/api/auth/pin").then().statusCode(204);

        Api.request(token).body(Api.json("pin", "9999")).post("/api/auth/pin").then()
                .statusCode(409)
                .body("code", equalTo("PIN_ALREADY_SET"));
        Api.verifyPin(token, Users.PIN).then().statusCode(204);

        Api.loginRaw(Users.ASEL, Users.PASSWORD).then().statusCode(200).body("pinSet", equalTo(true));
    }

    /**
     * REQ-006 AC-1, AC-2: the first and second wrong entries show 2 and 1 attempts left, the third locks, and the
     * correct PIN is refused while the lock lasts.
     */
    @Test
    @Tag("stateful")
    @Requirement(id = "REQ-006", criteria = "AC-1")
    void theThirdWrongEntryLocksThePin() {
        String token = Api.login(Users.ULIANA);

        Api.verifyPin(token, "0000").then().statusCode(422)
                .body("code", equalTo("PIN_INVALID")).body("details.attemptsLeft", equalTo(2));
        Api.verifyPin(token, "0000").then().statusCode(422)
                .body("code", equalTo("PIN_INVALID")).body("details.attemptsLeft", equalTo(1));
        Api.verifyPin(token, "0000").then().statusCode(423)
                .body("code", equalTo("PIN_LOCKED"));

        Api.verifyPin(token, Users.PIN).then().statusCode(423)
                .body("code", equalTo("PIN_LOCKED"));
    }

    /**
     * REQ-006 AC-5: when ten wrong entries arrive at once, only the first three are evaluated: two are answered
     * PIN_INVALID and the rest are PIN_LOCKED. Afterwards even the correct PIN is refused.
     *
     * @throws Exception if a request thread fails
     */
    @Test
    @Tag("stateful")
    @Requirement(id = "REQ-006", criteria = "AC-5")
    void tenConcurrentWrongEntriesAreEvaluatedOnlyUpToTheLimit() throws Exception {
        String token = Api.login(Users.ARMAN);
        int requests = 10;

        ExecutorService pool = Executors.newFixedThreadPool(requests);
        try {
            List<Callable<Response>> calls = new ArrayList<>();
            for (int i = 0; i < requests; i++) {
                calls.add(() -> Api.verifyPin(token, "0000"));
            }
            List<Future<Response>> futures = pool.invokeAll(calls);

            int invalid = 0;
            int locked = 0;
            for (Future<Response> future : futures) {
                Response response = future.get();
                if (response.statusCode() == 422) {
                    invalid++;
                } else if (response.statusCode() == 423) {
                    locked++;
                }
            }
            assertThat(invalid).isEqualTo(2);
            assertThat(locked).isEqualTo(requests - 2);
        } finally {
            pool.shutdownNow();
        }

        Api.verifyPin(token, Users.PIN).then().statusCode(423).body("code", equalTo("PIN_LOCKED"));
    }
}
