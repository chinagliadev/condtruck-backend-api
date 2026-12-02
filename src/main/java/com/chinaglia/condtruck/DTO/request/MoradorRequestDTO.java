package com.chinaglia.condtruck.DTO.request;

import org.hibernate.validator.constraints.br.CPF;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MoradorRequestDTO(

  @NotBlank(message = "informe o nome") 
  String nome,

  @NotBlank(message = "Informe o CPF")
  @CPF(message = "CPF inválido")
  @Pattern(regexp = "^[0-9]{11}$", message = "Informe o CPF apenas com números")
  String cpf,

  @NotBlank(message = "O telefone é obrigatório")
  @Pattern(
    regexp = "^[1-9]{2}(?:[2-8][0-9]{7}|9[0-9]{8})$",
    message = "Telefone inválido. Informe o DDD + número (apenas dígitos, ex: 19999998888)"
  )
  String telefone,
  
  @NotBlank (message = "Informe o bloco")
  String bloco,
  
  @NotBlank (message = "Informe o apartamento")
  String apartamento
) 
{
}  
