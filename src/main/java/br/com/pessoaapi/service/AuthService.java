package br.com.pessoaapi.service;

import br.com.pessoaapi.dto.AuthDTO;
import br.com.pessoaapi.model.Usuario;
import br.com.pessoaapi.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.expiration-ms}")
    private Long expirationMs;

    /**
     * Autentica o usuario e retorna access + refresh token.
     *
     * O AuthenticationManager delega para o UserDetailsService + PasswordEncoder.
     * Se as credenciais forem invalidas, lanca BadCredentialsException — 401.
     */
    public AuthDTO.TokenResponse login(AuthDTO.LoginRequest request) {
        // Autentica — lanca excecao se credenciais invalidas
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado"));

        String accessToken = jwtService.gerarAccessToken(usuario);
        String refreshToken = jwtService.gerarRefreshToken(usuario);

        log.info("Login realizado: {}", usuario.getEmail());

        return AuthDTO.TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tipo("Bearer")
                .expiresIn(expirationMs / 1000)
                .email(usuario.getEmail())
                .role(usuario.getRole())
                .build();
    }

    /**
     * Valida o refresh token e gera novo access token.
     */
    public AuthDTO.TokenResponse refresh(AuthDTO.RefreshRequest request) {
        String token = request.getRefreshToken();

        if (!jwtService.isTokenValido(token) || !jwtService.isRefreshToken(token)) {
            throw new IllegalArgumentException("Refresh token invalido ou expirado");
        }

        String email = jwtService.extrairEmail(token);
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado"));

        String novoAccessToken = jwtService.gerarAccessToken(usuario);

        log.info("Token renovado para: {}", email);

        return AuthDTO.TokenResponse.builder()
                .accessToken(novoAccessToken)
                .refreshToken(token) // mesmo refresh token
                .tipo("Bearer")
                .expiresIn(expirationMs / 1000)
                .email(email)
                .role(usuario.getRole())
                .build();
    }
}