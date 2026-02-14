package br.com.rafaelpvs.authentication_jwt.application.email;

import br.com.rafaelpvs.authentication_jwt.infrastructure.config.MailProperties;
import org.springframework.stereotype.Service;

@Service
public class RegistrationConfirmationEmailService {

    private final EmailService emailService;
    private final MailProperties mailProperties;

    public RegistrationConfirmationEmailService(EmailService emailService, MailProperties mailProperties) {
        this.emailService = emailService;
        this.mailProperties = mailProperties;
    }

    public void sendEmail(String to, String confirmationToken) {
        String subject = "Confirm your email";
        String confirmationLink = mailProperties.getConfirmationBaseUrl() + "/auth/confirm?token=" + confirmationToken;
        String body = "Please confirm your email by clicking the link: " + confirmationLink;
        emailService.sendEmail(to, subject, body);
    }
}
