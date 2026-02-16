package br.com.rafaelpvs.authentication_jwt.application.email;

import br.com.rafaelpvs.authentication_jwt.infrastructure.config.MailProperties;
import lombok.AllArgsConstructor;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
@AllArgsConstructor
public class RegistrationConfirmationEmailService {

    private final EmailService emailService;
    private final MailProperties mailProperties;
    private final TemplateEngine templateEngine;

    @Async
    public void sendEmail(String to, String confirmationToken) {
        var subject = "Confirm your email";
        var confirmationLink = mailProperties.getConfirmationBaseUrl() + "/auth/confirm?token=" + confirmationToken;

        var context = new Context();
        context.setVariable("confirmationLink", confirmationLink);

        var htmlBody = templateEngine.process("emails/confirmation", context);
        emailService.sendHtmlEmail(to, subject, htmlBody);
    }
}
