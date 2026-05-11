package vn.kurisu.backend.exception;

import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import vn.kurisu.backend.dto.ApiResponse;

@Slf4j
@ControllerAdvice
public class WebSocketExceptionHandler {

    @MessageExceptionHandler(MethodArgumentNotValidException.class)
    @SendToUser("/queue/errors")
    public ApiResponse<Void> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::buildFieldErrorMessage)
                .collect(Collectors.joining("; "));
        return ApiResponse.<Void>builder()
                .status("error")
                .message(message)
                .build();
    }

    @MessageExceptionHandler(ConstraintViolationException.class)
    @SendToUser("/queue/errors")
    public ApiResponse<Void> handleConstraintViolation(ConstraintViolationException ex) {
        return ApiResponse.<Void>builder()
                .status("error")
                .message(ex.getMessage())
                .build();
    }

    @MessageExceptionHandler({UnauthorizedException.class, ResourceNotFoundException.class, BusinessLogicException.class})
    @SendToUser("/queue/errors")
    public ApiResponse<Void> handleKnown(RuntimeException ex) {
        return ApiResponse.<Void>builder()
                .status("error")
                .message(ex.getMessage())
                .build();
    }

    @MessageExceptionHandler(Exception.class)
    @SendToUser("/queue/errors")
    public ApiResponse<Void> handleUnexpected(Exception ex) {
        log.error("Unhandled websocket exception", ex);
        return ApiResponse.<Void>builder()
                .status("error")
                .message("Internal server error")
                .build();
    }

    private String buildFieldErrorMessage(FieldError fieldError) {
        return fieldError.getField() + ": " + fieldError.getDefaultMessage();
    }
}
