package com.minibank.api.web;

import java.util.Map;

/**
 * The body of every error response (REQ-071): a code from the catalog, a message and details.
 *
 * @param code    the code from the error catalog (SRS Appendix B)
 * @param message a short explanation for a person
 * @param details extra information for programs, for example {@code field}; empty if there is none
 */
public record ApiError(String code, String message, Map<String, Object> details) {
}
