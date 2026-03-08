package br.com.rafaelpvs.authentication_jwt.infrastructure.security;

import br.com.rafaelpvs.authentication_jwt.application.user.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@AllArgsConstructor
public class JwtTokenVersionFilter extends OncePerRequestFilter {

  private final UserService userService;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {

    var authentication = SecurityContextHolder.getContext().getAuthentication();

    if (authentication instanceof JwtAuthenticationToken jwtAuth && !isTokenVersionValid(jwtAuth)) {
      rejectRequest(response);
      return;
    }

    filterChain.doFilter(request, response);
  }

  private boolean isTokenVersionValid(JwtAuthenticationToken jwtAuth) {
    try {
      Jwt jwt = jwtAuth.getToken();
      Long claimedVersion = jwt.getClaim("ver");

      if (claimedVersion == null) {
        return false;
      }

      var userId = UUID.fromString(jwt.getSubject());
      var user = userService.findByIdOrThrow(userId);

      return claimedVersion.equals(user.getTokenVersion());
    } catch (Exception ex) {
      return false;
    }
  }

  private void rejectRequest(HttpServletResponse response) throws IOException {
    SecurityContextHolder.clearContext();
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType("application/json");
    response.getWriter().write("{\"error\": \"Token version mismatch\"}");
  }
}
