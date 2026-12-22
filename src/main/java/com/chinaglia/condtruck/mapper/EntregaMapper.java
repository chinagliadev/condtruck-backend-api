package com.chinaglia.condtruck.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.chinaglia.condtruck.DTO.request.EntregaRequest;
import com.chinaglia.condtruck.DTO.response.EntregaResponse;
import com.chinaglia.condtruck.Enum.Plataforma;
import com.chinaglia.condtruck.Enum.StatusEntrega;
import com.chinaglia.condtruck.model.Entrega;

@Mapper(componentModel = "spring")
public interface EntregaMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "dataHoraChegada", ignore = true)
  @Mapping(target = "dataHoraRetirada", ignore = true)
  @Mapping(target = "recebidaPor", ignore = true)
  @Mapping(target = "destinatario", ignore = true)
  @Mapping(target = "retiradoPor", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "caminhoFoto", ignore = true)
  Entrega toEntity(EntregaRequest request);

  @Mapping(source = "destinatario.id", target = "moradorId")
  @Mapping(source = "destinatario.nome", target = "destinatario")
  @Mapping(source = "dataHoraChegada", target = "recebidoEm")
  @Mapping(source = "recebidaPor.nome", target = "recebidoPor")
  @Mapping(source = "dataHoraRetirada", target = "dataRetirada")
  @Mapping(source = "retiradoPor.nome", target = "retiradaPor")
  @Mapping(source = ".", target = "fotoUrl", qualifiedByName = "montarFotoUrl")
  EntregaResponse toDto(Entrega entrega);

  default String map(StatusEntrega status) {
    return status != null ? status.getDescricao() : null;
  }

  default String map(Plataforma plataforma) {
    return plataforma != null ? plataforma.getDescricao() : null;
  }

  @Named("montarFotoUrl")
  default String montarFotoUrl(Entrega entrega) {
    if (entrega.getCaminhoFoto() == null) {
      return null;
    }
    return ServletUriComponentsBuilder.fromCurrentContextPath()
        .path("/entrega/")
        .path(String.valueOf(entrega.getId()))
        .path("/foto")
        .toUriString();
  }
}