package br.com.rafaelpvs.authentication_jwt.infrastructure.security;

import br.com.rafaelpvs.authentication_jwt.domain.user.RefreshToken;
import br.com.rafaelpvs.authentication_jwt.domain.user.User;
import br.com.rafaelpvs.authentication_jwt.infrastructure.config.JwtProperties;
import br.com.rafaelpvs.authentication_jwt.infrastructure.persistence.RefreshTokenRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class JwtRefreshTokenService {

  private static final SecureRandom SECURE_RANDOM = new SecureRandom();
  private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
  private static final Base64.Encoder BASE64_STANDARD_ENCODER = Base64.getEncoder();
  private static final int REFRESH_TOKEN_BYTES = 64;

  private final JwtProperties jwtProperties;
  private final RefreshTokenRepository refreshTokenRepository;

  @Transactional
  public String generate(User user) {
    var randomBytes = new byte[REFRESH_TOKEN_BYTES];
    SECURE_RANDOM.nextBytes(randomBytes);
    var refreshTokenValue = BASE64_URL_ENCODER.encodeToString(randomBytes);

    var refreshToken = RefreshToken.builder()
        .user(user)
        .tokenHash(hash(refreshTokenValue))
        .tokenVersion(user.getTokenVersion())
        .expiresAt(LocalDateTime.now().plusDays(jwtProperties.getRefreshTokenExpirationDays()))
        .build();

    refreshTokenRepository.save(refreshToken);
    return refreshTokenValue;
  }

  public UUID extractUserId(String refreshToken) {
    var storedRefreshToken = findActiveToken(refreshToken);
    return storedRefreshToken.getUser().getId();
  }

  public Long extractTokenVersion(String refreshToken) {
    var storedRefreshToken = findActiveToken(refreshToken);
    return storedRefreshToken.getTokenVersion();
  }

  public boolean isValidForUser(String refreshToken, User user) {
    try {
      var storedRefreshToken = findActiveToken(refreshToken);
      return storedRefreshToken.getUser().getId().equals(user.getId())
          && storedRefreshToken.getTokenVersion().equals(user.getTokenVersion());
    } catch (IllegalArgumentException ex) {
      return false;
    }
  }

  @Transactional
  public String rotate(String currentRefreshToken, User user) {
    revoke(currentRefreshToken);
    return this.generate(user);
  }

  @Transactional
  public void revoke(String refreshToken) {
    var tokenHash = hash(refreshToken);
    var storedRefreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
        .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

    if (!storedRefreshToken.isRevoked()) {
      storedRefreshToken.setRevokedAt(LocalDateTime.now());
      refreshTokenRepository.save(storedRefreshToken);
    }
  }

  @Transactional
  public void revokeAllForUser(UUID userId) {
    refreshTokenRepository.deleteByUserId(userId);
  }

  private RefreshToken findActiveToken(String refreshToken) {
    var tokenHash = hash(refreshToken);
    var storedRefreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
        .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

    if (!storedRefreshToken.isActive()) {
      throw new IllegalArgumentException("Invalid refresh token");
    }

    return storedRefreshToken;
  }

  private String hash(String refreshToken) {
    try {
      var digest = MessageDigest.getInstance("SHA-256");
      var hashBytes = digest.digest(refreshToken.getBytes(StandardCharsets.UTF_8));
      return BASE64_STANDARD_ENCODER.encodeToString(hashBytes);
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
    }
  }
}
