package br.com.rafaelpvs.authentication_jwt.application.auth.exception;

public class ConfirmationTokenException extends RuntimeException {

  public ConfirmationTokenException(String message) {
    super(message);
  }
}
