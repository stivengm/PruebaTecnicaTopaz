package com.example.supportorders.api.error;

import com.example.supportorders.application.DuplicateActiveOrderException;
import com.example.supportorders.application.OrderNotFoundException;
import com.example.supportorders.domain.InvalidStatusTransitionException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public record FieldError(String field, String message) {
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new FieldError(fe.getField(), fe.getDefaultMessage()))
                .toList();
        return validationProblem(errors, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        List<FieldError> errors = ex.getConstraintViolations().stream()
                .map(v -> new FieldError(lastNode(v.getPropertyPath().toString()), v.getMessage()))
                .toList();
        return validationProblem(errors, request);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ProblemDetail handleMethodValidation(HandlerMethodValidationException ex, HttpServletRequest request) {
        List<FieldError> errors = ex.getParameterValidationResults().stream()
                .flatMap(r -> r.getResolvableErrors().stream()
                        .map(e -> new FieldError(r.getMethodParameter().getParameterName(), e.getDefaultMessage())))
                .toList();
        return validationProblem(errors, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        if (ex.getCause() instanceof InvalidFormatException ife && ife.getTargetType() != null
                && ife.getTargetType().isEnum()) {
            String allowed = Arrays.stream(ife.getTargetType().getEnumConstants())
                    .map(Object::toString).collect(Collectors.joining(", "));
            return validationProblem(List.of(new FieldError(fieldPath(ife),
                    "must be one of [" + allowed + "]")), request);
        }
        if (ex.getCause() instanceof MismatchedInputException mie && !mie.getPath().isEmpty()) {
            return validationProblem(List.of(new FieldError(fieldPath(mie), "has an invalid type")), request);
        }
        log.warn("Malformed request path={}", request.getRequestURI());
        return problem(HttpStatus.BAD_REQUEST, "Malformed request", ErrorCode.MALFORMED_REQUEST,
                "Request body is missing or is not valid JSON", request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String message = ex.getRequiredType() != null && ex.getRequiredType().isEnum()
                ? "must be one of " + Arrays.toString(ex.getRequiredType().getEnumConstants())
                : "has an invalid value";
        return validationProblem(List.of(new FieldError(ex.getName(), message)), request);
    }

    @ExceptionHandler(OrderNotFoundException.class)
    ProblemDetail handleNotFound(OrderNotFoundException ex, HttpServletRequest request) {
        log.info("Support order not found id={}", ex.getOrderId());
        return problem(HttpStatus.NOT_FOUND, "Support order not found", ErrorCode.ORDER_NOT_FOUND,
                ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateActiveOrderException.class)
    ProblemDetail handleDuplicate(DuplicateActiveOrderException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Duplicate active order", ErrorCode.DUPLICATE_ACTIVE_ORDER,
                ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    ProblemDetail handleInvalidTransition(InvalidStatusTransitionException ex, HttpServletRequest request) {
        log.warn("Rejected status transition path={} from={} to={}", request.getRequestURI(), ex.getFrom(), ex.getTo());
        ProblemDetail pd = problem(HttpStatus.CONFLICT, "Invalid status transition",
                ErrorCode.INVALID_STATUS_TRANSITION, ex.getMessage(), request);
        pd.setProperty("currentStatus", ex.getFrom());
        pd.setProperty("requestedStatus", ex.getTo());
        pd.setProperty("allowedTransitions", ex.getAllowed().stream().sorted().toList());
        return pd;
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail handleOptimisticLock(ObjectOptimisticLockingFailureException ex, HttpServletRequest request) {
        log.warn("Concurrent modification path={}", request.getRequestURI());
        return problem(HttpStatus.CONFLICT, "Concurrent modification", ErrorCode.CONCURRENT_MODIFICATION,
                "The order was modified by another request. Reload and try again.", request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        log.warn("Rejected request path={} reason={}", request.getRequestURI(), ex.getMessage());
        return problem(HttpStatus.BAD_REQUEST, "Invalid request", ErrorCode.ERROR_VALIDATION,
                ex.getMessage(), request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ProblemDetail handleNoResource(NoResourceFoundException ex, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "Resource not found", ErrorCode.NOT_FOUND,
                "No endpoint " + request.getMethod() + " " + request.getRequestURI(), request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ProblemDetail handleMethodNotSupported(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return problem(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed", ErrorCode.METHOD_NOT_ALLOWED,
                ex.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error path={}", request.getRequestURI(), ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error", ErrorCode.ERR_INTERNAL,
                "An unexpected error occurred", request);
    }

    private ProblemDetail validationProblem(List<FieldError> errors, HttpServletRequest request) {
        log.info("Validation failed path={} fields={}", request.getRequestURI(),
                errors.stream().map(FieldError::field).toList());
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Validation failed", ErrorCode.ERROR_VALIDATION,
                "One or more fields are invalid", request);
        pd.setProperty("errors", errors);
        return pd;
    }

    private static ProblemDetail problem(HttpStatus status, String title, ErrorCode code, String detail,
                                         HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setProperties(new java.util.LinkedHashMap<>(Map.of("code", code.name(), "timestamp", Instant.now())));
        return pd;
    }

    private static String fieldPath(MismatchedInputException ex) {
        return ex.getPath().stream()
                .map(ref -> ref.getFieldName() != null ? ref.getFieldName() : "[" + ref.getIndex() + "]")
                .collect(Collectors.joining("."));
    }

    private static String lastNode(String path) {
        int idx = path.lastIndexOf('.');
        return idx >= 0 ? path.substring(idx + 1) : path;
    }
}
