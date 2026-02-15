package br.com.rafaelpvs.authentication_jwt.api.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record ConfirmEmailRequest(
    @NotBlank(message = "Token is required") String token) {
}
