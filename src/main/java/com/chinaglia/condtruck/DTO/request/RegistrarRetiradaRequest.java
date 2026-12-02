package com.chinaglia.condtruck.DTO.request;

import jakarta.validation.constraints.NotNull;

public record RegistrarRetiradaRequest(
  @NotNull 
  Long moradorId
) {
  
}
