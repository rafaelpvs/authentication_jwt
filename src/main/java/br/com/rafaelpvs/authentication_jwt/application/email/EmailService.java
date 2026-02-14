package br.com.rafaelpvs.authentication_jwt.application.email;

public interface EmailService {
    void sendEmail(String to, String subject, String body);
}
