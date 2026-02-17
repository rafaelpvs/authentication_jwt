package br.com.rafaelpvs.authentication_jwt.application.auth.exception;

public class UserNotActiveException extends RuntimeException {

  public UserNotActiveException(String message) {
    super(message);
  }
}
