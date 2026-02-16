package br.com.rafaelpvs.authentication_jwt.application.user;

import br.com.rafaelpvs.authentication_jwt.application.user.exception.UserNotFoundException;
import br.com.rafaelpvs.authentication_jwt.domain.user.User;
import br.com.rafaelpvs.authentication_jwt.infrastructure.persistence.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {

  private final UserRepository userRepository;

  public boolean existsByEmail(String email) {
    return userRepository.existsByEmail(email);
  }

  public User findByEmailOrThrow(String email) {
    return userRepository.findByEmail(email)
        .orElseThrow(() -> new UserNotFoundException("User not found"));
  }

  public User save(User user) {
    return userRepository.save(user);
  }
}