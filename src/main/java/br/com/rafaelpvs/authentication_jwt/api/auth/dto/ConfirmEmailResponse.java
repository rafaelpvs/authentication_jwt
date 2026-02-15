package br.com.rafaelpvs.authentication_jwt.api.auth.dto;

public record ConfirmEmailResponse(
    String email,
    String message) {
}
