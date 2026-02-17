package br.com.rafaelpvs.authentication_jwt.infrastructure.security;

import br.com.rafaelpvs.authentication_jwt.application.auth.LoginService.LoginResult;
import br.com.rafaelpvs.authentication_jwt.domain.user.User;
import br.com.rafaelpvs.authentication_jwt.infrastructure.config.JwtProperties;
import java.time.Instant;
import lombok.AllArgsConstructor;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class JwtTokenService {

  private final JwtProperties jwtProperties;
  private final JwtEncoder jwtEncoder;

  public LoginResult generateAccessToken(User user) {
    var now = Instant.now();
    var expirationSeconds = jwtProperties.getAccessTokenExpirationMinutes() * 60;
    var expiresAt = now.plusSeconds(expirationSeconds);

    var claims = JwtClaimsSet.builder()
        .subject(user.getId().toString())
        .issuedAt(now)
        .expiresAt(expiresAt)
        .claim("email", user.getEmail())
        .claim("ver", user.getTokenVersion())
        .build();

    var token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();

    return new LoginResult(token, expirationSeconds);
  }
}
