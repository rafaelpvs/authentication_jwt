package br.com.rafaelpvs.authentication_jwt.application.auth;

import br.com.rafaelpvs.authentication_jwt.application.auth.exception.ConfirmationTokenException;
import br.com.rafaelpvs.authentication_jwt.application.user.UserService;
import br.com.rafaelpvs.authentication_jwt.domain.user.ConfirmationToken;
import br.com.rafaelpvs.authentication_jwt.domain.user.User;
import br.com.rafaelpvs.authentication_jwt.domain.user.UserStatus;
import br.com.rafaelpvs.authentication_jwt.infrastructure.persistence.ConfirmationTokenRepository;
import br.com.rafaelpvs.authentication_jwt.infrastructure.security.TokenHashUtil;
import lombok.AllArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@AllArgsConstructor
public class EmailConfirmationService {

  private final ConfirmationTokenRepository confirmationTokenRepository;
  private final UserService userService;

  public User confirmEmail(String token) {
    var confirmationToken = getConfirmationTokenOrThrow(token);
    validateConfirmationToken(confirmationToken);
    var user = activateUser(confirmationToken.getEmail());
    markTokenAsUsed(confirmationToken);
    persistConfirmation(user, confirmationToken);
    return user;
  }

  private ConfirmationToken getConfirmationTokenOrThrow(String token) {
    var tokenHash = TokenHashUtil.hash(token);
    return confirmationTokenRepository.findByToken(tokenHash)
        .orElseThrow(() -> new ConfirmationTokenException("Invalid confirmation token"));
  }

  private void validateConfirmationToken(
      ConfirmationToken confirmationToken) {
    if (!confirmationToken.isValid()) {
      throw new ConfirmationTokenException("Token is invalid or expired");
    }
  }

  private User activateUser(String email) {
    var user = userService.findByEmailOrThrow(email);
    user.setStatus(UserStatus.ACTIVE);
    return user;
  }

  private void markTokenAsUsed(ConfirmationToken confirmationToken) {
    confirmationToken.setUsed(true);
  }

  private void persistConfirmation(User user,
      ConfirmationToken confirmationToken) {
    userService.save(user);
    confirmationTokenRepository.save(confirmationToken);
  }
}
