package br.com.rafaelpvs.authentication_jwt.api.error;

import br.com.rafaelpvs.authentication_jwt.application.auth.exception.ConfirmationTokenException;
import br.com.rafaelpvs.authentication_jwt.application.auth.exception.EmailAlreadyRegisteredException;
import br.com.rafaelpvs.authentication_jwt.application.auth.exception.InvalidCredentialsException;
import br.com.rafaelpvs.authentication_jwt.application.auth.exception.InvalidRefreshTokenException;
import br.com.rafaelpvs.authentication_jwt.application.auth.exception.UserNotActiveException;
import br.com.rafaelpvs.authentication_jwt.application.user.exception.UserNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(EmailAlreadyRegisteredException.class)
  public ResponseEntity<ApiErrorResponse> handleEmailAlreadyRegistered(
      EmailAlreadyRegisteredException ex,
      HttpServletRequest request) {
    return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request, Map.of());
  }

  @ExceptionHandler(ConfirmationTokenException.class)
  public ResponseEntity<ApiErrorResponse> handleConfirmationTokenException(
      ConfirmationTokenException ex,
      HttpServletRequest request) {
    return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of());
  }

  @ExceptionHandler(InvalidCredentialsException.class)
  public ResponseEntity<ApiErrorResponse> handleInvalidCredentials(
      InvalidCredentialsException ex,
      HttpServletRequest request) {
    return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage(), request, Map.of());
  }

  @ExceptionHandler(InvalidRefreshTokenException.class)
  public ResponseEntity<ApiErrorResponse> handleInvalidRefreshToken(
      InvalidRefreshTokenException ex,
      HttpServletRequest request) {
    return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage(), request, Map.of());
  }

  @ExceptionHandler(UserNotActiveException.class)
  public ResponseEntity<ApiErrorResponse> handleUserNotActive(
      UserNotActiveException ex,
      HttpServletRequest request) {
    return buildResponse(HttpStatus.FORBIDDEN, ex.getMessage(), request, Map.of());
  }

  @ExceptionHandler(UserNotFoundException.class)
  public ResponseEntity<ApiErrorResponse> handleUserNotFound(
      UserNotFoundException ex,
      HttpServletRequest request) {
    return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiErrorResponse> handleValidation(
      MethodArgumentNotValidException ex,
      HttpServletRequest request) {
    var validationErrors = new LinkedHashMap<String, String>();
    for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
      validationErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
    }
    return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed", request, validationErrors);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiErrorResponse> handleUnexpectedException(
      Exception ex,
      HttpServletRequest request) {
    return buildResponse(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "Unexpected internal error",
        request,
        Map.of());
  }

  private ResponseEntity<ApiErrorResponse> buildResponse(
      HttpStatus status,
      String message,
      HttpServletRequest request,
      Map<String, String> validationErrors) {
    var response = new ApiErrorResponse(
        Instant.now(),
        status.value(),
        status.getReasonPhrase(),
        message,
        request.getRequestURI(),
        validationErrors);
    return ResponseEntity.status(status).body(response);
  }
}
