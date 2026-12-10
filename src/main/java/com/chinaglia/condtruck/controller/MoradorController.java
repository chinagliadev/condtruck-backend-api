package com.chinaglia.condtruck.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.chinaglia.condtruck.DTO.request.MoradorRequestDTO;
import com.chinaglia.condtruck.DTO.response.BlocoResponse;
import com.chinaglia.condtruck.DTO.response.MoradorEntrega;
import com.chinaglia.condtruck.DTO.response.MoradorResponse;
import com.chinaglia.condtruck.service.MoradorService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/morador")
@Tag(name = "Moradores", description = "Cadastro, consulta e histórico dos moradores.")
public class MoradorController {

  private final MoradorService service;

  public MoradorController(MoradorService service) {
    this.service = service;
  }

  /**
   * Cadastra um novo morador no condomínio.
   *
   * @param request dados necessários para o cadastro do morador
   * @return resposta HTTP 201 (Created) após o cadastro
   */
  @PostMapping
  @Operation(summary = "Cadastra um novo morador.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Morador cadastrado."),
      @ApiResponse(responseCode = "400", description = "Dados inválidos."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<Void> criar(@RequestBody @Valid MoradorRequestDTO request) {
    service.criarMorador(request);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  /**
   * Consulta os moradores cadastrados utilizando filtros e paginação.
   *
   * @param pageable parâmetros de paginação e ordenação
   * @param termo termo utilizado na pesquisa
   * @param bloco identificação do bloco do condomínio
   * @param apartamento identificação do apartamento
   * @return página contendo os moradores correspondentes aos filtros informados
   */
  @GetMapping
  @Operation(summary = "Consulta moradores com filtros e paginação.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Moradores retornados."),
      @ApiResponse(responseCode = "400", description = "Parâmetros inválidos."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<Page<MoradorResponse>> findAllMoradores(
      @PageableDefault(size = 10, sort = "nome") Pageable pageable,
      @Parameter(description = "Busca textual por nome ou CPF do morador.")
      @RequestParam(required = false, defaultValue = "") String termo,
      @Parameter(description = "Filtra pelo bloco do condomínio.")
      @RequestParam(required = false, defaultValue = "") String bloco,
      @Parameter(description = "Filtra pelo apartamento.")
      @RequestParam(required = false, defaultValue = "") String apartamento) {
    return ResponseEntity.ok(service.findAllMorador(pageable, termo, bloco, apartamento));
  }

  /**
   * Busca um morador pelo seu identificador.
   *
   * @param id identificador do morador
   * @return dados do morador encontrado
   */
  @GetMapping("/{id}")
  @Operation(summary = "Busca um morador pelo identificador.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Morador encontrado."),
      @ApiResponse(responseCode = "401", description = "Não autenticado."),
      @ApiResponse(responseCode = "404", description = "Morador não encontrado.")
  })
  public ResponseEntity<MoradorResponse> buscaMoradorPorId(@PathVariable Long id) {
    return ResponseEntity.ok(service.buscaMoradorPorId(id));
  }

  /**
   * Atualiza os dados de um morador existente.
   *
   * @param id identificador do morador
   * @param request dados atualizados do morador
   * @return resposta HTTP 204 (No Content) após a atualização
   */
  @PutMapping("/{id}")
  @Operation(summary = "Atualiza os dados de um morador.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Morador atualizado."),
      @ApiResponse(responseCode = "400", description = "Dados inválidos."),
      @ApiResponse(responseCode = "401", description = "Não autenticado."),
      @ApiResponse(responseCode = "404", description = "Morador não encontrado.")
  })
  public ResponseEntity<Void> atualizar(@PathVariable Long id, @RequestBody @Valid MoradorRequestDTO request) {
    service.atualizar(id, request);
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }

  /**
   * Realiza a remoção lógica de um morador, alterando seu status.
   *
   * @param id identificador do morador
   * @return resposta HTTP 204 (No Content) após a remoção
   */
  @PatchMapping("/{id}/status")
  @Operation(summary = "Remove logicamente um morador.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Status do morador atualizado."),
      @ApiResponse(responseCode = "401", description = "Não autenticado."),
      @ApiResponse(responseCode = "404", description = "Morador não encontrado.")
  })
  public ResponseEntity<Void> remover(@PathVariable Long id) {
    service.remover(id);
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }

  /**
   * Consulta o histórico de entregas vinculadas a um morador.
   *
   * @param pageable parâmetros de paginação e ordenação
   * @param id identificador do morador
   * @param termo termo utilizado na pesquisa das entregas
   * @return histórico de entregas do morador
   */
  @GetMapping("/{id}/entregas")
  @Operation(summary = "Consulta o histórico de entregas de um morador.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Histórico retornado."),
      @ApiResponse(responseCode = "400", description = "Parâmetros inválidos."),
      @ApiResponse(responseCode = "401", description = "Não autenticado."),
      @ApiResponse(responseCode = "404", description = "Morador não encontrado.")
  })
  public ResponseEntity<MoradorEntrega> buscarEntregasPorMorador(
      @PageableDefault(size = 10, sort = "dataHoraChegada", direction = Sort.Direction.DESC) Pageable pageable,
      @PathVariable Long id,
      @Parameter(description = "Busca textual para filtrar as entregas do morador.")
      @RequestParam(required = false, defaultValue = "") String termo) {
    return ResponseEntity.ok(service.buscarEntregasPorMorador(pageable, id, termo));
  }

  /**
   * Recupera os blocos cadastrados no condomínio.
   *
   * @return lista de blocos disponíveis
   */
  @GetMapping("/blocos")
  @Operation(summary = "Consulta os blocos cadastrados no condomínio.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Blocos retornados."),
      @ApiResponse(responseCode = "401", description = "Não autenticado.")
  })
  public ResponseEntity<List<BlocoResponse>> buscarBlocos() {
    return ResponseEntity.ok(service.buscarBlocos());
  }

}
