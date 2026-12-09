package com.chinaglia.condtruck.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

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

  private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

  public EntregaService(MoradorRepository moradorRepository, EntregaRepository entregaRepository, EntregaMapper mapper,
      UsuarioLogadoService usuarioLogadoService) {
    this.moradorRepository = moradorRepository;
    this.entregaRepository = entregaRepository;
    this.mapper = mapper;
    this.usuarioLogadoService = usuarioLogadoService;
  }

  /**
   * Registra uma nova entrega, vinculando-a ao morador destinatário e ao usuário
   * responsável pelo recebimento.
   *
   * @param request dados necessários para o cadastro da entrega
   * @throws RecursoNaoEncontradoException caso o morador não seja encontrado ou
   *                                       esteja removido
   */
  public void salvarEntrega(EntregaRequest request, MultipartFile foto) throws IOException {

    Morador morador = moradorRepository.findByIdAndStatusNot(request.moradorId(), Status.REMOVIDO)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Morador informado não encontrado ou indisponível"));
    Entrega entrega = mapper.toEntity(request);
    Usuario usuario = usuarioLogadoService.get();

    entrega.setDestinatario(morador);
    entrega.setDataHoraChegada(Instant.now());
    entrega.setStatus(StatusEntrega.AGUARDANDO_RETIRADA);
    entrega.setRecebidaPor(usuario);

    if (foto != null && !foto.isEmpty()) {
      entrega.setCaminhoFoto(salvarFoto(foto));
    }

    entregaRepository.save(entrega);
  }

  /**
   * Consulta as entregas utilizando filtros textuais e paginação.
   *
   * @param pageable    parâmetros de paginação e ordenação
   * @param termo       termo utilizado na pesquisa
   * @param bloco       identificação do bloco do condomínio
   * @param apartamento identificação do apartamento
   * @return página contendo as entregas correspondentes aos filtros informados
   */

  public Page<EntregaResponse> findAllMorador(Pageable pageable, String termo, String bloco,
      String apartamento, StatusEntrega statusEntrega, LocalDate dataInicio, LocalDate dataFim) {

    String termoBusca = termo == null ? "" : termo.trim();
    String blocoBusca = bloco == null ? "" : bloco.trim();
    String apartamentoBusca = apartamento == null ? "" : apartamento.trim();

    Instant de = null;
    Instant ate = null;

    boolean pesquisandoSemPeriodo = !termoBusca.isEmpty() && dataInicio == null && dataFim == null;

    if (!pesquisandoSemPeriodo) {
      LocalDate inicio = dataInicio != null ? dataInicio
          : dataFim != null ? dataFim
              : LocalDate.now(ZONA);
      LocalDate fim = dataFim != null ? dataFim : inicio;

      if (fim.isBefore(inicio)) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
            "dataFim não pode ser anterior a dataInicio");
      }

      de = inicio.atStartOfDay(ZONA).toInstant();
      ate = fim.plusDays(1).atStartOfDay(ZONA).toInstant();
    }

    return entregaRepository
        .buscar(Status.ATIVO, termoBusca, blocoBusca, apartamentoBusca, statusEntrega, de, ate, pageable)
        .map(mapper::toDto);
  }

  /**
   * Busca uma entrega pelo identificador, considerando apenas entregas
   * que estejam aguardando retirada.
   *
   * @param id identificador da entrega
   * @return dados da entrega encontrada
   * @throws RecursoNaoEncontradoException caso a entrega não seja encontrada
   *                                       ou não esteja aguardando retirada
   */
  public EntregaResponse findByIdEntrega(Long id) {
    Entrega entrega = entregaRepository
        .buscarPorIdEStatus(id, StatusEntrega.AGUARDANDO_RETIRADA)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Entrega não encontrada ou já retirada"));
    return mapper.toDto(entrega);
  }

  /**
   * Atualiza os dados de uma entrega existente, permitindo alterações
   * somente enquanto estiver aguardando retirada. Se uma nova foto for
   * enviada, ela substitui a foto atual; caso contrário, a foto existente
   * é mantida.
   *
   * @param request dados atualizados da entrega
   * @param foto    nova foto da entrega (opcional)
   * @param id      identificador da entrega
   * @throws RecursoNaoEncontradoException caso o morador ou a entrega não sejam
   *                                       encontrados
   * @throws OperacaoNaoPermitidaException caso a entrega não esteja aguardando
   *                                       retirada
   */
  public void atualizar(EntregaRequest request, MultipartFile foto, Long id) throws IOException {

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

    if (foto != null && !foto.isEmpty()) {
      entrega.setCaminhoFoto(salvarFoto(foto));
    }

    entregaRepository.save(entrega);
  }

  private String salvarFoto(MultipartFile foto) throws IOException {
    String nomeArquivo = UUID.randomUUID() + "_" + foto.getOriginalFilename();
    Path destino = Paths.get("uploads/entregas").resolve(nomeArquivo);
    Files.createDirectories(destino.getParent());
    foto.transferTo(destino);
    return nomeArquivo;
  }

  /**
   * Registra a retirada de uma entrega, atualizando seu status, data e
   * morador responsável pela retirada.
   *
   * @param registrarRetiradaRequest dados do morador responsável pela retirada
   * @param id                       identificador da entrega
   * @throws RecursoNaoEncontradoException caso a entrega ou o morador não sejam
   *                                       encontrados
   * @throws OperacaoNaoPermitidaException caso a entrega não esteja aguardando
   *                                       retirada
   */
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

  /**
   * Recupera os indicadores consolidados utilizados no dashboard.
   *
   * @return dados estatísticos das entregas
   */
  public DashboardResponse entregasDashboard() {
    return entregaRepository.entregaDashboard();
  }

  /**
   * Consulta as últimas movimentações registradas no sistema.
   *
   * @return lista das movimentações recentes
   */
  public List<UltimasMovimentacoes> movimentacoes() {
    return entregaRepository.movimentacoes();
  }

  /**
   * Consulta a quantidade de entregas agrupadas por plataforma.
   *
   * @return lista de indicadores por plataforma de entrega
   */
  public List<PlataformaPorEntregaResponse> plataformaPorEntregas() {
    return entregaRepository.plataformaPorEntregas();
  }

  /**
   * Consulta a quantidade de entregas agrupadas por mês.
   *
   * @return lista de indicadores mensais de entregas
   */
  public List<EntregaPorMesResponse> EntregaPorMes() {
    return entregaRepository.EntregaPorMes();
  }

  /**
   * Consulta a quantidade de entregas agrupadas por dia.
   *
   * @return lista de indicadores diários de entregas
   */
  public List<EntregaPorDiaResponse> entregaPorDia() {
    return entregaRepository.entregaPorDia();
  }

  /**
   * Recupera as entregas que permanecem aguardando retirada há mais tempo.
   *
   * @return lista de entregas ordenadas pelo tempo de permanência
   */
  public List<ListaEntregasParadasHaMaisTempo> listaEntregasParadasHaMaisTempo() {
    return entregaRepository.listaEntregasParadasHaMaisTempo();
  }
}