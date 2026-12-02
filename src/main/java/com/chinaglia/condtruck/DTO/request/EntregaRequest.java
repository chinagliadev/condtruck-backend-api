package com.chinaglia.condtruck.DTO.request;

import com.chinaglia.condtruck.Enum.Plataforma;

import jakarta.validation.constraints.NotNull;

public record EntregaRequest(
    @NotNull(message = "Informe a plataforma")
    Plataforma plataforma,

    @NotNull(message = "Informe o morador da entrega")
    Long moradorId,

    String descricao
) {
}