package com.chinaglia.condtruck.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.chinaglia.condtruck.model.Usuario;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>{
  
  boolean existsByEmail(String email);

  @Query("SELECT u FROM Usuario u WHERE u.email = :email")
  Optional<Usuario> findByEmail(String email);

}
