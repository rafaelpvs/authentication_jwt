package br.com.rafaelpvs.authentication_jwt.application.auth.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {

  public EmailAlreadyRegisteredException(String message) {
    super(message);
  }
}
