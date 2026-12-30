package com.minibank.qa.api.support;

import static io.restassured.RestAssured.given;

import com.minibank.qa.common.TestConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Small helpers that keep the API tests short: the base request and the sign-in.
 */
public final class Api {

    /** Prevents instantiation of this utility class. */
    private Api() {
    }

    /**
     * Starts a JSON request to the backend without a token.
     *
     * @return the request specification
     */
    public static RequestSpecification request() {
        return given()
                .baseUri(TestConfig.backendUrl())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    /**
     * Starts a JSON request to the backend with an access token.
     *
     * @param token the access token
     * @return the request specification
     */
    public static RequestSpecification request(String token) {
        return request().header("Authorization", "Bearer " + token);
    }

    /**
     * Builds a flat JSON object from pairs of names and values. The tests do not need a JSON library for it.
     *
     * @param pairs the names and values in turn: name1, value1, name2, value2, ...
     * @return the JSON text, for example {@code {"pin":"1234"}}
     * @throws IllegalArgumentException if the number of arguments is odd
     */
    public static String json(String... pairs) {
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("Names and values must come in pairs");
        }
        StringBuilder text = new StringBuilder("{");
        for (int i = 0; i < pairs.length; i += 2) {
            if (i > 0) {
                text.append(',');
            }
            text.append(quote(pairs[i])).append(':').append(quote(pairs[i + 1]));
        }
        return text.append('}').toString();
    }

    /**
     * Writes a text as a JSON string.
     *
     * @param value the text
     * @return the text in quotes with the special characters escaped
     */
    private static String quote(String value) {
        return '"' + value.replace("\\", "\\\\").replace("\"", "\\\"") + '"';
    }

    /**
     * Sends a sign-in request and returns the raw response.
     *
     * @param phone    the phone number
     * @param password the password
     * @return the response
     */
    public static Response loginRaw(String phone, String password) {
        return request().body(json("phone", phone, "password", password)).post("/api/auth/login");
    }

    /**
     * Signs a seeded customer in and returns the access token.
     *
     * @param phone the phone number of a customer from {@link Users}
     * @return the access token
     */
    public static String login(String phone) {
        return loginRaw(phone, Users.PASSWORD).then().statusCode(200).extract().path("accessToken");
    }

    /**
     * Sends a PIN verification and returns the raw response.
     *
     * @param token the access token
     * @param pin   the PIN to verify
     * @return the response
     */
    public static Response verifyPin(String token, String pin) {
        return request(token).body(json("pin", pin)).post("/api/auth/pin/verify");
    }
}
