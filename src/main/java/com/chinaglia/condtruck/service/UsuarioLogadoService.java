package com.chinaglia.condtruck.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.chinaglia.condtruck.model.Usuario;

@Service 
public class UsuarioLogadoService {

  public Usuario get()  {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();

    if (auth == null || !(auth.getPrincipal() instanceof Usuario usuario)) {
      throw new IllegalStateException("Nenhum usuário autenticado");
    }
    return usuario;
  }

}
