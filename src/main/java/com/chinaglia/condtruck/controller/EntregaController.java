package com.chinaglia.condtruck.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.chinaglia.condtruck.DTO.request.EntregaRequest;
import com.chinaglia.condtruck.DTO.request.RegistrarRetiradaRequest;
import com.chinaglia.condtruck.DTO.response.DashboardResponse;
import com.chinaglia.condtruck.DTO.response.EntregaPorDiaResponse;
import com.chinaglia.condtruck.DTO.response.EntregaPorMesResponse;
import com.chinaglia.condtruck.DTO.response.EntregaResponse;
import com.chinaglia.condtruck.DTO.response.ListaEntregasParadasHaMaisTempo;
import com.chinaglia.condtruck.DTO.response.PlataformaPorEntregaResponse;
import com.chinaglia.condtruck.DTO.response.UltimasMovimentacoes;
import com.chinaglia.condtruck.Enum.StatusEntrega;
import com.chinaglia.condtruck.service.EntregaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/entrega")
public class EntregaController {

  private final EntregaService service;

  public EntregaController(EntregaService service) {
    this.service = service;
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<Void> salvar(
      @RequestPart("entrega") @Valid EntregaRequest entregaRequest,
      @RequestPart(value = "foto", required = false) MultipartFile foto) throws IOException {
    service.salvarEntrega(entregaRequest, foto);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  /**
   * Atualiza os dados de uma entrega existente.
   *
   * @param entregaRequest dados atualizados da entrega
   * @param id             identificador da entrega
   * @return resposta HTTP 204 (No Content) após a atualização
   */
  @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<Void> atualizar(
      @RequestPart("entrega") @Valid EntregaRequest entregaRequest,
      @RequestPart(value = "foto", required = false) MultipartFile foto,
      @PathVariable Long id) throws IOException {
    service.atualizar(entregaRequest, foto, id);
    return ResponseEntity.noContent().build();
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
  public ResponseEntity<Page<EntregaResponse>> findAllEntrega(
      @RequestParam(required = false, defaultValue = "") String termo,
      @RequestParam(required = false, defaultValue = "") String bloco,
      @RequestParam(required = false, defaultValue = "") String apartamento,
      @RequestParam(required = false) StatusEntrega status,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
      @PageableDefault(size = 10, sort = "id") Pageable pageable) {
    return ResponseEntity.ok(
        service.findAllMorador(pageable, termo, bloco, apartamento, status, dataInicio, dataFim));
  }

  /**
   * Busca uma entrega pelo identificador.
   *
   * @param id identificador da entrega
   * @return dados da entrega encontrada
   */
  @GetMapping("/{id}")
  public ResponseEntity<EntregaResponse> findByIdEntrega(@PathVariable Long id) {
    return ResponseEntity.ok(service.findByIdEntrega(id));
  }

  /**
   * Registra a retirada de uma entrega.
   *
   * @param registrarRetiradaRequest dados necessários para registrar a retirada
   * @param id                       identificador da entrega
   * @return resposta HTTP 204 (No Content) após a retirada
   */
  @PatchMapping("retirar/{id}")
  public ResponseEntity<Void> retirarEntrega(@RequestBody @Valid RegistrarRetiradaRequest registrarRetiradaRequest,
      @PathVariable Long id) {
    service.retirarEntrega(registrarRetiradaRequest, id);
    return ResponseEntity.noContent().build();
  }

  /**
   * Recupera os indicadores consolidados para o dashboard.
   *
   * @return dados estatísticos das entregas
   */
  @GetMapping("/dashboard")
  public ResponseEntity<DashboardResponse> entregasDashboard() {
    return ResponseEntity.ok(service.entregasDashboard());
  }

  /**
   * Consulta as últimas movimentações registradas.
   *
   * @return lista das movimentações recentes
   */
  @GetMapping("/movimentacao")
  public ResponseEntity<List<UltimasMovimentacoes>> movimentacao() {
    return ResponseEntity.ok(service.movimentacoes());
  }

  /**
   * Consulta a quantidade de entregas agrupadas por plataforma.
   *
   * @return lista de entregas agrupadas por plataforma
   */
  @GetMapping("/plataformas-entrega")
  public ResponseEntity<List<PlataformaPorEntregaResponse>> plataformaPorEntrega() {
    return ResponseEntity.ok(service.plataformaPorEntregas());
  }

  /**
   * Consulta a quantidade de entregas agrupadas por mês.
   *
   * @return lista de entregas agrupadas mensalmente
   */
  @GetMapping("/entrega-por-mes")
  public ResponseEntity<List<EntregaPorMesResponse>> entregaPorMes() {
    return ResponseEntity.ok(service.EntregaPorMes());
  }

  /**
   * Consulta a quantidade de entregas agrupadas por dia.
   *
   * @return lista de entregas agrupadas diariamente
   */
  @GetMapping("/entrega-por-dia")
  public ResponseEntity<List<EntregaPorDiaResponse>> entregaPorDia() {
    return ResponseEntity.ok(service.entregaPorDia());
  }

  /**
   * Recupera as entregas que permanecem aguardando retirada há mais tempo.
   *
   * @return lista de entregas ordenadas pelo tempo de permanência
   */
  @GetMapping("/entrega-parada-por-mais-tempo")
  public ResponseEntity<List<ListaEntregasParadasHaMaisTempo>> listaEntregasParadasHaMaisTempo() {
    return ResponseEntity.ok(service.listaEntregasParadasHaMaisTempo());
  }
}
