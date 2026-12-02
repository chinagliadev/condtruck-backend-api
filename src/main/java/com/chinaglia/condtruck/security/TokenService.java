package com.chinaglia.condtruck.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;

@Service
public class TokenService {

  @Value("${api.security.token.secret}")
  private String secret;

  @Value("${api.security.token.expiration-minutes}")
  private long expirationMinutes;

  private static final String ISSUER = "condtruck-api";

  public String gerarToken(UserDetails usuario) {
    Instant agora = Instant.now();
    return JWT.create()
        .withIssuer(ISSUER)
        .withSubject(usuario.getUsername())
        .withIssuedAt(agora)
        .withExpiresAt(agora.plus(expirationMinutes, ChronoUnit.MINUTES))
        .sign(Algorithm.HMAC256(secret));
  }

  public String validarToken(String token) {
    try {
      return JWT.require(Algorithm.HMAC256(secret))
          .withIssuer(ISSUER)
          .build()
          .verify(token)
          .getSubject();
    } catch (JWTVerificationException e) {
      return null;
    }
  }
}