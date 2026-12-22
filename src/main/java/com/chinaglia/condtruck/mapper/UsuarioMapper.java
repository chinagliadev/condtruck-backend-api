package com.chinaglia.condtruck.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.chinaglia.condtruck.DTO.request.UsuarioRequest;
import com.chinaglia.condtruck.model.Usuario;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "moradores", ignore = true)
    @Mapping(target = "entregas", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    Usuario toUsuario(UsuarioRequest usuarioRequest);

}