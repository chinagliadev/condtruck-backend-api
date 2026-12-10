package com.chinaglia.condtruck.repository;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.chinaglia.condtruck.DTO.response.DashboardResponse;
import com.chinaglia.condtruck.DTO.response.EntregaPorDiaResponse;
import com.chinaglia.condtruck.DTO.response.EntregaPorMesResponse;
import com.chinaglia.condtruck.DTO.response.ListaEntregasParadasHaMaisTempo;
import com.chinaglia.condtruck.DTO.response.PlataformaPorEntregaResponse;
import com.chinaglia.condtruck.DTO.response.UltimasMovimentacoes;
import com.chinaglia.condtruck.Enum.Status;
import com.chinaglia.condtruck.Enum.StatusEntrega;
import com.chinaglia.condtruck.model.Entrega;

public interface EntregaRepository extends JpaRepository<Entrega, Long> {

    @Query("""
                SELECT e FROM Entrega e
                WHERE e.destinatario.status = :statusDestinatario
                  AND (
                        :termo = ''
                        OR LOWER(e.destinatario.nome) LIKE LOWER(CONCAT('%', :termo, '%'))
                        OR e.destinatario.cpf LIKE CONCAT('%', :termo, '%')
                      )
                  AND (:bloco = ''       OR e.destinatario.bloco = :bloco)
                  AND (:apartamento = '' OR e.destinatario.apartamento = :apartamento)
                  AND (:statusEntrega IS NULL OR e.status = :statusEntrega)
                  AND (:de  IS NULL OR e.dataHoraChegada >= :de)
                  AND (:ate IS NULL OR e.dataHoraChegada <  :ate)
            """)
    Page<Entrega> buscar(
            @Param("statusDestinatario") Status statusDestinatario,
            @Param("termo") String termo,
            @Param("bloco") String bloco,
            @Param("apartamento") String apartamento,
            @Param("statusEntrega") StatusEntrega statusEntrega,
            @Param("de") Instant de,
            @Param("ate") Instant ate,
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

    @Query(value = """
             		SELECT plataforma as plataforma, count(plataforma) as quantidade
            FROM tb_entrega
            GROUP BY plataforma;
             		""", nativeQuery = true)
    List<PlataformaPorEntregaResponse> plataformaPorEntregas();

    @Query(value = """
             		SELECT
                MONTH(data_hora_chegada) AS mes,
                COUNT(*) AS quantidade_entrega
            FROM tb_entrega
            WHERE data_hora_chegada >= DATE_FORMAT(CURDATE(), '%Y-01-01 00:00:00')
              AND data_hora_chegada < DATE_FORMAT(CURDATE() + INTERVAL 1 YEAR, '%Y-01-01 00:00:00')
            GROUP BY MONTH(data_hora_chegada)
            ORDER BY mes;
             		""", nativeQuery = true)
    List<EntregaPorMesResponse> EntregaPorMes();

    @Query(value = """
            SELECT
                DATE_FORMAT(data_hora_chegada, '%d/%m') AS dia,
                COUNT(*) AS quantidade
            FROM tb_entrega
            WHERE data_hora_chegada >= CURDATE() - INTERVAL 30 DAY
            GROUP BY DATE_FORMAT(data_hora_chegada, '%d/%m')
            ORDER BY MIN(data_hora_chegada)
            """, nativeQuery = true)
    List<EntregaPorDiaResponse> entregaPorDia();

    @Query(value = """
                     SELECT
                morador.nome AS nome,
                morador.apartamento AS apartamento,
                morador.bloco AS bloco,
                entrega.plataforma AS plataforma,
                entrega.status AS status_entrega,
                entrega.data_hora_chegada AS chegada,
                DATEDIFF(CURDATE(), entrega.data_hora_chegada) as dias_passados
            FROM tb_entrega AS entrega
            JOIN tb_moradores AS morador
                ON morador.id = entrega.morador_id
            WHERE entrega.status = 'AGUARDANDO_RETIRADA'
            AND morador.status = 'ATIVO'
            ORDER BY entrega.data_hora_chegada ASC
            LIMIT 10;
                     """, nativeQuery = true)
    List<ListaEntregasParadasHaMaisTempo> listaEntregasParadasHaMaisTempo();

    @Query("""
            SELECT e FROM Entrega e
            JOIN FETCH e.destinatario d
            WHERE (:statusDestinatario IS NULL OR d.status = :statusDestinatario)
              AND (:termo = ''
                   OR LOWER(d.nome) LIKE LOWER(CONCAT('%', :termo, '%'))
                   OR d.cpf LIKE CONCAT('%', :termo, '%'))
              AND (:bloco = '' OR d.bloco = :bloco)
              AND (:apartamento = '' OR d.apartamento = :apartamento)
              AND (:statusEntrega IS NULL OR e.status = :statusEntrega)
              AND e.dataHoraChegada >= :de
              AND e.dataHoraChegada < :ate
            ORDER BY e.dataHoraChegada ASC
            """)
    List<Entrega> buscarEntregasRelatorio(
            @Param("statusDestinatario") Status statusDestinatario,
            @Param("termo") String termo,
            @Param("bloco") String bloco,
            @Param("apartamento") String apartamento,
            @Param("statusEntrega") StatusEntrega statusEntrega,
            @Param("de") Instant de,
            @Param("ate") Instant ate);

}
