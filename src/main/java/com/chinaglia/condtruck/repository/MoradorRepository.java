package com.chinaglia.condtruck.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chinaglia.condtruck.Enum.Status;
import com.chinaglia.condtruck.model.Entrega;
import com.chinaglia.condtruck.model.Morador;

public interface MoradorRepository extends JpaRepository<Morador, Long> {

  Optional<Morador> findByIdAndStatusNot(Long id, Status status);

  Page<Morador> findAllByStatusNotAndNomeContainingIgnoreCase(Status status, String termo, Pageable pageable);

  boolean existsByCpf(String cpf);

  boolean existsByCpfAndIdNot(String cpf, Long id);

  @Query("""
      SELECT e FROM Entrega e
      JOIN e.destinatario m
      JOIN e.recebidaPor r
      WHERE m.id = :id
        AND (:termo = ''
             OR LOWER(e.descricao) LIKE LOWER(CONCAT('%', :termo, '%'))
             OR LOWER(REPLACE(CAST(e.plataforma AS string), '_', ' ')) LIKE LOWER(CONCAT('%', :termo, '%'))
             OR LOWER(r.nome) LIKE LOWER(CONCAT('%', :termo, '%')))
      """)
  Page<Entrega> buscaEntregasPorMorador(
      @Param("id") Long id,
      @Param("termo") String termo,
      Pageable pageable);

  @Query("""
      SELECT m FROM Morador m
      WHERE m.status <> :status
        AND (:termo = ''
             OR LOWER(m.nome) LIKE LOWER(CONCAT('%', :termo, '%'))
             OR m.cpf LIKE CONCAT('%', :termo, '%'))
        AND (:bloco = '' OR m.bloco = :bloco)
        AND (:apartamento = '' OR m.apartamento = :apartamento)
      """)
  Page<Morador> buscar(
      @Param("status") Status status,
      @Param("termo") String termo,
      @Param("bloco") String bloco,
      @Param("apartamento") String apartamento,
      Pageable pageable);

  @Query("SELECT DISTINCT m.bloco FROM Morador m ORDER BY m.bloco")
  List<String> buscarBlocos();
  
}