package br.com.rafaelpvs.authentication_jwt.api.auth;

import br.com.rafaelpvs.authentication_jwt.api.auth.dto.RegisterRequest;
import br.com.rafaelpvs.authentication_jwt.api.auth.dto.RegisterResponse;
import br.com.rafaelpvs.authentication_jwt.application.auth.RegistrationService;
import br.com.rafaelpvs.authentication_jwt.infrastructure.mapper.UserMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

  private final RegistrationService registrationService;
  private final UserMapper userMapper;

  public AuthController(RegistrationService registrationService, UserMapper userMapper) {
    this.registrationService = registrationService;
    this.userMapper = userMapper;
  }

  @PostMapping("/register")
  public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
    var user = userMapper.registerRequestToUser(request);
    var savedUser = registrationService.register(user);
    var response = userMapper.userToRegisterResponse(savedUser);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }
}
