package br.com.rafaelpvs.authentication_jwt.api.auth;

import br.com.rafaelpvs.authentication_jwt.api.auth.dto.RegisterRequest;
import br.com.rafaelpvs.authentication_jwt.api.auth.dto.RegisterResponse;
import br.com.rafaelpvs.authentication_jwt.api.auth.dto.ConfirmEmailRequest;
import br.com.rafaelpvs.authentication_jwt.api.auth.dto.ConfirmEmailResponse;
import br.com.rafaelpvs.authentication_jwt.api.auth.dto.LoginRequest;
import br.com.rafaelpvs.authentication_jwt.api.auth.dto.LoginResponse;
import br.com.rafaelpvs.authentication_jwt.api.auth.dto.LogoutRequest;
import br.com.rafaelpvs.authentication_jwt.api.auth.dto.RefreshTokenRequest;
import br.com.rafaelpvs.authentication_jwt.application.auth.LoginService;
import br.com.rafaelpvs.authentication_jwt.application.auth.RegistrationService;
import br.com.rafaelpvs.authentication_jwt.application.auth.EmailConfirmationService;
import br.com.rafaelpvs.authentication_jwt.infrastructure.mapper.UserMapper;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {

  private final RegistrationService registrationService;
  private final EmailConfirmationService emailConfirmationService;
  private final LoginService loginService;
  private final UserMapper userMapper;

  @PostMapping("/register")
  public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
    var user = userMapper.registerRequestToUser(request);
    var savedUser = registrationService.register(user);
    var response = userMapper.userToRegisterResponse(savedUser);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @PostMapping("/confirm")
  public ResponseEntity<ConfirmEmailResponse> confirmEmail(@Valid @RequestBody ConfirmEmailRequest request) {
    var user = emailConfirmationService.confirmEmail(request.token());
    var response = userMapper.userToConfirmEmailResponse(user);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/login")
  public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
    var result = loginService.login(request.email(), request.password());
    var response = new LoginResponse(
        result.accessToken(),
        result.refreshToken(),
        "Bearer",
        result.expiresInSeconds());
    return ResponseEntity.ok(response);
  }

  @PostMapping("/refresh")
  public ResponseEntity<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
    var result = loginService.refresh(request.refreshToken());
    var response = new LoginResponse(
        result.accessToken(),
        result.refreshToken(),
        "Bearer",
        result.expiresInSeconds());
    return ResponseEntity.ok(response);
  }

  @PostMapping("/logout")
  public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request) {
    loginService.logout(request.refreshToken());
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/logout-all")
  public ResponseEntity<Void> logoutAll(@AuthenticationPrincipal Jwt jwt) {
    var userId = UUID.fromString(jwt.getSubject());
    loginService.logoutAll(userId);
    return ResponseEntity.noContent().build();
  }
}