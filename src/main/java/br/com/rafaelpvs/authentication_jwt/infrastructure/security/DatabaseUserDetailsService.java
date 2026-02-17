package br.com.rafaelpvs.authentication_jwt.infrastructure.security;

import br.com.rafaelpvs.authentication_jwt.domain.user.UserStatus;
import br.com.rafaelpvs.authentication_jwt.infrastructure.persistence.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DatabaseUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    var user = userRepository.findByEmail(username)
        .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));

    return User.withUsername(user.getEmail())
        .password(user.getPasswordHash())
        .disabled(user.getStatus() != UserStatus.ACTIVE)
        .build();
  }
}
