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

@RestController
@RequestMapping("/relatorio")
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
  public ResponseEntity<byte[]> exportarEntregas(
      @RequestParam(required = false, defaultValue = "") String termo,
      @RequestParam(required = false, defaultValue = "") String bloco,
      @RequestParam(required = false, defaultValue = "") String apartamento,
      @RequestParam(required = false) StatusEntrega status,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {

    byte[] arquivo = service.gerarRelatorio(termo, bloco, apartamento, status, dataInicio, dataFim);

    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"entregas.xlsx\"")
        .body(arquivo);
  }

}
