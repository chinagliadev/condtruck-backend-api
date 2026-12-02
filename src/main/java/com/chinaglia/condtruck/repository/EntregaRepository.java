package com.chinaglia.condtruck.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chinaglia.condtruck.DTO.response.DashboardResponse;
import com.chinaglia.condtruck.DTO.response.PlataformaPorEntregaResponse;
import com.chinaglia.condtruck.DTO.response.UltimasMovimentacoes;
import com.chinaglia.condtruck.Enum.Status;
import com.chinaglia.condtruck.Enum.StatusEntrega;
import com.chinaglia.condtruck.model.Entrega;

public interface EntregaRepository extends JpaRepository<Entrega, Long> {

    @Query("""
            SELECT e FROM Entrega e
            WHERE e.destinatario.status = :status
              AND (:termo = ''
                   OR LOWER(e.destinatario.nome) LIKE LOWER(CONCAT('%', :termo, '%')))
              AND (:bloco = '' OR e.destinatario.bloco = :bloco)
              AND (:apartamento = '' OR e.destinatario.apartamento = :apartamento)
            """)
    Page<Entrega> buscar(
            @Param("status") Status status,
            @Param("termo") String termo,
            @Param("bloco") String bloco,
            @Param("apartamento") String apartamento,
            Pageable pageable);

    @Query("SELECT e FROM Entrega e WHERE e.id = :id AND e.status = :status")
    Optional<Entrega> buscarPorIdEStatus(@Param("id") Long id, @Param("status") StatusEntrega status);

    @Query(value = """
            SELECT
                COUNT(CASE
                    WHEN data_hora_chegada >= CURDATE()
                     AND data_hora_chegada < CURDATE() + INTERVAL 1 DAY
                    THEN 1
                END) AS chegaramHoje,

                COUNT(CASE
                    WHEN data_hora_retirada >= CURDATE()
                     AND data_hora_retirada < CURDATE() + INTERVAL 1 DAY
                    THEN 1
                END) AS entreguesHoje,

                COUNT(CASE
                    WHEN status = 'AGUARDANDO_RETIRADA'
                     AND data_hora_chegada < CURDATE() - INTERVAL 3 DAY
                    THEN 1
                END) AS pendentesMaisTresDias,

                COUNT(CASE
                    WHEN status = 'AGUARDANDO_RETIRADA'
                    THEN 1
                END) AS pendentesAgora
            FROM tb_entrega
            """, nativeQuery = true)
    DashboardResponse entregaDashboard();

    @Query(value = """
            SELECT
                morador.nome AS nome,
                morador.apartamento AS apartamento,
                morador.bloco AS bloco,
                morador.cpf AS cpf,
                entrega.status AS statusEntrega,
                entrega.data_hora_chegada AS chegada,
                entrega.plataforma AS plataforma
            FROM tb_entrega AS entrega
            INNER JOIN tb_moradores AS morador
                ON morador.id = entrega.morador_id
            ORDER BY entrega.id DESC
            LIMIT 10
            """, nativeQuery = true)
    List<UltimasMovimentacoes> movimentacoes();
    
    @Query(value="""
    		SELECT plataforma as plataforma, count(plataforma) as quantidade
			FROM tb_entrega
			GROUP BY plataforma;
    		""", nativeQuery = true)
    List<PlataformaPorEntregaResponse> plataformaPorEntregas();
}
