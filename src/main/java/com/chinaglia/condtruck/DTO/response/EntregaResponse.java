package com.chinaglia.condtruck.DTO.response;

import java.time.Instant;

public record EntregaResponse(
  Long id,
  Long moradorId,
  String destinatario,
  String plataforma,
  String descricao,
  Instant recebidoEm,
  String recebidoPor,
  Instant dataRetirada,
  String status,
  String retiradaPor,
  String fotoUrl
) {
  
}
