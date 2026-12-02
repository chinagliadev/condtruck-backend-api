package com.chinaglia.condtruck.DTO.response;

public record MoradorResponse(
  Long id,
  String nome,
  String telefone,
  String apartamento,
  String bloco,
  String cpf
) {
  
}
