package br.com.ifba.usuario.controller;

import br.com.ifba.usuario.dto.LoginPostRequestDto;
import br.com.ifba.usuario.dto.TokenGetResponseDto;
import br.com.ifba.usuario.service.UsuarioIService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller do login. É a única rota que não exige token.
 *
 * @author anriu
 */
@RestController
@RequestMapping(path = "/auth")
@RequiredArgsConstructor
public class AuthController {

    /** Regras de negócio de usuário e login. */
    private final UsuarioIService usuarioService;

    /**
     * Faz login e devolve o token JWT.
     * Rota: POST http://localhost:8080/auth/login
     * @param loginPostRequestDto login (e-mail) e senha.
     * @return o {@link TokenGetResponseDto} com status 200 (OK), ou 401 se o login ou a senha estiverem errados.
     */
    @PostMapping(path = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TokenGetResponseDto> login(@Valid @RequestBody LoginPostRequestDto loginPostRequestDto) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(usuarioService.login(loginPostRequestDto));
    }
}
