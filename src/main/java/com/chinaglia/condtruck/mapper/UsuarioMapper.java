package com.chinaglia.condtruck.mapper;

import org.mapstruct.Mapper;

import com.chinaglia.condtruck.DTO.request.UsuarioRequest;
import com.chinaglia.condtruck.model.Usuario;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    Usuario toUsuario(UsuarioRequest usuarioRequest);

}