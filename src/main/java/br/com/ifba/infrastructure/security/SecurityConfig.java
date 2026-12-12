package br.com.ifba.infrastructure.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

/**
 * Configuração de segurança: login com JWT e permissões por perfil.
 *
 * <p>A API não guarda sessão. Quem faz login em {@code POST /auth/login} recebe um token,
 * e cada requisição seguinte manda {@code Authorization: Bearer <token>}. O perfil vem
 * dentro do token (claim {@code perfil}) e vira a autoridade {@code ROLE_<PERFIL>}.</p>
 *
 * <p>As regras abaixo seguem a matriz de permissões do projeto (docs/ARQUITETURA.md).
 * A ordem importa: a primeira regra que combina com a requisição é a que vale.</p>
 *
 * @author anriu
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** Rotas de consulta liberadas para administração, maestro e monitor. */
    private static final String[] CONSULTAS_DA_EQUIPE = {
        "/instrumentos/**", "/estantes/**", "/materiais/**", "/entregasmaterial/**",
        "/pecasfardamento/**", "/fardas/**", "/entregasfarda/**", "/partituras/**", "/apresentacoes/**"
    };

    /**
     * Regras de acesso por rota e perfil.
     *
     * @param http configuração de segurança HTTP do Spring.
     * @return a cadeia de filtros de segurança.
     * @throws Exception erro de configuração do Spring Security.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(rotas -> rotas
                // Login e página de erro do Spring: abertos
                .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                .requestMatchers("/error").permitAll()
                // Dados do próprio usuário: qualquer perfil logado
                .requestMatchers("/minhaconta/**").authenticated()
                // Usuários: só administração
                .requestMatchers("/usuarios/**").hasRole("ADMIN")
                // Pessoas: maestro consulta e edita; cadastro e exclusão só pela administração
                .requestMatchers(HttpMethod.GET, "/pessoas/**").hasAnyRole("ADMIN", "MAESTRO")
                .requestMatchers(HttpMethod.PUT, "/pessoas/update").hasAnyRole("ADMIN", "MAESTRO")
                // Repertório: grade só para quem rege; monitor libera partes para os alunos
                .requestMatchers(HttpMethod.GET, "/partituras/downloadgrade/**").hasAnyRole("ADMIN", "MAESTRO")
                .requestMatchers(HttpMethod.PUT, "/partesinstrumentais/liberar/**").hasAnyRole("ADMIN", "MAESTRO", "MONITOR")
                .requestMatchers("/partesinstrumentais/**").hasAnyRole("ADMIN", "MAESTRO")
                // Monitor registra entrega de material ao seu naipe
                .requestMatchers(HttpMethod.POST, "/entregasmaterial/save").hasAnyRole("ADMIN", "MONITOR")
                // Consultas gerais da equipe
                .requestMatchers(HttpMethod.GET, CONSULTAS_DA_EQUIPE).hasAnyRole("ADMIN", "MAESTRO", "MONITOR")
                // Maestro gerencia repertório e apresentações
                .requestMatchers("/partituras/**", "/apresentacoes/**").hasAnyRole("ADMIN", "MAESTRO")
                // Todo o resto (cadastros e exclusões): só administração
                .anyRequest().hasRole("ADMIN"))
            .oauth2ResourceServer(recurso -> recurso
                .jwt(jwt -> jwt.jwtAuthenticationConverter(conversorDePerfil()))
                .authenticationEntryPoint(semLogin())
                .accessDeniedHandler(semPermissao()))
            .exceptionHandling(erros -> erros
                .authenticationEntryPoint(semLogin())
                .accessDeniedHandler(semPermissao()));
        return http.build();
    }

    /**
     * Criptografa as senhas com BCrypt.
     *
     * @return o codificador de senhas.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Chave usada para assinar e conferir os tokens, lida de {@code jwt.segredo}
     * (mínimo de 32 caracteres).
     *
     * @param segredo texto secreto do application.properties.
     * @return a chave HMAC-SHA256.
     */
    @Bean
    public SecretKey chaveJwt(@Value("${jwt.segredo}") String segredo) {
        return new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    /**
     * Gera tokens assinados com a chave secreta.
     *
     * @param chaveJwt chave HMAC.
     * @return o codificador de JWT.
     */
    @Bean
    public JwtEncoder jwtEncoder(SecretKey chaveJwt) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chaveJwt));
    }

    /**
     * Confere a assinatura e a validade dos tokens recebidos.
     *
     * @param chaveJwt chave HMAC.
     * @return o decodificador de JWT.
     */
    @Bean
    public JwtDecoder jwtDecoder(SecretKey chaveJwt) {
        return NimbusJwtDecoder.withSecretKey(chaveJwt).macAlgorithm(MacAlgorithm.HS256).build();
    }

    /**
     * Transforma o claim {@code perfil} do token na autoridade {@code ROLE_<PERFIL>},
     * usada pelo {@code hasRole(...)} das regras.
     *
     * @return o conversor do token em autenticação.
     */
    private JwtAuthenticationConverter conversorDePerfil() {
        JwtGrantedAuthoritiesConverter perfis = new JwtGrantedAuthoritiesConverter();
        perfis.setAuthoritiesClaimName("perfil");
        perfis.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(perfis);
        return conversor;
    }

    /** @return resposta 401 no mesmo formato JSON dos outros erros da API. */
    private AuthenticationEntryPoint semLogin() {
        return (requisicao, resposta, erro) -> escreverErro(resposta, HttpStatus.UNAUTHORIZED,
                "Faça login e envie o token no cabeçalho Authorization (Bearer).");
    }

    /** @return resposta 403 no mesmo formato JSON dos outros erros da API. */
    private AccessDeniedHandler semPermissao() {
        return (requisicao, resposta, erro) -> escreverErro(resposta, HttpStatus.FORBIDDEN,
                "Seu perfil não tem permissão para esta ação.");
    }

    /**
     * Escreve o corpo de erro com os mesmos campos do {@code ErrorResponse}.
     * Os erros de segurança acontecem antes dos controllers, por isso não passam
     * pelo {@code ApiExceptionHandler}.
     */
    private static void escreverErro(HttpServletResponse resposta, HttpStatus status, String mensagem) throws IOException {
        resposta.setStatus(status.value());
        resposta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        resposta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resposta.getWriter().write("{\"timestamp\":\"" + LocalDateTime.now() + "\",\"status\":" + status.value()
                + ",\"message\":\"" + mensagem + "\"}");
    }
}
