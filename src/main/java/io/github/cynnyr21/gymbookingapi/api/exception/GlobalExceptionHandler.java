package io.github.cynnyr21.gymbookingapi.api.exception;

import io.github.cynnyr21.gymbookingapi.api.dto.ApiErrorResponse;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.AlreadyBookedException;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.ClassAlreadyStartedException;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.ClassFullException;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.ClassInThePastException;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.GymClassNotFoundException;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.InvalidCapacityException;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.GymClassTypeNotFoundException;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.InvalidDurationException;
import io.github.cynnyr21.gymbookingapi.domain.gymclasstype.InvalidGymClassTypeIdException;
import io.github.cynnyr21.gymbookingapi.domain.shared.InvalidEmailException;
import io.github.cynnyr21.gymbookingapi.domain.gymclass.InvalidGymClassIdException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({InvalidCapacityException.class,
            InvalidGymClassIdException.class,
            InvalidStartTimeException.class,
            InvalidDateException.class,
            InvalidEmailException.class,
            InvalidLevelException.class,
            InvalidDurationException.class,
            InvalidGymClassTypeIdException.class,
            HttpMessageNotReadableException.class})
    public ResponseEntity<ApiErrorResponse> handleInvalidRequestException(RuntimeException exception) {
        ApiErrorResponse error = new ApiErrorResponse("INVALID_REQUEST", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationException(MethodArgumentNotValidException exception) {
        ApiErrorResponse error = new ApiErrorResponse("INVALID_REQUEST", "One or more fields are missing or invalid.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(ClassInThePastException.class)
    public ResponseEntity<ApiErrorResponse> handleClassInThePastException(ClassInThePastException exception) {
        ApiErrorResponse error = new ApiErrorResponse("CLASS_IN_THE_PAST", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpectedException(Exception exception) {
        ApiErrorResponse error = new ApiErrorResponse("INTERNAL_ERROR", "An unexpected error occurred.");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(GymClassNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleGymClassNotFoundException(GymClassNotFoundException exception) {
        ApiErrorResponse error = new ApiErrorResponse("CLASS_NOT_FOUND", exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(AlreadyBookedException.class)
    public ResponseEntity<ApiErrorResponse> handleAlreadyBookedException(AlreadyBookedException exception) {
        ApiErrorResponse error = new ApiErrorResponse("ALREADY_BOOKED", exception.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(ClassFullException.class)
    public ResponseEntity<ApiErrorResponse> handleClassFullException(ClassFullException exception) {
        ApiErrorResponse error = new ApiErrorResponse("CLASS_FULL", exception.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(ClassAlreadyStartedException.class)
    public ResponseEntity<ApiErrorResponse> handleClassAlreadyStartedException(ClassAlreadyStartedException exception) {
        ApiErrorResponse error = new ApiErrorResponse("CLASS_ALREADY_STARTED", exception.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(GymClassTypeNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleGymClassTypeNotFoundException(GymClassTypeNotFoundException exception) {
        ApiErrorResponse error = new ApiErrorResponse("CLASS_TYPE_NOT_FOUND", exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
}
