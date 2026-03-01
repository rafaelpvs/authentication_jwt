package br.com.rafaelpvs.authentication_jwt.infrastructure.config;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

  private RSAPrivateKey privateKey;
  private RSAPublicKey publicKey;
  private long accessTokenExpirationMinutes = 15;
  private long refreshTokenExpirationDays = 7;

  public RSAPrivateKey getPrivateKey() {
    return privateKey;
  }

  public void setPrivateKey(RSAPrivateKey privateKey) {
    this.privateKey = privateKey;
  }

  public RSAPublicKey getPublicKey() {
    return publicKey;
  }

  public void setPublicKey(RSAPublicKey publicKey) {
    this.publicKey = publicKey;
  }

  public long getAccessTokenExpirationMinutes() {
    return accessTokenExpirationMinutes;
  }

  public void setAccessTokenExpirationMinutes(long accessTokenExpirationMinutes) {
    this.accessTokenExpirationMinutes = accessTokenExpirationMinutes;
  }

  public long getRefreshTokenExpirationDays() {
    return refreshTokenExpirationDays;
  }

  public void setRefreshTokenExpirationDays(long refreshTokenExpirationDays) {
    this.refreshTokenExpirationDays = refreshTokenExpirationDays;
  }
}
