package com.minibank.api.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Gives every request a correlation identifier (REQ-070 AC-1). The identifier is taken from the header
 * {@code X-Request-Id} if the caller sent a safe one, otherwise it is generated. It is returned in the same header
 * and put into the logging context, so every log line of the request carries it. At the end of the request one
 * line is logged with the method, the path, the status and the duration; the query string is not logged.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

    /** The name of the header and of the logging context entry. */
    public static final String HEADER = "X-Request-Id";

    /** The logging context key of the request identifier. */
    public static final String MDC_KEY = "requestId";

    /** The logging context key of the signed-in customer. */
    public static final String MDC_CUSTOMER = "customerId";

    /** A safe identifier: letters, digits and dashes, up to 64 characters. It cannot break a log line. */
    private static final Pattern SAFE_ID = Pattern.compile("[A-Za-z0-9-]{1,64}");

    /** The log of the filter. */
    private static final Logger LOG = LoggerFactory.getLogger(RequestIdFilter.class);

    /**
     * Wraps the processing of one request.
     *
     * @param request  the request
     * @param response the response
     * @param chain    the rest of the processing
     * @throws ServletException if the processing fails
     * @throws IOException      if the response cannot be written
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String incoming = request.getHeader(HEADER);
        String requestId = incoming != null && SAFE_ID.matcher(incoming).matches() ? incoming : UUID.randomUUID().toString();
        MDC.put(MDC_KEY, requestId);
        response.setHeader(HEADER, requestId);
        long started = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long millis = (System.nanoTime() - started) / 1_000_000;
            LOG.info("{} {} -> {} in {} ms", request.getMethod(), request.getRequestURI(), response.getStatus(), millis);
            MDC.remove(MDC_KEY);
            MDC.remove(MDC_CUSTOMER);
        }
    }
}
