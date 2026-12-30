package com.minibank.api.web;

import com.minibank.application.auth.AuthService;
import com.minibank.application.auth.LoginResult;
import com.minibank.application.pin.PinService;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The endpoints of sign-in and of the PIN (REQ-001, REQ-004, REQ-005).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** The body of the sign-in request.
     *
     * @param phone    the phone number
     * @param password the password
     */
    public record LoginRequest(String phone, String password) {
        /**
         * Hides the password, so that it cannot reach a log by accident.
         *
         * @return a text without the password
         */
        @Override
        public String toString() {
            return "LoginRequest[phone=" + phone + ", password=****]";
        }
    }

    /** The body of the sign-in response.
     *
     * @param accessToken the token for the following requests
     * @param expiresIn   how many seconds the token stays valid
     * @param pinSet      whether the customer has a PIN
     */
    public record LoginResponse(String accessToken, long expiresIn, boolean pinSet) {
        /**
         * Hides the token, so that it cannot reach a log by accident.
         *
         * @return a text without the token
         */
        @Override
        public String toString() {
            return "LoginResponse[expiresIn=" + expiresIn + ", pinSet=" + pinSet + "]";
        }
    }

    /** The body of the requests that carry a PIN.
     *
     * @param pin the four digits
     */
    public record PinRequest(String pin) {
        /**
         * Hides the PIN, so that it cannot reach a log by accident.
         *
         * @return a text without the digits
         */
        @Override
        public String toString() {
            return "PinRequest[pin=****]";
        }
    }

    /** The sign-in use case. */
    private final AuthService authService;

    /** The PIN use cases. */
    private final PinService pinService;

    /**
     * Creates the controller.
     *
     * @param authService the sign-in use case
     * @param pinService  the PIN use cases
     */
    public AuthController(AuthService authService, PinService pinService) {
        this.authService = authService;
        this.pinService = pinService;
    }

    /**
     * Signs a customer in (REQ-001). This is the only endpoint that does not need a token.
     *
     * @param request the phone number and the password
     * @return the token, its lifetime and whether a PIN is set
     */
    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        LoginResult result = authService.login(request.phone(), request.password());
        return new LoginResponse(result.accessToken(), result.expiresIn(), result.pinSet());
    }

    /**
     * Creates the PIN of the signed-in customer (REQ-004).
     *
     * @param customerId the customer from the token
     * @param request    the four digits
     * @return the response 204 without a body
     */
    @PostMapping("/pin")
    public ResponseEntity<Void> createPin(@RequestAttribute(AuthInterceptor.CUSTOMER_ID) UUID customerId,
                                          @RequestBody PinRequest request) {
        pinService.create(customerId, request.pin());
        return ResponseEntity.noContent().build();
    }

    /**
     * Verifies the PIN of the signed-in customer (REQ-005).
     *
     * @param customerId the customer from the token
     * @param request    the four digits
     * @return the response 204 without a body if the PIN is correct
     */
    @PostMapping("/pin/verify")
    public ResponseEntity<Void> verifyPin(@RequestAttribute(AuthInterceptor.CUSTOMER_ID) UUID customerId,
                                          @RequestBody PinRequest request) {
        pinService.verify(customerId, request.pin());
        return ResponseEntity.noContent().build();
    }
}
