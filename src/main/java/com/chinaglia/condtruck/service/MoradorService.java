package com.chinaglia.condtruck.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.chinaglia.condtruck.DTO.request.MoradorRequestDTO;
import com.chinaglia.condtruck.DTO.response.BlocoResponse;
import com.chinaglia.condtruck.DTO.response.EntregaResponse;
import com.chinaglia.condtruck.DTO.response.MoradorEntrega;
import com.chinaglia.condtruck.DTO.response.MoradorResponse;
import com.chinaglia.condtruck.Enum.Status;
import com.chinaglia.condtruck.globalException.CpfJaExisteException;
import com.chinaglia.condtruck.globalException.ObjetoNulloException;
import com.chinaglia.condtruck.globalException.RecursoNaoEncontradoException;
import com.chinaglia.condtruck.mapper.EntregaMapper;
import com.chinaglia.condtruck.mapper.MoradorMapper;
import com.chinaglia.condtruck.model.Morador;
import com.chinaglia.condtruck.repository.MoradorRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class MoradorService {

  private final MoradorRepository repository;
  private final MoradorMapper mapper;
  private final EntregaMapper mapperEntrega;
  private final UsuarioLogadoService usuarioLogadoService;

  public MoradorService(MoradorRepository repository, MoradorMapper mapper, UsuarioLogadoService usuarioLogadoService,
      EntregaMapper mapperEntrega) {
    this.repository = repository;
    this.mapper = mapper;
    this.usuarioLogadoService = usuarioLogadoService;
    this.mapperEntrega = mapperEntrega;
  }

  @Transactional
  public void criarMorador(MoradorRequestDTO request) {
    Morador morador = mapper.toEntity(request);

    if (repository.existsByCpf(morador.getCpf())) {
      throw new CpfJaExisteException("CPF informado já possui cadastro");
    }

    morador.setUsuario(usuarioLogadoService.get());
    repository.save(morador);
  }

  public Page<MoradorResponse> findAllMorador(Pageable pageable, String termo, String bloco, String apartamento) {
    String termoBusca = termo != null ? termo.trim() : "";
    String blocoBusca = bloco != null ? bloco.trim() : "";
    String apartamentoBusca = apartamento != null ? apartamento.trim() : "";

    return repository.buscar(Status.REMOVIDO, termoBusca, blocoBusca, apartamentoBusca, pageable)
        .map(mapper::toDTO);
  }

  public Page<MoradorResponse> findAllMorador(Pageable pageable, String termo) {
    return findAllMorador(pageable, termo, "", "");
  }

  public MoradorResponse buscaMoradorPorId(Long id) {
    if (id == null) {
      throw new ObjetoNulloException("Informe o morador");
    }

    Morador morador = repository.findByIdAndStatusNot(id, Status.REMOVIDO)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Morador informado não encontrado ou indisponível"));
    return mapper.toDTO(morador);
  }

  @Transactional
  public void atualizar(Long id, MoradorRequestDTO request) {
    if (id == null || id <= 0) {
      throw new ObjetoNulloException("Informe o morador");
    }

    Morador morador = repository.findByIdAndStatusNot(id, Status.REMOVIDO)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Morador não encontrado"));

    String cpfLimpo = request.cpf().replaceAll("\\D", "");
    if (repository.existsByCpfAndIdNot(cpfLimpo, id)) {
      throw new CpfJaExisteException("CPF informado já possui cadastro");
    }

    mapper.updateEntity(request, morador);
    repository.save(morador);
  }

  @Transactional
  public void remover(Long id) {
    if (id == null || id <= 0) {
      throw new ObjetoNulloException("Informe o morador");
    }
    Morador morador = repository.findByIdAndStatusNot(id, Status.REMOVIDO)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Morador não encontrado"));
    morador.setStatus(Status.REMOVIDO);
    repository.save(morador);
  }

  public MoradorEntrega buscarEntregasPorMorador(Pageable pageable, Long id, String termo) {
    MoradorResponse moradorResponse = repository.findByIdAndStatusNot(id, Status.INATIVO)
        .map(mapper::toDTO)
        .orElseThrow(() -> new EntityNotFoundException("Morador não encontrado"));

    Page<EntregaResponse> entregas = repository
        .buscaEntregasPorMorador(id, termo, pageable)
        .map(mapperEntrega::toDto);

    return new MoradorEntrega(moradorResponse, entregas);
  }

  public List<BlocoResponse> buscarBlocos() {
    return repository.buscarBlocos().stream()
        .map(BlocoResponse::new)
        .toList();
  }


  
}