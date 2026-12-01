package com.workouthub.common.web;

import com.workouthub.common.error.ConflictException;
import com.workouthub.common.error.InvalidRequestException;
import com.workouthub.common.error.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Turns every error into an RFC 9457 "Problem Details" JSON body:
 *
 * <pre>{@code
 * { "type": "about:blank", "title": "Not Found", "status": 404,
 *   "detail": "Workout 1b2c... not found", "instance": "/api/v1/workouts/1b2c...",
 *   "code": "not_found" }
 * }</pre>
 *
 * <p>{@code code} is a stable, machine-readable string that clients can switch on;
 * {@code detail} is for humans and may change wording at any time.
 *
 * <p>Extending {@link ResponseEntityExceptionHandler} gives us correct handling of all of
 * Spring MVC's own exceptions (unsupported media type, missing parameter, unreadable JSON...).
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Pattern CAMEL_CASE_BOUNDARY = Pattern.compile("([a-z0-9])([A-Z])");

    @ExceptionHandler(ResourceNotFoundException.class)
    ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, ErrorCode.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    ProblemDetail handleConflict(ConflictException ex) {
        return problem(HttpStatus.CONFLICT, ErrorCode.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(InvalidRequestException.class)
    ProblemDetail handleInvalidRequest(InvalidRequestException ex) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, ErrorCode.INVALID_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(BadCredentialsException.class)
    ProblemDetail handleBadCredentials() {
        return problem(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_CREDENTIALS, "Invalid username/email or password.");
    }

    @ExceptionHandler(AuthenticationException.class)
    ProblemDetail handleAuthentication() {
        return problem(HttpStatus.UNAUTHORIZED, ErrorCode.UNAUTHENTICATED, "Authentication is required to access this resource.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail handleAccessDenied() {
        return problem(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, "You are not allowed to perform this action.");
    }

    /** A database constraint caught something the service layer did not (e.g. a race on a unique key). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, ErrorCode.CONFLICT, "The request conflicts with existing data.");
    }

    /** Last resort. Never leak internals (SQL, stack traces) to the client; log them instead. */
    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR, "An unexpected error occurred.");
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        var fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldViolation(toJsonPath(error.getField()), error.getDefaultMessage()))
                .toList();
        var body = problem(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_FAILED, "The request contains invalid fields.");
        body.setProperty("errors", fieldErrors);
        return handleExceptionInternal(ex, body, headers, HttpStatus.BAD_REQUEST, request);
    }

    /**
     * Validation reports Java property paths ({@code exercises[0].weightKg}); clients only know
     * the JSON names ({@code exercises[0].weight_kg}), so translate.
     */
    static String toJsonPath(String javaPath) {
        return CAMEL_CASE_BOUNDARY.matcher(javaPath).replaceAll("$1_$2").toLowerCase(Locale.ROOT);
    }

    private static ProblemDetail problem(HttpStatus status, ErrorCode code, String detail) {
        var problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("code", code.value());
        return problem;
    }

    /** One invalid field in a request body, e.g. {@code exercises[0].sets[1].weight_kg}. */
    public record FieldViolation(String field, @Nullable String message) {
    }

    /** Stable error codes. Clients may rely on these; never rename an existing one. */
    enum ErrorCode {
        VALIDATION_FAILED("validation_failed"),
        INVALID_REQUEST("invalid_request"),
        INVALID_CREDENTIALS("invalid_credentials"),
        UNAUTHENTICATED("unauthenticated"),
        FORBIDDEN("forbidden"),
        NOT_FOUND("not_found"),
        CONFLICT("conflict"),
        INTERNAL_ERROR("internal_error");

        private final String value;

        ErrorCode(String value) {
            this.value = value;
        }

        String value() {
            return value;
        }
    }
}
