package com.chinaglia.condtruck.DTO.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
  
  @NotBlank(message = "Informe o nome completo") 
  String nome,

  @NotBlank (message = "Informe o email")
  String email,

  @NotBlank (message = "Informe a senha")
  @Size(min=8, message = "A senha deve ter no mínimo 8 caracteres")
  String senha
  
) {
  
}
