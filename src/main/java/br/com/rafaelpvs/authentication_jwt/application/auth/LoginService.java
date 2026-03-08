package br.com.rafaelpvs.authentication_jwt.application.auth;

import br.com.rafaelpvs.authentication_jwt.application.auth.exception.InvalidCredentialsException;
import br.com.rafaelpvs.authentication_jwt.application.auth.exception.InvalidRefreshTokenException;
import br.com.rafaelpvs.authentication_jwt.application.auth.exception.UserNotActiveException;
import br.com.rafaelpvs.authentication_jwt.application.user.UserService;
import br.com.rafaelpvs.authentication_jwt.domain.user.User;
import br.com.rafaelpvs.authentication_jwt.domain.user.UserStatus;
import br.com.rafaelpvs.authentication_jwt.infrastructure.security.JwtRefreshTokenService;
import br.com.rafaelpvs.authentication_jwt.infrastructure.security.JwtTokenService;
import lombok.AllArgsConstructor;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class LoginService {

  private static final Logger logger = LoggerFactory.getLogger(LoginService.class);

  private final UserService userService;
  private final AuthenticationManager authenticationManager;
  private final JwtTokenService jwtTokenService;
  private final JwtRefreshTokenService jwtRefreshTokenService;

  public LoginResult login(String email, String rawPassword) {
    var user = buscarUsuarioPorEmail(email);
    validateUserIsActive(user);
    authenticate(email, rawPassword);
    var accessToken = jwtTokenService.generate(user);
    var refreshToken = jwtRefreshTokenService.generate(user);
    return new LoginResult(accessToken.token(), accessToken.expiresInSeconds(), refreshToken);
  }

  @Transactional
  public LoginResult refresh(String refreshToken) {
    var userId = extractUserId(refreshToken);
    var user = userService.findByIdOrThrow(userId);
    validateUserIsActive(user);

    if (!jwtRefreshTokenService.isValidForUser(refreshToken, user)) {
      throw new InvalidRefreshTokenException("Invalid refresh token");
    }

    var accessToken = jwtTokenService.generate(user);
    var rotatedRefreshToken = jwtRefreshTokenService.rotate(refreshToken, user);
    return new LoginResult(accessToken.token(), accessToken.expiresInSeconds(), rotatedRefreshToken);
  }

  @Transactional
  public void logout(String refreshToken) {
    try {
      jwtRefreshTokenService.revoke(refreshToken);
    } catch (IllegalArgumentException ex) {
      logger.warn("Logout called with already invalid or non-existent refresh token: {}", ex.getMessage());
    }
  }

  @Transactional
  public void logoutAll(UUID userId) {
    var user = userService.findByIdOrThrow(userId);
    user.setTokenVersion(user.getTokenVersion() + 1);
    userService.save(user);
    jwtRefreshTokenService.revokeAllForUser(userId);
  }

  private UUID extractUserId(String refreshToken) {
    try {
      return jwtRefreshTokenService.extractUserId(refreshToken);
    } catch (IllegalArgumentException ex) {
      throw new InvalidRefreshTokenException("Invalid refresh token");
    }
  }

  private User buscarUsuarioPorEmail(String email) {
    return userService.findByEmail(email)
        .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
  }

  private void validateUserIsActive(User user) {
    if (user.getStatus() != UserStatus.ACTIVE) {
      throw new UserNotActiveException("User account is not active");
    }
  }

  private void authenticate(String email, String rawPassword) {
    try {
      authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, rawPassword));
    } catch (AuthenticationException ex) {
      throw new InvalidCredentialsException("Invalid email or password");
    }
  }

  public record LoginResult(String accessToken, long expiresInSeconds, String refreshToken) {
  }
}
