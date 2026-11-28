package monokai.repository;

import java.time.LocalDateTime;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

/**
 * Guarda o identificador (jti) dos tokens JWT invalidados no logout. O registro
 * só precisa existir até a expiração do token, depois disso pode ser removido.
 */
@Repository
@RequiredArgsConstructor
public class TokenRevogadoRepository {

	private final JdbcClient jdbcClient;

	public void revogar(String jti, LocalDateTime expiraEm) {
		jdbcClient.sql("INSERT INTO token_revogado (jti, expira_em) VALUES (:jti, :expiraEm) ON CONFLICT (jti) DO NOTHING")
				.param("jti", jti).param("expiraEm", expiraEm).update();
	}

	public boolean estaRevogado(String jti) {
		return jdbcClient.sql("SELECT COUNT(*) FROM token_revogado WHERE jti = :jti").param("jti", jti)
				.query(Integer.class).single() > 0;
	}

	public void excluirExpirados() {
		jdbcClient.sql("DELETE FROM token_revogado WHERE expira_em < :agora").param("agora", LocalDateTime.now())
				.update();
	}
}
