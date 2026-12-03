package com.chinaglia.condtruck.service;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.chinaglia.condtruck.DTO.request.EntregaRequest;
import com.chinaglia.condtruck.DTO.request.RegistrarRetiradaRequest;
import com.chinaglia.condtruck.DTO.response.DashboardResponse;
import com.chinaglia.condtruck.DTO.response.EntregaPorDiaResponse;
import com.chinaglia.condtruck.DTO.response.EntregaPorMesResponse;
import com.chinaglia.condtruck.DTO.response.EntregaResponse;
import com.chinaglia.condtruck.DTO.response.ListaEntregasParadasHaMaisTempo;
import com.chinaglia.condtruck.DTO.response.PlataformaPorEntregaResponse;
import com.chinaglia.condtruck.DTO.response.UltimasMovimentacoes;
import com.chinaglia.condtruck.Enum.Status;
import com.chinaglia.condtruck.Enum.StatusEntrega;
import com.chinaglia.condtruck.globalException.OperacaoNaoPermitidaException;
import com.chinaglia.condtruck.globalException.RecursoNaoEncontradoException;
import com.chinaglia.condtruck.mapper.EntregaMapper;
import com.chinaglia.condtruck.model.Entrega;
import com.chinaglia.condtruck.model.Morador;
import com.chinaglia.condtruck.model.Usuario;
import com.chinaglia.condtruck.repository.EntregaRepository;
import com.chinaglia.condtruck.repository.MoradorRepository;

@Service
public class EntregaService {

  private final MoradorRepository moradorRepository;
  private final EntregaRepository entregaRepository;
  private final EntregaMapper mapper;
  private final UsuarioLogadoService usuarioLogadoService;

  public EntregaService(MoradorRepository moradorRepository, EntregaRepository entregaRepository, EntregaMapper mapper,
      UsuarioLogadoService usuarioLogadoService) {
    this.moradorRepository = moradorRepository;
    this.entregaRepository = entregaRepository;
    this.mapper = mapper;
    this.usuarioLogadoService = usuarioLogadoService;
  }

  public void salvarEntrega(EntregaRequest request) {

    Morador morador = moradorRepository.findByIdAndStatusNot(request.moradorId(), Status.REMOVIDO)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Morador informado não encontrado ou indisponível"));
    Entrega entrega = mapper.toEntity(request);
    Usuario usuario = usuarioLogadoService.get();

    entrega.setDestinatario(morador);
    entrega.setDataHoraChegada(Instant.now());
    entrega.setStatus(StatusEntrega.AGUARDANDO_RETIRADA);
    entrega.setRecebidaPor(usuario);

    entregaRepository.save(entrega);
  }

  public Page<EntregaResponse> findAllMorador(Pageable pageable, String termo, String bloco, String apartamento) {

    String termoBusca = (termo == null) ? "" : termo.trim();
    String blocoBusca = (bloco == null) ? "" : bloco.trim();
    String apartamentoBusca = (apartamento == null) ? "" : apartamento.trim();

    return entregaRepository
        .buscar(Status.ATIVO, termoBusca, blocoBusca, apartamentoBusca, pageable)
        .map(mapper::toDto);
  }

  public EntregaResponse findByIdEntrega(Long id) {
    Entrega entrega = entregaRepository
        .buscarPorIdEStatus(id, StatusEntrega.AGUARDANDO_RETIRADA)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Entrega não encontrada ou já retirada"));
    return mapper.toDto(entrega);
  }

  public void atualizar(EntregaRequest request, Long id) {

    Morador morador = moradorRepository.findByIdAndStatusNot(request.moradorId(), Status.REMOVIDO)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Morador informado não encontrado ou indisponível"));
    Entrega entrega = entregaRepository.findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Entrega informada não encontrada ou indisponivel"));

    if (entrega.getStatus() != StatusEntrega.AGUARDANDO_RETIRADA) {
      throw new OperacaoNaoPermitidaException("Não é possível editar uma entrega que não esteja aguardando retirada");
    }

    entrega.setDestinatario(morador);
    entrega.setPlataforma(request.plataforma());
    entrega.setDescricao(request.descricao());
    entregaRepository.save(entrega);
  }

  public void retirarEntrega(RegistrarRetiradaRequest registrarRetiradaRequest, Long id) {

    Entrega entrega = entregaRepository.findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Entrega informada não encontrada ou indisponivel"));
    Morador retiradoPor = moradorRepository.findByIdAndStatusNot(registrarRetiradaRequest.moradorId(), Status.INATIVO)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Morador informado não encontrado ou indisponível"));

    if (entrega.getStatus() != StatusEntrega.AGUARDANDO_RETIRADA) {
      throw new OperacaoNaoPermitidaException("Não é possível retirar uma entrega que não esteja aguardando retirada");
    }

    entrega.setStatus(StatusEntrega.ENTREGUE);
    entrega.setDataHoraRetirada(Instant.now());
    entrega.setRetiradoPor(retiradoPor);

    entregaRepository.save(entrega);
  }

  public DashboardResponse entregasDashboard(){
    return entregaRepository.entregaDashboard();
  }

  public List<UltimasMovimentacoes> movimentacoes(){
    return entregaRepository.movimentacoes();
  }
  
  public List<PlataformaPorEntregaResponse> plataformaPorEntregas(){
	  return entregaRepository.plataformaPorEntregas();
  }
  
  public List<EntregaPorMesResponse> EntregaPorMes(){
	  return entregaRepository.EntregaPorMes();
  }
  
  public List<EntregaPorDiaResponse> entregaPorDia(){
	    return entregaRepository.entregaPorDia();
  }
  
  public List<ListaEntregasParadasHaMaisTempo> listaEntregasParadasHaMaisTempo(){
	  return entregaRepository.listaEntregasParadasHaMaisTempo();
  }
}
