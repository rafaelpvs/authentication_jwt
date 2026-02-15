package br.com.rafaelpvs.authentication_jwt.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.confirm-token")
public class ConfirmTokenProperties {

  private int expirationHours = 24;

  public int getExpirationHours() {
    return expirationHours;
  }

  public void setExpirationHours(int expirationHours) {
    this.expirationHours = expirationHours;
  }
}
