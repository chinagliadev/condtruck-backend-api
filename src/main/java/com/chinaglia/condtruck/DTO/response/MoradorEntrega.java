package com.chinaglia.condtruck.DTO.response;

import org.springframework.data.domain.Page;

public record MoradorEntrega(
  MoradorResponse morador,
  Page <EntregaResponse> entregas 
) {
  
}
