package br.com.rafaelpvs.authentication_jwt.api.auth.dto;

public record RegisterResponse(
    String email,
    String status,
    String message) {
}
