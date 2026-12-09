package com.example.productmanager.common.exception;

import com.example.productmanager.common.exception.dto.ErrorResponse;
import jakarta.persistence.OptimisticLockException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.*;
import org.springframework.lang.Nullable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    // Handle Spring MVC exceptions
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            @Nullable Object body,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        ErrorResponse response = buildErrorResponse(
                status,
                resolveMessage(ex, body, status),
                extractPath(request)
        );

        return super.handleExceptionInternal(ex, response, headers, status, request);
    }

    // Handle custom exceptions
    @ExceptionHandler({
            ResourceNotFoundException.class,
            DuplicateResourceException.class,
            BusinessException.class
    })
    public ResponseEntity<ErrorResponse> handleBusinessException(
            Exception ex,
            WebRequest request
    ) {
        HttpStatus status;
        if (ex instanceof DuplicateResourceException) {
            status = HttpStatus.CONFLICT;
        } else if (ex instanceof ResourceNotFoundException) {
            status = HttpStatus.NOT_FOUND;
        } else {
            status = HttpStatus.BAD_REQUEST;
        }

        ErrorResponse response = buildErrorResponse(
                status,
                ex.getMessage(),
                extractPath(request)
        );

        return ResponseEntity.status(status).body(response);
    }

    // Handle authentication & authorization exceptions
    @ExceptionHandler({
            AccessDeniedException.class,
            AuthenticationException.class,
            InvalidTokenException.class
    })
    public ResponseEntity<ErrorResponse> handleAuthException(
            Exception ex,
            WebRequest request
    ) {
        HttpStatus status;
        String message;
        if (ex instanceof AuthenticationException ||
                ex instanceof InvalidTokenException
        ) {
            status = HttpStatus.UNAUTHORIZED;
            message = "Authentication failed";
        } else {
            status = HttpStatus.FORBIDDEN;
            message = "Access denied";
        }

        ErrorResponse response = buildErrorResponse(
                status,
                message,
                extractPath(request)
        );

        return ResponseEntity.status(status).body(response);
    }

    // Handle database exceptions
    @ExceptionHandler({
            PropertyReferenceException.class,
            ObjectOptimisticLockingFailureException.class,
            OptimisticLockException.class,
            DataIntegrityViolationException.class
    })
    public ResponseEntity<ErrorResponse> handleDatabaseException(
            Exception ex,
            WebRequest request
    ) {
        HttpStatus status;
        String message;

        if (ex instanceof PropertyReferenceException pre) {
            status = HttpStatus.BAD_REQUEST;
            message = "Invalid sort property: " + pre.getPropertyName();
        } else if (ex instanceof ObjectOptimisticLockingFailureException
                || ex instanceof jakarta.persistence.OptimisticLockException) {
            status = HttpStatus.CONFLICT;
            message = "Data was updated or deleted by another transaction";
        } else {
            status = HttpStatus.CONFLICT;
            message = "Data integrity constraint violation";
            log.error("Data conflict", ex);
        }

        ErrorResponse response = buildErrorResponse(
                status,
                message,
                extractPath(request)
        );
        return ResponseEntity.status(status).body(response);
    }

    // Handle unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
            Exception ex,
            WebRequest request
    ) {
        log.error("Unexpected error occurred", ex);

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        ErrorResponse response = buildErrorResponse(
                status,
                "An unexpected error occurred",
                extractPath(request)
        );

        return ResponseEntity.status(status).body(response);
    }

    // Helper methods
    private String resolveMessage(
            Exception ex,
            @Nullable Object body,
            HttpStatusCode status
    ) {
        if (ex instanceof MethodArgumentNotValidException manv) {
            return manv.getBindingResult().getFieldErrors().stream()
                    .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                    .collect(Collectors.joining("; "));
        }

        if (body instanceof ProblemDetail pd && pd.getDetail() != null) {
            return pd.getDetail();
        }

        if (ex instanceof org.springframework.web.ErrorResponse er
                && er.getBody().getDetail() != null) {
            return er.getBody().getDetail();
        }

        return status.is4xxClientError()
                ? "Invalid request"
                : "An unexpected error occurred";
    }

    private ErrorResponse buildErrorResponse(
            HttpStatusCode status,
            String message,
            String path
    ) {
        HttpStatus resolvedStatus = HttpStatus.resolve(status.value());

        return new ErrorResponse(
                status.value(),
                resolvedStatus != null
                        ? resolvedStatus.getReasonPhrase()
                        : status.toString(),
                message,
                path,
                LocalDateTime.now()
        );
    }

    private String extractPath(WebRequest request) {
        if (request instanceof ServletWebRequest swr) {
            return swr.getRequest().getRequestURI();
        }
        return request.getDescription(false).replace("uri=", "");
    }
}
