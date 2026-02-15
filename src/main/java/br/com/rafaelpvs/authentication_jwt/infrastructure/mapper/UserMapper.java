package br.com.rafaelpvs.authentication_jwt.infrastructure.mapper;

import br.com.rafaelpvs.authentication_jwt.api.auth.dto.RegisterRequest;
import br.com.rafaelpvs.authentication_jwt.api.auth.dto.RegisterResponse;
import br.com.rafaelpvs.authentication_jwt.api.auth.dto.ConfirmEmailResponse;
import br.com.rafaelpvs.authentication_jwt.domain.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "passwordHash", source = "password")
  @Mapping(target = "status", constant = "PENDING")
  @Mapping(target = "tokenVersion", constant = "1L")
  @Mapping(target = "createdAt", ignore = true)
  User registerRequestToUser(RegisterRequest request);

  @Mapping(target = "status", expression = "java(user.getStatus().toString())")
  @Mapping(target = "message", constant = "Registration successful. Please confirm your email.")
  RegisterResponse userToRegisterResponse(User user);

  @Mapping(source = "email", target = "email")
  @Mapping(target = "message", constant = "Email confirmed successfully. You can now login.")
  ConfirmEmailResponse userToConfirmEmailResponse(User user);
}
