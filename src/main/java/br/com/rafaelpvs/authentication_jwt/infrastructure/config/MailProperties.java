package br.com.rafaelpvs.authentication_jwt.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.mail")
public class MailProperties {

    private String from = "no-reply@localhost";
    private String confirmationBaseUrl = "http://localhost:8080";

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getConfirmationBaseUrl() {
        return confirmationBaseUrl;
    }

    public void setConfirmationBaseUrl(String confirmationBaseUrl) {
        this.confirmationBaseUrl = confirmationBaseUrl;
    }
}
