package br.com.rafaelpvs.authentication_jwt.api.auth.dto;

import java.util.UUID;

public record RegisterResponse(
    UUID id,
    String email,
    String status,
    String message) {
}
