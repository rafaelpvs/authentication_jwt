package br.com.rafaelpvs.authentication_jwt.infrastructure.email;

import br.com.rafaelpvs.authentication_jwt.application.email.EmailService;
import br.com.rafaelpvs.authentication_jwt.infrastructure.config.MailProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(
  prefix = MailProperties.PREFIX,
  name = MailProperties.MOCK_ENABLED_PROPERTY,
  havingValue = "true")
public class MockEmailService implements EmailService {

  private static final Logger logger = LoggerFactory.getLogger(MockEmailService.class);

  @Override
  public void sendHtmlEmail(String to, String subject, String htmlBody) {
    logger.info("Mock email sent to={} subject={}", to, subject);
  }
}
