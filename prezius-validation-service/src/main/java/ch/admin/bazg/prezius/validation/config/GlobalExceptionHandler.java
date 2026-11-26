package ch.admin.bazg.prezius.validation.config;

import ch.admin.bazg.prezius.common.exceptions.PreziusAccessDeniedException;
import ch.admin.bazg.prezius.common.exceptions.PreziusBusinessLogicException;
import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bit.jeap.starter.application.web.FrontendRouteRedirectExceptionHandler;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends FrontendRouteRedirectExceptionHandler {

    private static final String REST_CALL_EXCEPTION_MESSAGE = "REST call error: ";

    @ExceptionHandler(value = {EntityNotFoundException.class})
    public ResponseEntity<Object> handleEntityNotFoundException(final EntityNotFoundException exception) {
        log.error(REST_CALL_EXCEPTION_MESSAGE, exception);
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(value = {PreziusNotFoundException.class})
    public ResponseEntity<Object> handlePreziusNotFoundException(final PreziusNotFoundException exception) {
        log.error(REST_CALL_EXCEPTION_MESSAGE, exception);
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(value = {PreziusBusinessLogicException.class})
    public ResponseEntity<Object> handleBusinessLogicException(final PreziusBusinessLogicException exception) {
        log.error(REST_CALL_EXCEPTION_MESSAGE, exception);
        return ResponseEntity.unprocessableContent().body(exception.getMessage());
    }

    @ExceptionHandler(value = {IllegalStateException.class})
    public ResponseEntity<Object> handleIllegalStateException(final IllegalStateException exception) {
        log.error(REST_CALL_EXCEPTION_MESSAGE, exception);
        return ResponseEntity.unprocessableContent().body(exception.getMessage());
    }

    @ExceptionHandler(value = {AccessDeniedException.class})
    public ResponseEntity<Object> handleException(final AccessDeniedException exception) {
        log.error(REST_CALL_EXCEPTION_MESSAGE, exception);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(exception.getMessage());
    }

    @ExceptionHandler(value = {PreziusAccessDeniedException.class})
    public ResponseEntity<Object> handleException(final PreziusAccessDeniedException exception) {
        log.error(REST_CALL_EXCEPTION_MESSAGE, exception);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(exception.getMessage());
    }

    @ExceptionHandler(value = {ConstraintViolationException.class})
    public ResponseEntity<Object> handleException(final ConstraintViolationException exception) {
        log.error(REST_CALL_EXCEPTION_MESSAGE, exception);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }

    @ExceptionHandler(value = {Exception.class})
    public ResponseEntity<Object> handleException(final Exception exception) {
        log.error(REST_CALL_EXCEPTION_MESSAGE, exception);
        return ResponseEntity.internalServerError().body(exception.getMessage());
    }
}
