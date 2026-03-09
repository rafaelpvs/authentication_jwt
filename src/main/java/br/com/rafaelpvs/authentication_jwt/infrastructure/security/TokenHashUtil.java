package br.com.rafaelpvs.authentication_jwt.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public final class TokenHashUtil {

  private static final Base64.Encoder BASE64_ENCODER = Base64.getEncoder();

  private TokenHashUtil() {
  }

  /**
   * Computes a SHA-256 hash of the given token and returns it Base64-encoded.
   * Use this to store tokens securely: persist only the hash, never the raw
   * value.
   */
  public static String hash(String token) {
    try {
      var digest = MessageDigest.getInstance("SHA-256");
      var hashBytes = digest.digest(token.getBytes(StandardCharsets.UTF_8));
      return BASE64_ENCODER.encodeToString(hashBytes);
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
    }
  }
}
