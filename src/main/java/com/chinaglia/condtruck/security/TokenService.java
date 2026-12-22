package com.chinaglia.condtruck.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;

@Service
public class TokenService {

  @Value("${api.security.token.secret}")
  private String secret;

  @Value("${api.security.token.expiration-minutes}")
  private long expirationMinutes;

  private static final String ISSUER = "condtruck-api";

  public String gerarToken(UserDetails usuario) {
    Instant agora = Instant.now();
    SecretKey chave = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    return Jwts.builder()
        .issuer(ISSUER)
        .subject(usuario.getUsername())
        .issuedAt(Date.from(agora))
        .expiration(Date.from(agora.plus(expirationMinutes, ChronoUnit.MINUTES)))
        .signWith(chave)
        .compact();
  }

  public String validarToken(String token) {
    try {
      SecretKey chave = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
      return Jwts.parser()
          .verifyWith(chave)
          .requireIssuer(ISSUER)
          .build()
          .parseSignedClaims(token)
          .getPayload()
          .getSubject();
    } catch (JwtException | IllegalArgumentException e) {
      return null;
    }
  }
}