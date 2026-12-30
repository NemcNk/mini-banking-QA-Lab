package com.minibank.qa.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

import com.minibank.qa.api.support.Api;
import com.minibank.qa.api.support.Users;
import com.minibank.qa.common.Requirement;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tests of the list of accounts (REQ-007, REQ-008). They only read, so they can be repeated.
 */
@Tag("api")
class AccountsApiTest {

    /** REQ-008 AC-1, AC-2: the account has id, the masked number, the currency and the balance in minor units. */
    @Test
    @Requirement(id = "REQ-008", criteria = "AC-1")
    void theAccountHasTheAgreedFields() {
        Api.request(Api.login(Users.AIGERIM)).get("/api/accounts").then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].id", notNullValue())
                .body("[0].maskedNumber", equalTo("************0002"))
                .body("[0].currency", equalTo("KZT"))
                .body("[0].balanceMinor", equalTo(500000));
    }

    /** REQ-008 AC-2: the full account number does not appear anywhere in the response. */
    @Test
    @Requirement(id = "REQ-008", criteria = "AC-2")
    void theFullAccountNumberIsNeverReturned() {
        String body = Api.request(Api.login(Users.AIGERIM)).get("/api/accounts").asString();

        org.assertj.core.api.Assertions.assertThat(body.contains("4000000000000002")).isFalse();
        org.assertj.core.api.Assertions.assertThat(body.contains("accountNumber")).isFalse();
    }

    /** REQ-007, REQ-008 AC-1: a customer sees only their own account. */
    @Test
    @Requirement(id = "REQ-008", criteria = "AC-1")
    void aCustomerSeesOnlyTheirOwnAccounts() {
        Api.request(Api.login(Users.NURSULTAN)).get("/api/accounts").then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].maskedNumber", equalTo("************0001"))
                .body("[0].balanceMinor", equalTo(1000000))
                .body("[0].maskedNumber", not(containsString("0002")));
    }

    /** REQ-008 AC-4: a customer without accounts gets 200 and an empty list. */
    @Test
    @Requirement(id = "REQ-008", criteria = "AC-4")
    void aCustomerWithoutAccountsGetsAnEmptyList() {
        Api.request(Api.login(Users.YULIA)).get("/api/accounts").then()
                .statusCode(200)
                .body("$", empty());
    }
}
