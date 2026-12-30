package com.minibank.api.web;

import com.minibank.application.port.TokenService;
import com.minibank.domain.error.DomainException;
import com.minibank.domain.error.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Requires a valid access token for every request it is applied to (REQ-003). The token is read only from the header
 * {@code Authorization: Bearer ...}; a token in the address is never looked at (REQ-073 AC-2). On success the
 * identifier of the customer is stored in the request, so every controller works on behalf of the token owner.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    /** The name of the request attribute that holds the identifier of the customer. */
    public static final String CUSTOMER_ID = "customerId";

    /** The start of the header value. */
    private static final String PREFIX = "bearer ";

    /** Checks the tokens. */
    private final TokenService tokens;

    /**
     * Creates the interceptor.
     *
     * @param tokens the service that checks tokens
     */
    public AuthInterceptor(TokenService tokens) {
        this.tokens = tokens;
    }

    /**
     * Checks the token before the controller is called.
     *
     * @param request  the request
     * @param response the response
     * @param handler  the controller method
     * @return {@code true}: the request may go on
     * @throws DomainException UNAUTHORIZED or TOKEN_EXPIRED if the token is missing, wrong or out of date
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.toLowerCase(Locale.ROOT).startsWith(PREFIX)) {
            throw new DomainException(ErrorCode.UNAUTHORIZED, "A valid access token is required");
        }
        String token = header.substring(PREFIX.length()).trim();
        if (token.isEmpty()) {
            throw new DomainException(ErrorCode.UNAUTHORIZED, "A valid access token is required");
        }
        UUID customerId = tokens.authenticate(token);
        request.setAttribute(CUSTOMER_ID, customerId);
        MDC.put(RequestIdFilter.MDC_CUSTOMER, customerId.toString());
        return true;
    }
}
