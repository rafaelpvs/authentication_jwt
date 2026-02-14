package br.com.rafaelpvs.authentication_jwt.application.email;

import br.com.rafaelpvs.authentication_jwt.infrastructure.config.MailProperties;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class RegistrationConfirmationEmailService {

    private final EmailService emailService;
    private final MailProperties mailProperties;
    private final TemplateEngine templateEngine;

    public RegistrationConfirmationEmailService(EmailService emailService, 
                                                MailProperties mailProperties,
                                                TemplateEngine templateEngine) {
        this.emailService = emailService;
        this.mailProperties = mailProperties;
        this.templateEngine = templateEngine;
    }

    public void sendEmail(String to, String confirmationToken) {
        String subject = "Confirm your email";
        String confirmationLink = mailProperties.getConfirmationBaseUrl() + "/auth/confirm?token=" + confirmationToken;
        
        Context context = new Context();
        context.setVariable("confirmationLink", confirmationLink);
        
        String htmlBody = templateEngine.process("emails/confirmation", context);
        emailService.sendHtmlEmail(to, subject, htmlBody);
    }
}
