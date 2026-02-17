package br.com.rafaelpvs.authentication_jwt.application.auth;

import br.com.rafaelpvs.authentication_jwt.application.auth.exception.InvalidCredentialsException;
import br.com.rafaelpvs.authentication_jwt.application.auth.exception.UserNotActiveException;
import br.com.rafaelpvs.authentication_jwt.application.user.UserService;
import br.com.rafaelpvs.authentication_jwt.domain.user.User;
import br.com.rafaelpvs.authentication_jwt.domain.user.UserStatus;
import br.com.rafaelpvs.authentication_jwt.infrastructure.security.JwtTokenService;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LoginService {

  private final UserService userService;
  private final AuthenticationManager authenticationManager;
  private final JwtTokenService jwtTokenService;

  public LoginResult login(String email, String rawPassword) {
    var user = buscarUsuarioPorEmail(email);
    validateUserIsActive(user);
    authenticate(email, rawPassword);
    return jwtTokenService.generateAccessToken(user);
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

  public record LoginResult(String accessToken, long expiresInSeconds) {
  }
}
