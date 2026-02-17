package br.com.rafaelpvs.authentication_jwt.application.auth.exception;

public class InvalidCredentialsException extends RuntimeException {

  public InvalidCredentialsException(String message) {
    super(message);
  }
}
