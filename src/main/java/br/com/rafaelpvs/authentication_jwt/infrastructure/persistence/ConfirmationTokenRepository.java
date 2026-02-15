package br.com.rafaelpvs.authentication_jwt.infrastructure.persistence;

import br.com.rafaelpvs.authentication_jwt.domain.user.ConfirmationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConfirmationTokenRepository extends JpaRepository<ConfirmationToken, UUID> {
  Optional<ConfirmationToken> findByToken(String token);

  void deleteByEmail(String email);
}
