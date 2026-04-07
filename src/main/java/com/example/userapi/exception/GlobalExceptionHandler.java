package com.example.userapi.exception;

import com.example.userapi.dto.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleValidation(MethodArgumentNotValidException ex) {
        List<FieldError> errors = ex.getBindingResult().getFieldErrors();

        boolean requiredError = errors.stream().anyMatch(this::isRequiredUserIdOrPasswordError);
        if (requiredError) {
            return new ApiResponse<>(
                    "Account creation failed",
                    "Required user_id and password"
            );
        }

        boolean lengthError = errors.stream().anyMatch(this::isLengthUserIdOrPasswordError);
        if (lengthError) {
            return new ApiResponse<>(
                    "Account creation failed",
                    "Input length incorrect"
            );
        }

        boolean patternError = errors.stream().anyMatch(this::isPatternUserIdOrPasswordError);
        if (patternError) {
            return new ApiResponse<>(
                    "Account creation failed",
                    "Incorrect characrter patttern"
            );
        }

        return new ApiResponse<>(
                "Account creation failed",
                "Invalid request"
        );
    }

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleUserNotFound(UserNotFoundException ex) {
        return new ApiResponse<>(
                "No user found",
                ex.getMessage()
        );
    }

    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiResponse<Void> handleUnauthorized(UnauthorizedException ex) {
        return new ApiResponse<>(
                "Authentication failed",
                ex.getMessage()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleBusiness(IllegalArgumentException ex) {
        return new ApiResponse<>(
                "Account creation failed",
                ex.getMessage()
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleConstraintViolation(ConstraintViolationException ex) {
        return new ApiResponse<>(
                "Account creation failed",
                "Invalid request"
        );
    }

    private boolean isRequiredUserIdOrPasswordError(FieldError error) {
        return isUserIdOrPassword(error.getField())
                && "NotBlank".equals(error.getCode());
    }

    private boolean isLengthUserIdOrPasswordError(FieldError error) {
        return isUserIdOrPassword(error.getField())
                && "Size".equals(error.getCode());
    }

    private boolean isPatternUserIdOrPasswordError(FieldError error) {
        return isUserIdOrPassword(error.getField())
                && "Pattern".equals(error.getCode());
    }

    private boolean isUserIdOrPassword(String fieldName) {
        return "user_id".equals(fieldName) || "password".equals(fieldName);
    }
}