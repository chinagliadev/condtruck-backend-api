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

@RestController
@RequestMapping("/morador")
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
  public ResponseEntity<Page<MoradorResponse>> findAllMoradores(
      @PageableDefault(size = 10, sort = "nome") Pageable pageable,
      @RequestParam(required = false, defaultValue = "") String termo,
      @RequestParam(required = false, defaultValue = "") String bloco,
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
  public ResponseEntity<MoradorEntrega> buscarEntregasPorMorador(
      @PageableDefault(size = 10, sort = "dataHoraChegada", direction = Sort.Direction.DESC) Pageable pageable,
      @PathVariable Long id, @RequestParam(required = false, defaultValue = "") String termo) {
    return ResponseEntity.ok(service.buscarEntregasPorMorador(pageable, id, termo));
  }

  /**
   * Recupera os blocos cadastrados no condomínio.
   *
   * @return lista de blocos disponíveis
   */
  @GetMapping("/blocos")
  public ResponseEntity<List<BlocoResponse>> buscarBlocos() {
    return ResponseEntity.ok(service.buscarBlocos());
  }

}
