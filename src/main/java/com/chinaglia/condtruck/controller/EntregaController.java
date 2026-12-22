package com.chinaglia.condtruck.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Entregas", description = "Cadastro, consulta e movimentação das entregas.")
public class EntregaController {

  private final EntregaService service;

  public EntregaController(EntregaService service) {
    this.service = service;
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @Operation(summary = "Registra uma nova entrega.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Entrega registrada."),
      @ApiResponse(responseCode = "400", description = "Dados ou arquivo inválidos."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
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
  @Operation(summary = "Atualiza uma entrega existente.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Entrega atualizada."),
      @ApiResponse(responseCode = "400", description = "Dados ou arquivo inválidos."),
      @ApiResponse(responseCode = "401", description = "Não autenticado."),
      @ApiResponse(responseCode = "404", description = "Entrega não encontrada.")
  })
  public ResponseEntity<Void> atualizar(
      @RequestPart("entrega") @Valid EntregaRequest entregaRequest,
      @RequestPart(value = "foto", required = false) MultipartFile foto,
      @PathVariable Long id) throws IOException {
    service.atualizar(entregaRequest, foto, id);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{id}/foto")
  @Operation(summary = "Consulta a foto protegida de uma entrega.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Foto retornada."),
      @ApiResponse(responseCode = "401", description = "Não autenticado."),
      @ApiResponse(responseCode = "404", description = "Entrega ou foto não encontrada.")
  })
  public ResponseEntity<Resource> buscarFoto(@PathVariable Long id)
      throws IOException {
    Path caminhoFoto = service.buscarCaminhoFoto(id);

    Resource recurso;
    try {
      recurso = new UrlResource(caminhoFoto.toUri());
    } catch (MalformedURLException exception) {
      throw new IOException("Não foi possível acessar a foto da entrega", exception);
    }

    if (!recurso.exists() || !recurso.isReadable()) {
      throw new com.chinaglia.condtruck.globalException.RecursoNaoEncontradoException(
          "Foto da entrega não encontrada");
    }

    String contentType = java.nio.file.Files.probeContentType(caminhoFoto);
    if (contentType == null) {
      contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }

    return ResponseEntity.ok()
        .contentType(MediaType.parseMediaType(contentType))
        .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
        .body(recurso);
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
  @Operation(summary = "Consulta entregas com filtros e paginação.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Entregas retornadas."),
      @ApiResponse(responseCode = "400", description = "Parâmetros inválidos."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<Page<EntregaResponse>> findAllEntrega(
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
  @Operation(summary = "Busca uma entrega pelo identificador.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Entrega encontrada."),
      @ApiResponse(responseCode = "401", description = "Não autenticado."),
      @ApiResponse(responseCode = "404", description = "Entrega não encontrada.")
  })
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
  @Operation(summary = "Registra a retirada de uma entrega.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Retirada registrada."),
      @ApiResponse(responseCode = "400", description = "Dados da retirada inválidos."),
      @ApiResponse(responseCode = "401", description = "Não autenticado."),
      @ApiResponse(responseCode = "404", description = "Entrega não encontrada.")
  })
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
  @Operation(summary = "Consulta os indicadores do dashboard de entregas.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Indicadores retornados."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<DashboardResponse> entregasDashboard() {
    return ResponseEntity.ok(service.entregasDashboard());
  }

  /**
   * Consulta as últimas movimentações registradas.
   *
   * @return lista das movimentações recentes
   */
  @GetMapping("/movimentacao")
  @Operation(summary = "Consulta as últimas movimentações de entregas.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Movimentações retornadas."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<List<UltimasMovimentacoes>> movimentacao() {
    return ResponseEntity.ok(service.movimentacoes());
  }

  /**
   * Consulta a quantidade de entregas agrupadas por plataforma.
   *
   * @return lista de entregas agrupadas por plataforma
   */
  @GetMapping("/plataformas-entrega")
  @Operation(summary = "Consulta entregas agrupadas por plataforma.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Dados agrupados retornados."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<List<PlataformaPorEntregaResponse>> plataformaPorEntrega() {
    return ResponseEntity.ok(service.plataformaPorEntregas());
  }

  /**
   * Consulta a quantidade de entregas agrupadas por mês.
   *
   * @return lista de entregas agrupadas mensalmente
   */
  @GetMapping("/entrega-por-mes")
  @Operation(summary = "Consulta a quantidade de entregas por mês.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Dados mensais retornados."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<List<EntregaPorMesResponse>> entregaPorMes() {
    return ResponseEntity.ok(service.entregaPorMes());
  }

  /**
   * Consulta a quantidade de entregas agrupadas por dia.
   *
   * @return lista de entregas agrupadas diariamente
   */
  @GetMapping("/entrega-por-dia")
  @Operation(summary = "Consulta a quantidade de entregas por dia.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Dados diários retornados."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<List<EntregaPorDiaResponse>> entregaPorDia() {
    return ResponseEntity.ok(service.entregaPorDia());
  }

  /**
   * Recupera as entregas que permanecem aguardando retirada há mais tempo.
   *
   * @return lista de entregas ordenadas pelo tempo de permanência
   */
  @GetMapping("/entrega-parada-por-mais-tempo")
  @Operation(summary = "Consulta as entregas aguardando retirada há mais tempo.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Entregas retornadas."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<List<ListaEntregasParadasHaMaisTempo>> listaEntregasParadasHaMaisTempo() {
    return ResponseEntity.ok(service.listaEntregasParadasHaMaisTempo());
  }
}
