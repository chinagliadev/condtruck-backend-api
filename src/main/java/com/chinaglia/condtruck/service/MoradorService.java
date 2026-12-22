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
import com.chinaglia.condtruck.Util.CpfUtil;
import com.chinaglia.condtruck.mapper.EntregaMapper;
import com.chinaglia.condtruck.mapper.MoradorMapper;
import com.chinaglia.condtruck.model.Morador;
import com.chinaglia.condtruck.repository.MoradorRepository;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;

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

  /**
   * Cadastra um novo morador, verificando a existência de CPF duplicado
   * e vinculando o registro ao usuário autenticado.
   *
   * @param request dados necessários para o cadastro do morador
   * @throws CpfJaExisteException caso já exista um morador cadastrado com o CPF informado
   */
  @Transactional
  public void criarMorador(MoradorRequestDTO request) {
    Morador morador = mapper.toEntity(request);

    if (repository.existsByCpf(morador.getCpf())) {
      throw new CpfJaExisteException("CPF informado já possui cadastro");
    }

    morador.setUsuario(usuarioLogadoService.get());
    repository.save(morador);
  }

  /**
   * Consulta os moradores utilizando filtros textuais e paginação,
   * desconsiderando registros removidos.
   *
   * @param pageable parâmetros de paginação e ordenação
   * @param termo termo utilizado na pesquisa
   * @param bloco identificação do bloco do condomínio
   * @param apartamento identificação do apartamento
   * @return página contendo os moradores correspondentes aos filtros informados
   */
  @Transactional(readOnly = true)
  public Page<MoradorResponse> findAllMorador(Pageable pageable, String termo, String bloco, String apartamento) {
    String termoBusca = termo != null ? termo.trim() : "";
    String blocoBusca = bloco != null ? bloco.trim() : "";
    String apartamentoBusca = apartamento != null ? apartamento.trim() : "";

    return repository.buscar(Status.REMOVIDO, termoBusca, blocoBusca, apartamentoBusca, pageable)
        .map(mapper::toDTO);
  }

  /**
   * Consulta os moradores utilizando um termo de pesquisa e paginação.
   *
   * @param pageable parâmetros de paginação e ordenação
   * @param termo termo utilizado na pesquisa
   * @return página contendo os moradores encontrados
   * @see #findAllMorador(Pageable, String, String, String)
   */
  @Transactional(readOnly = true)
  public Page<MoradorResponse> findAllMorador(Pageable pageable, String termo) {
    return findAllMorador(pageable, termo, "", "");
  }

  /**
   * Busca um morador pelo identificador, desconsiderando registros removidos.
   *
   * @param id identificador do morador
   * @return dados do morador encontrado
   * @throws ObjetoNulloException caso o identificador não seja informado
   * @throws RecursoNaoEncontradoException caso o morador não seja encontrado ou esteja removido
   */
  @Transactional(readOnly = true)
  public MoradorResponse buscaMoradorPorId(Long id) {
    if (id == null) {
      throw new ObjetoNulloException("Informe o morador");
    }

    Morador morador = repository.findByIdAndStatusNot(id, Status.REMOVIDO)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Morador informado não encontrado ou indisponível"));
    return mapper.toDTO(morador);
  }

  /**
   * Atualiza os dados de um morador existente, validando a unicidade do CPF
   * e preservando o registro original.
   *
   * @param id identificador do morador
   * @param request dados atualizados do morador
   * @throws ObjetoNulloException caso o identificador seja nulo ou inválido
   * @throws RecursoNaoEncontradoException caso o morador não seja encontrado
   * @throws CpfJaExisteException caso o CPF informado pertença a outro morador
   */
  @Transactional
  public void atualizar(Long id, MoradorRequestDTO request) {
    if (id == null || id <= 0) {
      throw new ObjetoNulloException("Informe o morador");
    }

    Morador morador = repository.findByIdAndStatusNot(id, Status.REMOVIDO)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Morador não encontrado"));

    String cpfLimpo = CpfUtil.normalizar(request.cpf());
    if (repository.existsByCpfAndIdNot(cpfLimpo, id)) {
      throw new CpfJaExisteException("CPF informado já possui cadastro");
    }

    mapper.updateEntity(request, morador);
    repository.save(morador);
  }

  /**
   * Realiza a remoção lógica de um morador, alterando seu status para REMOVIDO.
   *
   * @param id identificador do morador
   * @throws ObjetoNulloException caso o identificador seja nulo ou inválido
   * @throws RecursoNaoEncontradoException caso o morador não seja encontrado
   */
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

  /**
   * Consulta o histórico de entregas vinculadas a um morador,
   * utilizando paginação e filtro textual.
   *
   * @param pageable parâmetros de paginação e ordenação
   * @param id identificador do morador
   * @param termo termo utilizado na pesquisa das entregas
   * @return dados do morador acompanhados da página de entregas relacionadas
   * @throws EntityNotFoundException caso o morador não seja encontrado ou esteja inativo
   */
  @Transactional(readOnly = true)
  public MoradorEntrega buscarEntregasPorMorador(Pageable pageable, Long id, String termo) {
    MoradorResponse moradorResponse = repository.findByIdAndStatusNot(id, Status.INATIVO)
        .map(mapper::toDTO)
        .orElseThrow(() -> new EntityNotFoundException("Morador não encontrado"));

    Page<EntregaResponse> entregas = repository
        .buscaEntregasPorMorador(id, termo, pageable)
        .map(mapperEntrega::toDto);

    return new MoradorEntrega(moradorResponse, entregas);
  }

  /**
   * Recupera os blocos cadastrados no condomínio.
   *
   * @return lista de blocos disponíveis
   */
  @Transactional(readOnly = true)
  public List<BlocoResponse> buscarBlocos() {
    return repository.buscarBlocos().stream()
        .map(BlocoResponse::new)
        .toList();
  }
}