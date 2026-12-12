package br.com.ifba.infrastructure.security;

import br.com.ifba.usuario.entity.Usuario;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/**
 * Gera os tokens JWT com o {@link JwtEncoder} configurado no {@link SecurityConfig}
 * (assinatura HMAC-SHA256 com a chave de {@code jwt.segredo}).
 *
 * @author anriu
 */
@Service
@RequiredArgsConstructor
public class TokenService implements TokenIService {

    /** Codificador de JWT criado no {@link SecurityConfig}. */
    private final JwtEncoder jwtEncoder;

    /** Por quantas horas o token vale. */
    @Value("${jwt.expiracao-horas:8}")
    private long horasDeValidade;

    /** Monta os dados do token (login, perfil, ID, versão e validade) e assina com HS256. */
    @Override
    public Jwt gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        JwtClaimsSet dados = JwtClaimsSet.builder()
                .issuer(EMISSOR)
                .subject(usuario.getLogin())
                .issuedAt(agora)
                .expiresAt(agora.plus(Duration.ofHours(horasDeValidade)))
                .claim("perfil", usuario.getPerfil().name())
                .claim("usuarioId", usuario.getId())
                .claim("versao", usuario.versaoAtualDoToken())
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(cabecalho, dados));
    }
}
