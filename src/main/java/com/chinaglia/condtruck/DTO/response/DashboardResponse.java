package com.chinaglia.condtruck.DTO.response;

public record DashboardResponse(
    Long chegaramHoje,
    Long entreguesHoje,
    Long pendentesMaisTresDias,
    Long pendentesAgora
) {}