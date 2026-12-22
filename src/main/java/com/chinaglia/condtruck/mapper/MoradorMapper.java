package com.chinaglia.condtruck.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.chinaglia.condtruck.DTO.request.MoradorRequestDTO;
import com.chinaglia.condtruck.DTO.response.MoradorResponse;
import com.chinaglia.condtruck.model.Morador;

@Mapper(componentModel = "spring")
public interface MoradorMapper {

  MoradorResponse toDTO(Morador morador);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "usuario", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "entregas", ignore = true)
  Morador toEntity(MoradorRequestDTO request);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "usuario", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "entregas", ignore = true)
  void updateEntity(MoradorRequestDTO request, @MappingTarget Morador morador);
}
