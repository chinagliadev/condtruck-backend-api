package com.chinaglia.condtruck.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

import com.chinaglia.condtruck.DTO.request.UsuarioRequest;
import com.chinaglia.condtruck.globalException.EmailJaExisteException;
import com.chinaglia.condtruck.mapper.UsuarioMapper;
import com.chinaglia.condtruck.model.Usuario;
import com.chinaglia.condtruck.repository.UsuarioRepository;


@Service
public class UsuarioService implements UserDetailsService {

  private final PasswordEncoder passwordEncoder;
  private final UsuarioRepository usuarioRepository;
  private final UsuarioMapper usuarioMapper;

  public UsuarioService(UsuarioRepository usuarioRepository, UsuarioMapper usuarioMapper,
      PasswordEncoder passwordEncoder) {
    this.usuarioRepository = usuarioRepository;
    this.usuarioMapper = usuarioMapper;
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * Cadastra um novo usuário, verificando a unicidade do e-mail e
   * armazenando a senha em formato criptográfico.
   *
   * @param request dados necessários para o cadastro do usuário
   * @throws EmailJaExisteException caso já exista um usuário cadastrado com o e-mail informado
   */
  @Transactional
  public void criarUsuario(UsuarioRequest request) {
    String email = request.email().trim().toLowerCase(Locale.ROOT);

    if (usuarioRepository.existsByEmail(email)) {
      throw new EmailJaExisteException("E-mail informado já possui cadastro");
    }

    Usuario usuario = usuarioMapper.toUsuario(request);
    usuario.setEmail(email);
    usuario.setSenha(passwordEncoder.encode(request.senha()));

    usuarioRepository.save(usuario);
  }

  /**
   * Recupera os dados de um usuário pelo e-mail para autenticação
   * junto ao Spring Security.
   *
   * @param email endereço de e-mail utilizado como identificador de autenticação
   * @return detalhes do usuário utilizados pelo mecanismo de autenticação
   * @throws UsernameNotFoundException caso não exista usuário associado ao e-mail informado
   */
  @Override
  @Transactional(readOnly = true)
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    String emailNormalizado = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    return usuarioRepository.findByEmail(emailNormalizado)
        .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
  }

}
