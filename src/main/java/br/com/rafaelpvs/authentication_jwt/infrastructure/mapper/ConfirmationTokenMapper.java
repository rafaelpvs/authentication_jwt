package br.com.rafaelpvs.authentication_jwt.infrastructure.mapper;

import br.com.rafaelpvs.authentication_jwt.domain.user.ConfirmationToken;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;

@Mapper(componentModel = "spring")
public interface ConfirmationTokenMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "token", source = "token")
  @Mapping(target = "email", source = "email")
  @Mapping(target = "expiresAt", source = "expiresAt")
  @Mapping(target = "used", constant = "false")
  @Mapping(target = "createdAt", ignore = true)
  ConfirmationToken toConfirmationToken(String token, String email, LocalDateTime expiresAt);
}