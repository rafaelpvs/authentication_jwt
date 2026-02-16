package br.com.rafaelpvs.authentication_jwt.application.auth;

import br.com.rafaelpvs.authentication_jwt.application.email.RegistrationConfirmationEmailService;
import br.com.rafaelpvs.authentication_jwt.application.auth.exception.EmailAlreadyRegisteredException;
import br.com.rafaelpvs.authentication_jwt.application.user.UserService;
import br.com.rafaelpvs.authentication_jwt.domain.user.User;
import br.com.rafaelpvs.authentication_jwt.domain.user.UserStatus;
import br.com.rafaelpvs.authentication_jwt.infrastructure.config.ConfirmTokenProperties;
import br.com.rafaelpvs.authentication_jwt.infrastructure.mapper.ConfirmationTokenMapper;
import br.com.rafaelpvs.authentication_jwt.infrastructure.persistence.ConfirmationTokenRepository;
import lombok.AllArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
@AllArgsConstructor
public class RegistrationService {

  private final UserService userService;
  private final PasswordEncoder passwordEncoder;
  private final ConfirmationTokenRepository confirmationTokenRepository;
  private final ConfirmationTokenMapper confirmationTokenMapper;
  private final RegistrationConfirmationEmailService registrationConfirmationEmailService;
  private final ConfirmTokenProperties confirmTokenProperties;

  public User register(User user) {
    validateEmailAvailability(user.getEmail());
    var savedUser = savePendingUser(user);
    var token = createAndSaveConfirmationToken(savedUser.getEmail());
    sendConfirmationEmail(savedUser.getEmail(), token);
    return savedUser;
  }

  private void validateEmailAvailability(String email) {
    if (userService.existsByEmail(email)) {
      throw new EmailAlreadyRegisteredException("Email already registered");
    }
  }

  private User savePendingUser(User user) {
    user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
    user.setStatus(UserStatus.PENDING);
    return userService.save(user);
  }

  private String createAndSaveConfirmationToken(String email) {
    var token = UUID.randomUUID().toString();
    var expiresAt = LocalDateTime.now().plusHours(confirmTokenProperties.getExpirationHours());
    var confirmationToken = confirmationTokenMapper.toConfirmationToken(token, email, expiresAt);
    confirmationTokenRepository.save(confirmationToken);
    return token;
  }

  private void sendConfirmationEmail(String email, String token) {
    registrationConfirmationEmailService.sendEmail(email, token);
  }
}
