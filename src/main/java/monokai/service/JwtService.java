
package monokai.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import monokai.repository.TokenRevogadoRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {

      private final TokenRevogadoRepository tokenRevogadoRepository;

      @Value("${jwt.secret}")
      private String jwtSecret;

      @Value("${jwt.expiration}")
      private long jwtExpiration;

      private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
      }

      public String generateToken(UserDetails user) {
        List<String> roles = user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();

        log.info("Gerando token JWT para o usuário: {}", user.getUsername());
        // O jti identifica o token para que ele possa ser revogado no logout
        JwtBuilder builder = Jwts.builder().id(UUID.randomUUID().toString()).subject(user.getUsername())
            .claim("roles", roles);
        if (user instanceof ConcreteUserDetails details) {
          // Claims nulas são ignoradas pelo jjwt, então só vai para o token o vínculo que existir
          builder.claim("alunoId", details.getAlunoId()).claim("professorId", details.getProfessorId());
        }
        return builder.issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + jwtExpiration))
            .signWith(getSigningKey()).compact();
      }

      @Transactional
      public void revogar(Jwt jwt) {
        log.info("Revogando token JWT do usuário: {}", jwt.getSubject());
        tokenRevogadoRepository.excluirExpirados();
        tokenRevogadoRepository.revogar(jwt.getId(), LocalDateTime.ofInstant(jwt.getExpiresAt(), ZoneId.systemDefault()));
      }
}
