package com.chinaglia.condtruck.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chinaglia.condtruck.Enum.Status;
import com.chinaglia.condtruck.Enum.StatusEntrega;
import com.chinaglia.condtruck.globalException.PeriodoRelatorioInvalidoException;
import com.chinaglia.condtruck.globalException.RelatorioSemDadosException;
import com.chinaglia.condtruck.model.Entrega;
import com.chinaglia.condtruck.repository.EntregaRepository;
import com.chinaglia.condtruck.service.export.ExcelExport;

@Service
public class RelatorioEntregaService {

  private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

  private static final long LIMITE_DIAS_PERIODO = 366;

  private static final List<String> CABECALHOS = List.of("Destinatário", "Bloco", "Apartamento", "Status", "Data de chegada");

  private final EntregaRepository repository;
  private final ExcelExport export;

  public RelatorioEntregaService(EntregaRepository repository, ExcelExport export) {
    this.repository = repository;
    this.export = export;
  }

  /**
   * Gera o relatório de entregas em Excel.
   *
   * Sem nenhuma data informada (caso da pesquisa por nome/CPF na tela),
   * considera o último ano até hoje, igual à listagem que não filtra período.
   */
   @Transactional(readOnly = true)
  public byte[] gerarRelatorio(String termo, String bloco, String apartamento, StatusEntrega statusEntrega,
      LocalDate dataInicio, LocalDate dataFim) {

    String termoBusca = normalizarTermo(termo);
    String blocoBusca = bloco == null ? "" : bloco.trim();
    String apartamentoBusca = apartamento == null ? "" : apartamento.trim();

    LocalDate hoje = LocalDate.now(ZONA);
    LocalDate fim = dataFim != null ? dataFim : (dataInicio != null ? dataInicio : hoje);
    LocalDate inicio = dataInicio != null ? dataInicio
        : (dataFim != null ? dataFim : hoje.minusDays(LIMITE_DIAS_PERIODO));

    validarPeriodo(inicio, fim);

    Instant de = inicio.atStartOfDay(ZONA).toInstant();
    Instant ate = fim.plusDays(1).atStartOfDay(ZONA).toInstant();

    List<Entrega> entregas = repository.buscarEntregasRelatorio(
        Status.ATIVO, termoBusca, blocoBusca, apartamentoBusca, statusEntrega, de, ate);

    if (entregas.isEmpty()) {
      throw new RelatorioSemDadosException("Nenhuma entrega encontrada com os filtros informados");
    }

    return export.gerarRelatorio(entregas, "Entregas", CABECALHOS);
  }

  /**
   * Se o termo for um CPF (dígitos, pontos, traços e espaços), remove a máscara
   * para corresponder ao CPF armazenado apenas com números. O nome é mantido como informado.
   */
  private String normalizarTermo(String termo) {
    if (termo == null) {
      return "";
    }

    String limpo = termo.trim();

    if (!limpo.isEmpty() && limpo.matches("[\\d.\\-\\s]+")) {
      return limpo.replaceAll("\\D", "");
    }

    return limpo;
  }

  private void validarPeriodo(LocalDate inicio, LocalDate fim) {
    if (fim.isBefore(inicio)) {
      throw new PeriodoRelatorioInvalidoException("A data final não pode ser anterior à data inicial");
    }

    if (ChronoUnit.DAYS.between(inicio, fim) > LIMITE_DIAS_PERIODO) {
      throw new PeriodoRelatorioInvalidoException(
          "O período máximo permitido é de " + LIMITE_DIAS_PERIODO + " dias");
    }
  }
}