package com.minibank.api.web;

import com.minibank.domain.error.DomainException;
import com.minibank.domain.error.ErrorCode;
import jakarta.servlet.ServletException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Turns every exception into an error response of one format (REQ-071): the fields code, message and details,
 * with the HTTP status of the catalog. An unexpected error is answered without a stack trace and without internal
 * details (REQ-071 AC-3); the stack trace goes to the log only.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** The log of the handler. The request identifier is added to every line by the logging configuration. */
    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /**
     * Handles a business error.
     *
     * @param e the error
     * @return the response with the status of the code
     */
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiError> handleDomain(DomainException e) {
        LOG.info("Request refused: code={}", e.code());
        return ResponseEntity.status(ErrorStatus.of(e.code()))
                .body(new ApiError(e.code().name(), e.getMessage(), e.details()));
    }

    /**
     * Handles a body that is missing or is not valid JSON.
     *
     * @param e the error
     * @return the response 400 VALIDATION_ERROR with {@code details.field = body}
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableBody(HttpMessageNotReadableException e) {
        LOG.info("Request refused: the body is missing or is not valid JSON");
        return ResponseEntity.badRequest().body(new ApiError(ErrorCode.VALIDATION_ERROR.name(),
                "The request body is missing or is not valid JSON", Map.of("field", "body")));
    }

    /**
     * Handles a path that does not exist.
     *
     * @param e the error
     * @return the response 404 NOT_FOUND
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNoResource(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError(ErrorCode.NOT_FOUND.name(), "The resource is not found", Map.of()));
    }

    /**
     * Handles the other errors of the web framework, for example a wrong method or a wrong content type.
     * Such errors are outside the catalog; they keep their HTTP status and use the code VALIDATION_ERROR.
     *
     * @param e the error
     * @return the response
     */
    @ExceptionHandler(ServletException.class)
    public ResponseEntity<ApiError> handleServlet(ServletException e) {
        HttpStatusCode status = e instanceof ErrorResponse response ? response.getStatusCode() : HttpStatus.BAD_REQUEST;
        LOG.info("Request refused by the web framework: status={}", status.value());
        return ResponseEntity.status(status).body(new ApiError(ErrorCode.VALIDATION_ERROR.name(),
                "The request is not valid", Map.of("field", "request")));
    }

    /**
     * Handles everything else: an unexpected error.
     *
     * @param e the error
     * @return the response 500 INTERNAL_ERROR without internal details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception e) {
        LOG.error("Unexpected error", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiError(
                ErrorCode.INTERNAL_ERROR.name(), "An unexpected error occurred", Map.of()));
    }
}
