package br.com.pessoaapi.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JwtService — responsavel por gerar e validar tokens JWT.
 *
 * Um JWT tem 3 partes separadas por ponto:
 *   HEADER.PAYLOAD.SIGNATURE
 *
 * Header  — algoritmo usado (HS256)
 * Payload — claims: sub (email), role, tipo, iat, exp
 * Signature — HMAC-SHA256 do header+payload com o secret
 *
 * O secret garante que so nosso servidor consegue gerar tokens validos.
 * Qualquer alteracao no payload invalida a assinatura.
 */
@Slf4j
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private Long expirationMs;

    @Value("${jwt.refresh-expiration-ms}")
    private Long refreshExpirationMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Gera o access token (curta duracao — 15 min).
     */
    public String gerarAccessToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", userDetails.getAuthorities()
                .iterator().next().getAuthority());
        claims.put("tipo", "access");
        return buildToken(claims, userDetails.getUsername(), expirationMs);
    }

    /**
     * Gera o refresh token (longa duracao — 7 dias).
     */
    public String gerarRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("tipo", "refresh");
        return buildToken(claims, userDetails.getUsername(), refreshExpirationMs);
    }

    private String buildToken(Map<String, Object> claims, String subject, Long expiration) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extrai o email (subject) do token.
     */
    public String extrairEmail(String token) {
        return extrairClaim(token, Claims::getSubject);
    }

    /**
     * Valida se o token pertence ao usuario e nao expirou.
     */
    public boolean isTokenValido(String token, UserDetails userDetails) {
        try {
            String email = extrairEmail(token);
            return email.equals(userDetails.getUsername()) && !isTokenExpirado(token);
        } catch (JwtException e) {
            log.warn("Token invalido: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Valida apenas a assinatura e expiracao — sem verificar usuario.
     * Usado para validar o refresh token antes de buscar o usuario.
     */
    public boolean isTokenValido(String token) {
        try {
            parsearToken(token);
            return !isTokenExpirado(token);
        } catch (JwtException e) {
            log.warn("Token invalido: {}", e.getMessage());
            return false;
        }
    }

    public boolean isRefreshToken(String token) {
        try {
            String tipo = (String) parsearToken(token).getPayload().get("tipo");
            return "refresh".equals(tipo);
        } catch (JwtException e) {
            return false;
        }
    }

    private boolean isTokenExpirado(String token) {
        return extrairClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extrairClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = parsearToken(token).getPayload();
        return claimsResolver.apply(claims);
    }

    private Jws<Claims> parsearToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token);
    }
}