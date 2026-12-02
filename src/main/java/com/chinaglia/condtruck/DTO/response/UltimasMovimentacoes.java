package com.chinaglia.condtruck.DTO.response;

import java.time.Instant;

import com.chinaglia.condtruck.Enum.Plataforma;
import com.chinaglia.condtruck.Enum.StatusEntrega;

public record UltimasMovimentacoes(
    String nome,
    String apartamento,
    String bloco,
    String cpf,
    StatusEntrega statusEntrega,
    Instant chegada, 
    Plataforma plataforma
  ) {

}
