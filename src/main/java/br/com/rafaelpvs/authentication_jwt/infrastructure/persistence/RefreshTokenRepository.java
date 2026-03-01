package br.com.rafaelpvs.authentication_jwt.infrastructure.persistence;

import br.com.rafaelpvs.authentication_jwt.domain.user.RefreshToken;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
  Optional<RefreshToken> findByTokenHash(String tokenHash);

  void deleteByUserId(UUID userId);
}