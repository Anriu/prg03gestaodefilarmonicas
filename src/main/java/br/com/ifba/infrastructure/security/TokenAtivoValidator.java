package br.com.ifba.infrastructure.security;

import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.repository.UsuarioRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Confere, a cada requisição, se o token ainda corresponde à situação atual do usuário.
 *
 * <p>A assinatura e a data de expiração são conferidas pelo {@code JwtDecoder}, mas sozinhas
 * deixariam um token valendo até expirar mesmo depois de o usuário ser desativado, excluído,
 * mudar de perfil ou trocar a senha. Este validador recusa o token nesses casos:</p>
 * <ul>
 *   <li>o usuário do {@code sub} não existe mais;</li>
 *   <li>o usuário está inativo;</li>
 *   <li>o perfil do token é diferente do perfil atual;</li>
 *   <li>a versão do token é diferente da versão atual ({@link Usuario#invalidarTokens()}).</li>
 * </ul>
 *
 * <p>Custa uma consulta ao banco por requisição autenticada, o que é aceitável para o
 * volume de uso de uma filarmônica.</p>
 *
 * @author anriu
 */
@RequiredArgsConstructor
public class TokenAtivoValidator implements OAuth2TokenValidator<Jwt> {

    /** Erro devolvido quando o token não vale mais; vira 401 no {@code SecurityConfig}. */
    private static final OAuth2Error TOKEN_REVOGADO = new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN,
            "O token não vale mais. Faça login de novo.", null);

    /** Busca o usuário dono do token. */
    private final UsuarioRepository usuarioRepository;

    /**
     * @param token token já com assinatura, emissor e validade conferidos.
     * @return sucesso se o token ainda corresponde ao usuário; falha caso contrário.
     */
    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        Optional<Usuario> encontrado = usuarioRepository.findByLoginIgnoreCase(token.getSubject());
        if (encontrado.isEmpty()) {
            return OAuth2TokenValidatorResult.failure(TOKEN_REVOGADO);
        }
        Usuario usuario = encontrado.get();
        Object versao = token.getClaims().get("versao");
        boolean valido = Boolean.TRUE.equals(usuario.getAtivo())
                && usuario.getPerfil().name().equals(token.getClaimAsString("perfil"))
                && versao instanceof Number numero
                && numero.intValue() == usuario.versaoAtualDoToken();
        return valido ? OAuth2TokenValidatorResult.success() : OAuth2TokenValidatorResult.failure(TOKEN_REVOGADO);
    }
}
