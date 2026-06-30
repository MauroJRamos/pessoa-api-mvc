package br.com.pessoaapi.controller;

import br.com.pessoaapi.dto.AuthDTO;
import br.com.pessoaapi.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacao", description = "Login e renovacao de token")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Login", description = "Autentica o usuario e retorna access e refresh token")
    @PostMapping("/login")
    public ResponseEntity<AuthDTO.TokenResponse> login(@RequestBody @Valid AuthDTO.LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Refresh", description = "Renova o access token usando o refresh token")
    @PostMapping("/refresh")
    public ResponseEntity<AuthDTO.TokenResponse> refresh(@RequestBody @Valid AuthDTO.RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }
}