package com.chinaglia.condtruck.controller;

import java.time.Duration;
import java.util.Map;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.chinaglia.condtruck.DTO.request.LoginRequest;
import com.chinaglia.condtruck.DTO.request.UsuarioRequest;
import com.chinaglia.condtruck.model.Usuario;
import com.chinaglia.condtruck.security.LoginAttemptService;
import com.chinaglia.condtruck.security.TokenService;
import com.chinaglia.condtruck.service.UsuarioService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação e usuários", description = "Cadastro, autenticação e dados do usuário.")
public class UsuarioController {

  private final UsuarioService usuarioService;
  private final AuthenticationManager authenticationManager;
  private final LoginAttemptService loginAttemptService;
  private final TokenService tokenService;

  @Value("${api.security.token.expiration-minutes}")
  private long expirationMinutes;

  @Value("${api.security.cookie.secure:false}")
  private boolean cookieSecure;

 
  public UsuarioController(UsuarioService usuarioService,
      AuthenticationManager authenticationManager,
      LoginAttemptService loginAttemptService,
      TokenService tokenService) {
    this.usuarioService = usuarioService;
    this.authenticationManager = authenticationManager;
    this.loginAttemptService = loginAttemptService;
    this.tokenService = tokenService;
  }

  /**
   * Verifica a disponibilidade da rota de autenticação.
   *
   * @return mensagem indicando que a rota está funcionando
   */
  @GetMapping
  @Operation(summary = "Verifica a disponibilidade da rota de autenticação.")
  @ApiResponse(responseCode = "200", description = "Rota disponível.")
  public String status() {
    return "Rota funcionando";
  }

  /**
   * Realiza o cadastro de um novo usuário no sistema.
   *
   * @param request dados necessários para o cadastro do usuário
   * @return resposta HTTP 201 (Created) após o cadastro
   */
  @PostMapping
  @Operation(summary = "Cadastra um novo usuário.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Usuário cadastrado."),
      @ApiResponse(responseCode = "400", description = "Dados inválidos."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<Void> criarUsuario(@RequestBody @Valid UsuarioRequest request) {
    usuarioService.criarUsuario(request);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  /**
   * Autentica o usuário utilizando suas credenciais e gera um token JWT,
   * disponibilizado por meio de um cookie HTTP-only.
   *
   * @param request credenciais de acesso contendo e-mail e senha
   * @param response resposta HTTP utilizada para adicionar o cookie de autenticação
   * @return resposta HTTP 200 (OK) após a autenticação
   * @throws org.springframework.security.core.AuthenticationException caso as credenciais sejam inválidas
   */
  @PostMapping("/login")
  @Operation(summary = "Autentica o usuário e gera um token JWT.")
  @SecurityRequirements(value = {})
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Autenticação realizada com sucesso."),
      @ApiResponse(responseCode = "400", description = "Credenciais em formato inválido."),
      @ApiResponse(responseCode = "401", description = "Credenciais inválidas."),
      @ApiResponse(responseCode = "429", description = "Muitas tentativas de login.")
  })
  public ResponseEntity<Void> login(@RequestBody @Valid LoginRequest request,
      HttpServletRequest servletRequest, HttpServletResponse response) {
    String email = request.email().trim().toLowerCase(Locale.ROOT);
    String ip = servletRequest.getRemoteAddr();

    if (loginAttemptService.isBlocked(email, ip)) {
      return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
    }

    var authToken = new UsernamePasswordAuthenticationToken(email, request.senha());
    Authentication auth;
    try {
      auth = authenticationManager.authenticate(authToken);
    } catch (BadCredentialsException exception) {
      loginAttemptService.recordFailure(email, ip);
      if (loginAttemptService.isBlocked(email, ip)) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
      }
      throw exception;
    }
    loginAttemptService.reset(email, ip);

    UserDetails usuario = (UserDetails) auth.getPrincipal();
    String token = tokenService.gerarToken(usuario);

    ResponseCookie cookie = ResponseCookie.from("token", token)
        .httpOnly(true)
        .secure(cookieSecure)
        .sameSite("Lax")
        .path("/")
        .maxAge(Duration.ofMinutes(expirationMinutes))
        .build();

    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    return ResponseEntity.ok().build();
  }

  /**
   * Encerra a sessão do usuário removendo o cookie de autenticação
   * do navegador por meio de sua expiração imediata.
   *
   * @param response resposta HTTP utilizada para invalidar o cookie
   * @return resposta HTTP 204 (No Content) após o logout
   */
  @PostMapping("/logout")
  @Operation(summary = "Encerra a sessão do usuário.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Sessão encerrada."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<Void> logout(HttpServletResponse response) {
    ResponseCookie cookie = ResponseCookie.from("token", "")
        .httpOnly(true)
        .secure(cookieSecure)
        .sameSite("Lax")
        .path("/")
        .maxAge(0)
        .build();

    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    return ResponseEntity.noContent().build();
  }

  /**
   * Recupera os dados básicos do usuário autenticado na sessão atual.
   *
   * @param usuario usuário autenticado, disponibilizado pelo Spring Security
   * @return informações do usuário contendo nome e e-mail
   */
  @GetMapping("/me")
  @Operation(summary = "Consulta os dados do usuário autenticado.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Dados do usuário retornados."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<Map<String, String>> me(@AuthenticationPrincipal Usuario usuario) {
    return ResponseEntity.ok(Map.of(
        "nome", usuario.getNome(),
        "email", usuario.getEmail()));
  }
}