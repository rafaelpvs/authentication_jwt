package br.com.rafaelpvs.authentication_jwt.application.auth.exception;

public class InvalidRefreshTokenException extends RuntimeException {

  public InvalidRefreshTokenException(String message) {
    super(message);
  }
}