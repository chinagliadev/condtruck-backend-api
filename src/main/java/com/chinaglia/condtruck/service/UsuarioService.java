package com.chinaglia.condtruck.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

  public void criarUsuario(UsuarioRequest request) {

    if (usuarioRepository.existsByEmail(request.email())) {
      throw new EmailJaExisteException("Email informado já possui cadastro");
    }

    Usuario usuario = usuarioMapper.toUsuario(request);
    usuario.setSenha(passwordEncoder.encode(request.senha()));

    usuarioRepository.save(usuario);
  }

  @Override
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    return usuarioRepository.findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
  }

}
