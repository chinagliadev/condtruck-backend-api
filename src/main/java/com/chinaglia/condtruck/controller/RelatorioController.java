package com.chinaglia.condtruck.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chinaglia.condtruck.Enum.StatusEntrega;
import com.chinaglia.condtruck.service.RelatorioEntregaService;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/relatorio")
@Tag(name = "Relatórios", description = "Exportação de relatórios de entregas.")
public class RelatorioController {

  private final RelatorioEntregaService service;

  public RelatorioController(RelatorioEntregaService service) {
    this.service = service;
  }

  /**
   * Consulta as entregas com suporte a filtros e paginação.
   *
   * @param termo       termo utilizado na pesquisa
   * @param pageable    parâmetros de paginação e ordenação
   * @param bloco       identificação do bloco do condomínio
   * @param apartamento identificação do apartamento
   * @return página contendo as entregas encontradas
   */
  @GetMapping
  @Operation(summary = "Exporta um relatório de entregas em planilha Excel.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Planilha gerada."),
      @ApiResponse(responseCode = "400", description = "Parâmetros inválidos."),
      @ApiResponse(responseCode = "401", description = "Não autenticado."),
      @ApiResponse(responseCode = "404", description = "Nenhuma entrega encontrada para os filtros.")
  })
  public ResponseEntity<byte[]> exportarEntregas(
      @Parameter(description = "Busca textual por dados da entrega, morador ou CPF.")
      @RequestParam(required = false, defaultValue = "") String termo,
      @Parameter(description = "Filtra pelo bloco do condomínio.")
      @RequestParam(required = false, defaultValue = "") String bloco,
      @Parameter(description = "Filtra pelo apartamento.")
      @RequestParam(required = false, defaultValue = "") String apartamento,
      @Parameter(description = "Filtra pelo status da entrega.")
      @RequestParam(required = false) StatusEntrega status,
      @Parameter(description = "Data inicial do período (formato ISO: yyyy-MM-dd).")
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
      @Parameter(description = "Data final do período (formato ISO: yyyy-MM-dd).")
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {

    byte[] arquivo = service.gerarRelatorio(termo, bloco, apartamento, status, dataInicio, dataFim);

    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"entregas.xlsx\"")
        .body(arquivo);
  }

}
