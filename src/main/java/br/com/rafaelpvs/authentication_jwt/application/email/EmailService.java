package br.com.rafaelpvs.authentication_jwt.application.email;

public interface EmailService {
    void sendHtmlEmail(String to, String subject, String htmlBody);
}
